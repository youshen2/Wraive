package moye.wear.wraive.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.material3.MaterialTheme
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.ui.components.ConfirmActionDialog
import moye.wear.wraive.ui.components.FullScreenEditor
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearInfoCard
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearTextField

private val HTML_TAG_REGEX = Regex("<([a-zA-Z][^>]*)>")

@Composable
fun MessageActionsScreen(
    message: ChatMessage,
    showProvider: Boolean,
    providerName: String? = null,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onEdit: (String, Boolean) -> Unit,
    onBranch: () -> Unit,
    onRegenerate: () -> Unit,
    onShareImages: (() -> Unit)?,
    onDelete: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var editedText by remember(message.id) { mutableStateOf(message.content) }
    var showHtml by remember(message.id) { mutableStateOf(false) }
    var confirmingDelete by remember(message.id) { mutableStateOf(false) }
    val hasHtml = remember(message.content) { HTML_TAG_REGEX.containsMatchIn(message.content) }
    WearListScreen("消息操作") {
        surfaceItem(key = "preview") {
            val meta = buildString {
                if (showProvider && (providerName != null || message.providerId != null)) {
                    append(providerName ?: message.providerId.orEmpty())
                    if (!message.modelId.isNullOrBlank()) append(" · ${message.modelId}")
                }
                if (message.usage.totalTokens > 0) {
                    if (isNotEmpty()) append("\n")
                    append("输入 ${message.usage.inputTokens} · 输出 ${message.usage.outputTokens} tokens")
                }
            }
            WearInfoCard(
                title = meta.ifBlank { if (message.role == MessageRole.USER) "你" else "助手" },
                description = message.content.take(180).ifBlank { message.reasoning.take(180) }
            )
        }
        surfaceItem(key = "copy") {
            WearActionButton("复制", onCopy, icon = Icons.Default.ContentCopy)
        }
        if (hasHtml) {
            surfaceItem(key = "preview-html") {
                WearActionButton("预览 HTML", { showHtml = true }, icon = Icons.Default.Code)
            }
        }
        if (message.role == MessageRole.ASSISTANT) {
            surfaceItem(key = "speak") {
                WearActionButton("朗读", onSpeak, icon = Icons.AutoMirrored.Filled.VolumeUp)
            }
            surfaceItem(key = "regenerate") {
                WearActionButton("重新生成", onRegenerate, icon = Icons.Default.Refresh, primary = true)
            }
        }
        onShareImages?.let { share ->
            surfaceItem(key = "share-images") {
                WearActionButton("分享图片", share, icon = Icons.Default.Share)
            }
        }
        if (message.role == MessageRole.USER) {
            surfaceItem(key = "edit") {
                WearActionButton("编辑", { editing = true }, icon = Icons.Default.Edit, primary = true)
            }
        }
        surfaceItem(key = "branch") {
            WearActionButton(
                "从此处创建分支",
                onBranch,
                icon = Icons.AutoMirrored.Filled.CallSplit
            )
        }
        surfaceItem(key = "delete") {
            WearActionButton(
                "删除消息",
                { confirmingDelete = true },
                icon = Icons.Default.Delete,
                danger = true
            )
        }
    }
    FullScreenEditor(
        visible = editing,
        title = "编辑消息",
        onDismiss = { editing = false },
        saveEnabled = editedText.isNotBlank(),
        saveLabel = "保存并重发",
        onSave = {
            onEdit(editedText, true)
            editing = false
        }
    ) {
        item { WearTextField(editedText, { editedText = it }, "内容", maxLines = 12) }
        surfaceItem(key = "save-only") {
            WearActionButton(
                label = "仅保存修改",
                enabled = editedText.isNotBlank(),
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = {
                    onEdit(editedText, false)
                    editing = false
                }
            )
        }
    }
    ConfirmActionDialog(
        visible = confirmingDelete,
        title = "删除消息？",
        message = "删除后，这条消息将无法恢复。",
        confirmLabel = "确认删除",
        onDismiss = { confirmingDelete = false },
        onConfirm = {
            confirmingDelete = false
            onDelete()
        }
    )
    if (showHtml) {
        Dialog(
            onDismissRequest = { showHtml = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = false
                        settings.allowFileAccess = false
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { webView ->
                    webView.loadDataWithBaseURL(
                        null,
                        message.content,
                        "text/html",
                        "UTF-8",
                        null
                    )
                },
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            )
        }
    }
}
