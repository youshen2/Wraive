package moye.wear.wraive.chat

import moye.wear.wraive.model.AssistantProfile
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.ContextStatusSnapshot
import moye.wear.wraive.model.MemoryEntry
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.model.ModelConfig
import moye.wear.wraive.model.PromptTransform
import moye.wear.wraive.model.WorldBookEntry
import java.text.DateFormat
import java.util.Date

data class ComposedContext(
    val systemPrompt: String,
    val memoryCount: Int,
    val worldBookCount: Int,
    val systemBaseTokens: Int,
    val memoryWorldBookTokens: Int,
    val summaryTokens: Int
)

class PromptComposer {
    fun composeContext(
        assistant: AssistantProfile,
        model: ModelConfig,
        memories: List<MemoryEntry>,
        worldBookEntries: List<WorldBookEntry>,
        history: List<ChatMessage>,
        conversationSummary: String
    ): ComposedContext {
        val recentText = history.takeLast(12).joinToString("\n") { it.content }.lowercase()
        val triggeredWorldBook = worldBookEntries
            .filter { entry ->
                entry.enabled &&
                    entry.bookId in assistant.worldBookIds &&
                    entry.keywords.any { keyword -> keyword.isNotBlank() && keyword.lowercase() in recentText }
            }
            .sortedByDescending(WorldBookEntry::priority)
        val selectedMemories = if (assistant.memoryEnabled) {
            memories.filter {
                it.enabled && (it.assistantId == null || it.assistantId == assistant.id)
            }
        } else {
            emptyList()
        }
        val basePrompt = resolveVariables(assistant.systemPrompt, assistant, model)
        val memorySection = if (selectedMemories.isNotEmpty()) {
            buildString {
                append("\n\n# Long-term memory\n")
                selectedMemories.forEach { append("- ${it.effectiveCategory.name.lowercase()}: ${it.content}\n") }
            }
        } else {
            ""
        }
        val worldBookSection = if (triggeredWorldBook.isNotEmpty()) {
            buildString {
                append("\n\n# Relevant world book entries\n")
                triggeredWorldBook.forEach { append("## ${it.title}\n${it.content}\n") }
            }
        } else {
            ""
        }
        val summarySection = if (conversationSummary.isNotBlank()) {
            "\n\n# Earlier conversation summary\n$conversationSummary"
        } else {
            ""
        }
        val fullPrompt = (basePrompt + memorySection + worldBookSection + summarySection).trim()
        return ComposedContext(
            systemPrompt = fullPrompt,
            memoryCount = selectedMemories.size,
            worldBookCount = triggeredWorldBook.size,
            systemBaseTokens = estimateTextTokens(basePrompt),
            memoryWorldBookTokens = estimateTextTokens(memorySection) + estimateTextTokens(worldBookSection),
            summaryTokens = estimateTextTokens(summarySection)
        )
    }

    fun systemPrompt(
        assistant: AssistantProfile,
        model: ModelConfig,
        memories: List<MemoryEntry>,
        worldBookEntries: List<WorldBookEntry>,
        history: List<ChatMessage>,
        conversationSummary: String
    ): String = composeContext(
        assistant = assistant,
        model = model,
        memories = memories,
        worldBookEntries = worldBookEntries,
        history = history,
        conversationSummary = conversationSummary
    ).systemPrompt

