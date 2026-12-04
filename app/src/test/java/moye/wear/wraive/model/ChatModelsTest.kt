package moye.wear.wraive.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatModelsTest {
    private val gson = Gson()

    @Test
    fun memoryCategoriesRoundTripWithStableNames() {
        MemoryCategory.entries.forEach { category ->
            val memory = MemoryEntry(category = category, content = "durable fact")
            val restored = gson.fromJson(gson.toJson(memory), MemoryEntry::class.java)
            assertEquals(memory, restored)
            assertEquals(category.name, restored.effectiveCategory.name)
        }
    }

    @Test
    fun readsMemoryWrittenByThePublishedRelease() {
        val json = """
            {"a":"memory","b":"assistant","c":"g","d":"长期事实","e":true,"f":1000,"g":2000}
        """.trimIndent()
        assertEquals(
            MemoryEntry("memory", "assistant", MemoryCategory.IDENTITY, "长期事实", true, 1000, 2000),
            gson.fromJson(json, MemoryEntry::class.java)
        )
    }

    @Test
    fun readsMessagesWrittenByThePublishedRelease() {
        // Field and enum aliases were verified against app/release/app-release.apk (0.1.0).
        val json = """
            {
              "a":"message", "b":"conversation", "c":"h", "d":"附件消息", "e":"",
              "f":[{"a":"attachment", "b":"g", "c":"photo.jpg", "d":"data:image/jpeg;base64,YQ==",
                    "e":"image/jpeg", "f":null, "g":1}],
              "g":[{"a":"call", "b":"search", "c":"{}", "d":"provider-call", "e":"result", "f":null}],
              "h":"g", "i":null, "j":"provider", "k":"model",
              "l":{"a":100,"b":20,"c":5}, "m":1000, "n":2000
            }
        """.trimIndent()
        val message = gson.fromJson(json, ChatMessage::class.java)
        assertEquals("message", message.id)
        assertEquals("conversation", message.conversationId)
        assertEquals(MessageRole.USER, message.role)
        assertEquals(MessageStatus.COMPLETE, message.status)
        assertEquals("附件消息", message.content)
        assertEquals(Attachment("attachment", AttachmentKind.IMAGE, "photo.jpg",
            "data:image/jpeg;base64,YQ==", "image/jpeg", sizeBytes = 1), message.attachments.single())
        assertEquals(ToolCall("call", "search", "{}", "provider-call", "result"), message.toolCalls.single())
        assertEquals(TokenUsage(100, 20, 5), message.usage)
        assertEquals(1000L, message.createdAt)
        assertEquals(2000L, message.updatedAt)
        val saved = gson.toJsonTree(message).asJsonObject
        assertTrue(saved.has("attachments"))
        assertEquals("USER", saved["role"].asString)
        assertEquals(message, gson.fromJson(saved, ChatMessage::class.java))
    }

    @Test
    fun readsConversationsWrittenByThePublishedRelease() {
        val json = """
            {"a":"conversation","b":"原会话","c":"assistant","d":1000,"e":2000,
             "f":true,"g":false,"h":false,"i":"摘要","j":"预览"}
        """.trimIndent()
        assertEquals(
            Conversation("conversation", "原会话", "assistant", 1000, 2000,
                pinned = true, summary = "摘要", lastMessagePreview = "预览"),
            gson.fromJson(json, Conversation::class.java)
        )
    }

    @Test
    fun readsAssistantsWrittenByThePublishedRelease() {
        // Obfuscated field letters a..w from minified 0.1.0–0.2.1 release APKs (j = reasoningEnabled).
        val json = """
            {
              "a":"asst-1","b":"Wraive","c":"通用 AI 助手","d":null,"e":"你是助手",
              "f":{"a":"prov-1","b":"gpt-5"},"g":0.7,"h":1.0,"i":4096,
              "j":true,"k":2048,"l":true,"m":"search-1","n":true,"o":false,
              "p":["book-1"],"q":["mcp-1"],"r":{"X-Test":"1"},"s":{"seed":42},
              "t":"1024x1024","u":"auto","v":1,"w":0
            }
        """.trimIndent()
        val assistant = gson.fromJson(json, AssistantProfile::class.java)
        assertEquals("asst-1", assistant.id)
        assertEquals("Wraive", assistant.name)
        assertEquals(ModelRef("prov-1", "gpt-5"), assistant.model)
        assertEquals(0.7, assistant.temperature, 0.001)
        assertEquals(1.0, assistant.topP, 0.001)
        assertEquals(4096, assistant.maxOutputTokens)
        assertTrue(assistant.reasoningEnabled)
        assertEquals(2048, assistant.reasoningBudget)
        assertTrue(assistant.webSearchEnabled)
        assertEquals("search-1", assistant.searchProviderId)
        assertTrue(assistant.memoryEnabled)
        assertTrue(assistant.isBuiltInToolsEnabled)
        assertEquals(setOf("book-1"), assistant.worldBookIds)
        assertEquals(setOf("mcp-1"), assistant.mcpServerIds)
        val saved = gson.toJsonTree(assistant).asJsonObject
        assertTrue(saved.has("reasoningEnabled"))
        assertTrue(saved.has("model"))
        assertEquals(assistant, gson.fromJson(saved, AssistantProfile::class.java))
    }

    @Test
    fun readsRequestLogsWrittenByThePublishedRelease() {
        // Obfuscated field letters a..j from minified 0.1.0–0.2.1 release APKs (g = status, h = usage).
        val json = """
            {
              "a":"log-1","b":"conv-1","c":"prov-1","d":"gpt-5",
              "e":1000,"f":2000,"g":"h","h":{"a":120,"b":80,"c":10},
              "i":null,"j":"完成回复"
            }
        """.trimIndent()
        val log = gson.fromJson(json, RequestLog::class.java)
        assertEquals("log-1", log.id)
        assertEquals("conv-1", log.conversationId)
        assertEquals(1000L, log.startedAt)
        assertEquals(2000L, log.finishedAt)
        assertEquals(RequestStatus.SUCCEEDED, log.status)
        assertEquals(TokenUsage(120, 80, 10), log.usage)
        assertEquals("完成回复", log.responsePreview)
        val saved = gson.toJsonTree(log).asJsonObject
        assertTrue(saved.has("startedAt"))
        assertEquals("SUCCEEDED", saved["status"].asString)
        assertEquals(log, gson.fromJson(saved, RequestLog::class.java))
    }
}
