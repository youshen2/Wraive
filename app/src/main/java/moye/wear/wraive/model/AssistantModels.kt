package moye.wear.wraive.model

import com.google.gson.annotations.SerializedName
import java.util.UUID

enum class ReasoningEffort {
    @SerializedName("AUTO") AUTO,
    @SerializedName("LOW") LOW,
    @SerializedName("MEDIUM") MEDIUM,
    @SerializedName("HIGH") HIGH
}

enum class BudgetLimitAction {
    @SerializedName("WARN") WARN,
    @SerializedName("BLOCK") BLOCK
}

// Alternate names match the persisted JSON from minified 0.1.0–0.2.1 release APKs.
// SerializedName keeps field names stable under R8 across future releases.
data class AssistantProfile(
    @SerializedName(value = "id", alternate = ["a"])
    val id: String = UUID.randomUUID().toString(),
    @SerializedName(value = "name", alternate = ["b"])
    val name: String,
    @SerializedName(value = "description", alternate = ["c"])
    val description: String = "",
    @SerializedName(value = "avatarUri", alternate = ["d"])
    val avatarUri: String? = null,
    @SerializedName(value = "systemPrompt", alternate = ["e"])
    val systemPrompt: String = "",
    @SerializedName(value = "model", alternate = ["f"])
    val model: ModelRef? = null,
    @SerializedName(value = "temperature", alternate = ["g"])
    val temperature: Double = 0.7,
    @SerializedName(value = "topP", alternate = ["h"])
    val topP: Double = 1.0,
    @SerializedName(value = "maxOutputTokens", alternate = ["i"])
    val maxOutputTokens: Int? = null,
    @SerializedName("frequencyPenalty")
    val frequencyPenalty: Double? = null,
    @SerializedName("presencePenalty")
    val presencePenalty: Double? = null,
    @SerializedName("stopSequences")
    val stopSequences: List<String> = emptyList(),
    @SerializedName(value = "reasoningEnabled", alternate = ["j"])
    val reasoningEnabled: Boolean = false,
    @SerializedName("reasoningEffort")
    val reasoningEffort: ReasoningEffort = ReasoningEffort.AUTO,
    @SerializedName(value = "reasoningBudget", alternate = ["k"])
    val reasoningBudget: Int? = null,
    @SerializedName("dailyTokenBudget")
    val dailyTokenBudget: Int? = null,
    @SerializedName("sessionTokenBudget")
    val sessionTokenBudget: Int? = null,
    @SerializedName("budgetLimitAction")
    val budgetLimitAction: BudgetLimitAction = BudgetLimitAction.WARN,
    @SerializedName("maxContextMessages")
    val maxContextMessages: Int? = null,
    @SerializedName("maxToolRounds")
    val maxToolRounds: Int = 8,
    @SerializedName("builtInToolsEnabled")
    val builtInToolsEnabled: Boolean? = true,
    @SerializedName(value = "webSearchEnabled", alternate = ["l"])
    val webSearchEnabled: Boolean = false,
    @SerializedName(value = "searchProviderId", alternate = ["m"])
    val searchProviderId: String? = null,
    @SerializedName(value = "memoryEnabled", alternate = ["n"])
    val memoryEnabled: Boolean = true,
    @SerializedName(value = "autoMemoryExtraction", alternate = ["o"])
    val autoMemoryExtraction: Boolean = false,
    @SerializedName(value = "worldBookIds", alternate = ["p"])
    val worldBookIds: Set<String> = emptySet(),
    @SerializedName(value = "mcpServerIds", alternate = ["q"])
    val mcpServerIds: Set<String> = emptySet(),
    @SerializedName(value = "customHeaders", alternate = ["r"])
    val customHeaders: Map<String, String> = emptyMap(),
    @SerializedName(value = "customBody", alternate = ["s"])
    val customBody: Map<String, Any?> = emptyMap(),
    @SerializedName(value = "imageSize", alternate = ["t"])
    val imageSize: String = "1024x1024",
    @SerializedName(value = "imageQuality", alternate = ["u"])
    val imageQuality: String = "auto",
    @SerializedName(value = "imageCount", alternate = ["v"])
    val imageCount: Int = 1,
    @SerializedName(value = "sortOrder", alternate = ["w"])
    val sortOrder: Int = 0
) {
    // Legacy release JSON omits builtInToolsEnabled; treat missing value as enabled.
    val isBuiltInToolsEnabled: Boolean
        get() = builtInToolsEnabled != false
}

data class QuickPhrase(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val assistantId: String? = null,
    val sortOrder: Int = 0
)

data class WorldBookEntry(
    val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val title: String,
    val keywords: List<String>,
    val content: String,
    val enabled: Boolean = true,
    val priority: Int = 0
)

data class MemoryEntry(
    @SerializedName(value = "id", alternate = ["a"])
    val id: String = UUID.randomUUID().toString(),
    @SerializedName(value = "assistantId", alternate = ["b"])
    val assistantId: String? = null,
    @SerializedName(value = "category", alternate = ["c"])
    val category: MemoryCategory?,
    @SerializedName(value = "content", alternate = ["d"])
    val content: String,
    @SerializedName(value = "enabled", alternate = ["e"])
    val enabled: Boolean = true,
    @SerializedName(value = "createdAt", alternate = ["f"])
    val createdAt: Long = System.currentTimeMillis(),
    @SerializedName(value = "updatedAt", alternate = ["g"])
    val updatedAt: Long = createdAt
) {
    // Older releases may have persisted a missing category through Gson.
    val effectiveCategory: MemoryCategory
        get() = category ?: MemoryCategory.IDENTITY
}

enum class MemoryCategory {
    @SerializedName(value = "IDENTITY", alternate = ["g"]) IDENTITY,
    @SerializedName("WORKFLOW") WORKFLOW,
    @SerializedName("VOICE") VOICE,
    @SerializedName("INSTRUCTION") INSTRUCTION
}

data class PromptTransform(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val pattern: String,
    val replacement: String,
    val applyToUser: Boolean = false,
    val applyToAssistant: Boolean = true,
    val enabled: Boolean = true
)