    fun estimateContextStatus(
        assistant: AssistantProfile?,
        model: ModelConfig?,
        memories: List<MemoryEntry>,
        worldBookEntries: List<WorldBookEntry>,
        messages: List<ChatMessage>,
        conversationSummary: String
    ): ContextStatusSnapshot {
        val contextWindow = (model?.maxContextTokens ?: 128_000).coerceAtLeast(1_024)
        val reservedOutput = (assistant?.maxOutputTokens ?: model?.maxOutputTokens ?: (contextWindow / 8))
            .coerceIn(0, (contextWindow * 3) / 4)
        val effectiveBudget = (contextWindow - reservedOutput).coerceAtLeast(512)
        val includedMessages = assistant?.maxContextMessages?.takeIf { it > 0 }?.let { limit ->
            messages.takeLast(limit)
        } ?: messages
        val composed = if (assistant != null) {
            composeContext(
                assistant = assistant,
                model = model ?: ModelConfig(id = assistant.model?.modelId.orEmpty(), providerId = assistant.model?.providerId.orEmpty()),
                memories = memories,
                worldBookEntries = worldBookEntries,
                history = includedMessages,
                conversationSummary = conversationSummary
            )
        } else {
            ComposedContext("", 0, 0, 0, 0, estimateTextTokens(conversationSummary))
        }
        val toolOverhead = if (assistant != null && (assistant.isBuiltInToolsEnabled || assistant.webSearchEnabled || assistant.mcpServerIds.isNotEmpty())) {
            240
        } else {
            0
        }
        val historyTokens = includedMessages.sumOf(::estimateMessageTokens)
        val systemTokens = composed.systemBaseTokens + toolOverhead
        val totalTokens = systemTokens + composed.memoryWorldBookTokens + composed.summaryTokens + historyTokens
        val ratio = (totalTokens.toFloat() / effectiveBudget.toFloat()).coerceIn(0f, 1f)
        return ContextStatusSnapshot(
            totalTokens = totalTokens,
            contextWindow = contextWindow,
            effectiveInputBudget = effectiveBudget,
            usageRatio = ratio,
            systemTokens = systemTokens,
            memoryWorldBookTokens = composed.memoryWorldBookTokens,
            historyTokens = historyTokens,
            summaryTokens = composed.summaryTokens,
            memoryCount = composed.memoryCount,
            worldBookCount = composed.worldBookCount,
            totalMessageCount = messages.size,
            includedMessageCount = includedMessages.size,
            hasSummary = conversationSummary.isNotBlank()
        )
    }

    fun estimateMessageTokens(message: ChatMessage): Int {
        val attachmentTokens = message.attachments.sumOf { attachment ->
            estimateTextTokens(attachment.extractedText.orEmpty()) + if (attachment.extractedText.isNullOrBlank()) 64 else 0
        }
        return estimateTextTokens(message.content) + attachmentTokens + 12
    }

    fun estimateTextTokens(text: String): Int {
        if (text.isBlank()) return 0
        var cjk = 0
        var other = 0
        for (ch in text) {
            if (ch.code >= 0x2E80) cjk++ else other++
        }
        return ((cjk * 2 + 2) / 3) + ((other + 3) / 4)
    }

    fun transformHistory(
        history: List<ChatMessage>,
        transforms: List<PromptTransform>
    ): List<ChatMessage> = history.map { message ->
        val applicable = transforms.filter { transform ->
            transform.enabled && when (message.role) {
                MessageRole.USER -> transform.applyToUser
                MessageRole.ASSISTANT -> transform.applyToAssistant
                else -> false
            }
        }
        val transformed = applicable.fold(message.content) { content, transform ->
            runCatching {
                Regex(transform.pattern).replace(content, transform.replacement)
            }.getOrElse { content }
        }
        message.copy(
            content = transformed,
            providerContent = message.providerContent.takeIf { transformed == message.content }
        )
    }

    fun resolveVariables(
        value: String,
        assistant: AssistantProfile,
        model: ModelConfig
    ): String {
        val now = Date()
        return value
            .replace("{{model}}", model.displayName)
            .replace("{{model_id}}", model.id)
            .replace("{{assistant}}", assistant.name)
            .replace("{{date}}", DateFormat.getDateInstance().format(now))
            .replace("{{time}}", DateFormat.getTimeInstance().format(now))
            .replace("{{datetime}}", DateFormat.getDateTimeInstance().format(now))
    }
}
