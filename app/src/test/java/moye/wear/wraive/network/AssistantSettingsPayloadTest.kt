package moye.wear.wraive.network

import com.google.gson.Gson
import moye.wear.wraive.model.AssistantProfile
import moye.wear.wraive.model.BudgetLimitAction
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.model.ModelConfig
import moye.wear.wraive.model.ProviderConfig
import moye.wear.wraive.model.ProviderProtocol
import moye.wear.wraive.model.ReasoningEffort
import moye.wear.wraive.ui.components.formatCompactTokens
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantSettingsPayloadTest {
    private val gson = Gson()
    private val http = OkHttpClient()

    private fun sampleAssistant(
        reasoningEnabled: Boolean = true,
        reasoningEffort: ReasoningEffort = ReasoningEffort.HIGH,
        reasoningBudget: Int? = 8_192,
        maxOutputTokens: Int? = 4_096,
        frequencyPenalty: Double? = 0.5,
        presencePenalty: Double? = 0.3,
        stopSequences: List<String> = listOf("END", "###")
    ) = AssistantProfile(
        name = "Test",
        temperature = 0.6,
        topP = 0.9,
        maxOutputTokens = maxOutputTokens,
        frequencyPenalty = frequencyPenalty,
        presencePenalty = presencePenalty,
        stopSequences = stopSequences,
        reasoningEnabled = reasoningEnabled,
        reasoningEffort = reasoningEffort,
        reasoningBudget = reasoningBudget,
        dailyTokenBudget = 50_000,
        sessionTokenBudget = 16_000,
        budgetLimitAction = BudgetLimitAction.BLOCK,
        maxContextMessages = 12,
        maxToolRounds = 5
    )

    private fun request(protocol: ProviderProtocol, assistant: AssistantProfile): CompletionRequest {
        val provider = ProviderConfig(
            name = "Test",
            protocol = protocol,
            baseUrl = "https://example.invalid/v1",
            apiKey = "key"
        )
        val model = ModelConfig(id = "test-model", providerId = provider.id, maxOutputTokens = 4_096)
        return CompletionRequest(
            provider = provider,
            model = model,
            assistant = assistant,
            systemPrompt = "System",
            messages = listOf(ChatMessage(conversationId = "c1", role = MessageRole.USER, content = "Hi"))
        )
    }

    @Test
    fun openAiChatPayloadIncludesPenaltiesStopsAndReasoningEffort() {
        val payload = OpenAiClient(http, gson).chatPayload(
            request(ProviderProtocol.OPENAI_CHAT, sampleAssistant())
        )
        assertEquals(0.5, payload.get("frequency_penalty").asDouble, 0.001)
        assertEquals(0.3, payload.get("presence_penalty").asDouble, 0.001)
        assertEquals("high", payload.get("reasoning_effort").asString)
        assertEquals(4_096, payload.get("max_tokens").asInt)
        assertEquals(listOf("END", "###"), payload.getAsJsonArray("stop").map { it.asString })
    }

    @Test
    fun openAiResponsesPayloadIncludesReasoningEffortObject() {
        val payload = OpenAiClient(http, gson).responsesPayload(
            request(ProviderProtocol.OPENAI_RESPONSES, sampleAssistant(reasoningEffort = ReasoningEffort.MEDIUM))
        )
        assertEquals("medium", payload.getAsJsonObject("reasoning").get("effort").asString)
        assertEquals(4_096, payload.get("max_output_tokens").asInt)
    }

    @Test
    fun anthropicPayloadEnforcesMaxTokensAboveThinkingBudgetAndOmitsTemp() {
        val payload = AnthropicClient(http, gson).requestPayload(
            request(ProviderProtocol.ANTHROPIC, sampleAssistant(reasoningBudget = 8_192, maxOutputTokens = 4_096))
        )
        assertEquals(8_192, payload.getAsJsonObject("thinking").get("budget_tokens").asInt)
        assertTrue(payload.get("max_tokens").asInt >= 8_192 + 1_024)
        assertFalse(payload.has("temperature"))
        assertFalse(payload.has("top_p"))
        assertEquals(listOf("END", "###"), payload.getAsJsonArray("stop_sequences").map { it.asString })
    }

    @Test
    fun googlePayloadIncludesThinkingBudgetPenaltiesAndStops() {
        val payload = GoogleClient(http, gson).requestPayload(
            request(ProviderProtocol.GOOGLE, sampleAssistant(reasoningBudget = 2_048))
        )
        val config = payload.getAsJsonObject("generationConfig")
        assertEquals(0.5, config.get("frequencyPenalty").asDouble, 0.001)
        assertEquals(0.3, config.get("presencePenalty").asDouble, 0.001)
        assertEquals(2_048, config.getAsJsonObject("thinkingConfig").get("thinkingBudget").asInt)
        assertEquals(listOf("END", "###"), config.getAsJsonArray("stopSequences").map { it.asString })
    }

    @Test
    fun formatCompactTokensFormatsReadableUnits() {
        assertEquals("512", formatCompactTokens(512))
        assertEquals("4.1K", formatCompactTokens(4_096))
        assertEquals("50K", formatCompactTokens(50_000))
        assertEquals("1.0M", formatCompactTokens(1_000_000))
    }
}
