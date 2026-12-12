package moye.wear.wraive.chat

import moye.wear.wraive.model.AssistantProfile
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.ChatTurnStatus
import moye.wear.wraive.model.MemoryCategory
import moye.wear.wraive.model.MemoryEntry
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.model.ModelConfig
import moye.wear.wraive.model.WorldBookEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContextStatusTest {
    private val composer = PromptComposer()

    @Test
    fun contextStatusCountsMemoriesTriggeredWorldBooksAndSummary() {
        val assistant = AssistantProfile(
            name = "测试助手",
            systemPrompt = "你是一个简洁的手表助手。",
            memoryEnabled = true,
            worldBookIds = setOf("book-1"),
            maxContextMessages = 2
        )
        val model = ModelConfig(
            id = "m1",
            providerId = "p1",
            maxContextTokens = 16_000,
            maxOutputTokens = 4_000
        )
        val memories = listOf(
            MemoryEntry(assistantId = assistant.id, category = MemoryCategory.IDENTITY, content = "用户喜欢简短回答"),
            MemoryEntry(assistantId = assistant.id, category = MemoryCategory.VOICE, content = "已停用", enabled = false)
        )
        val worldBooks = listOf(
            WorldBookEntry(bookId = "book-1", title = "雾港", keywords = listOf("雾港"), content = "一座常年有雾的港口城市"),
            WorldBookEntry(bookId = "book-1", title = "未命中", keywords = listOf("沙漠"), content = "不会被注入")
        )
        val messages = listOf(
            ChatMessage(conversationId = "c1", role = MessageRole.USER, content = "更早的消息"),
            ChatMessage(conversationId = "c1", role = MessageRole.USER, content = "讲讲雾港的历史"),
            ChatMessage(conversationId = "c1", role = MessageRole.ASSISTANT, content = "雾港位于北岸。")
        )

        val status = composer.estimateContextStatus(
            assistant = assistant,
            model = model,
            memories = memories,
            worldBookEntries = worldBooks,
            messages = messages,
            conversationSummary = "此前讨论了海港地理。"
        )

        assertEquals(16_000, status.contextWindow)
        assertEquals(12_000, status.effectiveInputBudget)
        assertEquals(1, status.memoryCount)
        assertEquals(1, status.worldBookCount)
        assertEquals(3, status.totalMessageCount)
        assertEquals(2, status.includedMessageCount)
        assertTrue(status.hasSummary)
        assertTrue(status.summaryTokens > 0)
        assertTrue(status.memoryWorldBookTokens > 0)
        assertTrue(status.totalTokens > status.historyTokens)
        assertTrue(status.usageRatio in 0f..1f)
    }

    @Test
    fun turnStatusFormatsThinkingDurationAndContextMeta() {
        val status = ChatTurnStatus(
            thinkingStartedAtMs = 1_000L,
            accumulatedThinkingMs = 2_500L,
            memoryCount = 3,
            worldBookCount = 2
        )
        assertEquals("2 世界书 · 3 记忆", status.contextMetaLabel())
        assertEquals(4.0, status.thinkingSeconds(nowMs = 2_500L) ?: 0.0, 0.01)
    }
}
