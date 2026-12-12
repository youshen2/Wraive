package moye.wear.wraive.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.LiveToolCallLog
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.model.MessageStatus
import moye.wear.wraive.ui.components.ConfirmActionDialog
import moye.wear.wraive.ui.components.FullScreenEditor
import moye.wear.wraive.ui.components.LocalButtonPaddingModifier
import moye.wear.wraive.ui.components.LocalItemTransformModifier
import moye.wear.wraive.ui.components.LocalSurfaceTransformation
import moye.wear.wraive.ui.components.SearchSourcesDialog
import moye.wear.wraive.ui.components.ToolCallDetailDialog
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearInfoCard
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearReaderDialog
import moye.wear.wraive.ui.components.WearTextField
import moye.wear.wraive.ui.theme.formatCacheHitPercent
import moye.wear.wraive.ui.theme.formatCharCount
import moye.wear.wraive.ui.theme.formatTokenCount
import moye.wear.wraive.ui.tr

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
    var showFullText by remember(message.id) { mutableStateOf(false) }
    var showFullReasoning by remember(message.id) { mutableStateOf(false) }
    var showSources by remember(message.id) { mutableStateOf(false) }
    var inspectingTool by remember(message.id) { mutableStateOf<LiveToolCallLog?>(null) }
    var confirmingDelete by remember(message.id) { mutableStateOf(false) }
    val hasHtml = remember(message.content) { HTML_TAG_REGEX.containsMatchIn(message.content) }
    val citations = message.providerContent?.citations.orEmpty()
    val authorTitle = if (message.role == MessageRole.USER) "你" else "助手"

    WearListScreen("消息操作") {
        surfaceItem(key = "preview") {
            val header = buildString {
                if (showProvider && (providerName != null || message.providerId != null)) {
                    append(providerName ?: message.providerId.orEmpty())
                    if (!message.modelId.isNullOrBlank()) append(" · ${message.modelId}")
                }
            }.ifBlank { authorTitle }
            val stats = buildList {
                if (message.usage.totalTokens > 0) {
                    add(
                        "输入 ${formatTokenCount(message.usage.inputTokens.toLong())} · " +
                            "输出 ${formatTokenCount(message.usage.outputTokens.toLong())}"
                    )
                    formatCacheHitPercent(message.usage.cachedTokens, message.usage.inputTokens)?.let { pct ->
                        add("缓存命中 $pct%")
                    }
                }
                if (message.content.isNotBlank()) add(formatCharCount(message.content))
                if (message.status == MessageStatus.CANCELLED) add("已停止")
                if (message.status == MessageStatus.FAILED) add("回复失败")
            }.joinToString(" · ")
            val snippet = message.content.take(160).ifBlank { message.reasoning.take(160) }
            val body = listOf(stats, snippet).filter(String::isNotBlank).joinToString("\n")
            WearInfoCard(title = header, description = body)
        }
        surfaceItem(key = "read-copy-group") {
            val readInteraction = remember { MutableInteractionSource() }
            val copyInteraction = remember { MutableInteractionSource() }
            ButtonGroup(
                modifier = Modifier
                    .then(LocalButtonPaddingModifier.current)
                    .fillMaxWidth()
                    .then(LocalItemTransformModifier.current),
                contentPadding = PaddingValues(0.dp),
                spacing = 6.dp,
                transformation = LocalSurfaceTransformation.current
            ) {
                Button(
                    onClick = { showFullText = true },
                    enabled = message.content.isNotBlank(),
                    interactionSource = readInteraction,
                    modifier = Modifier.animateWidth(readInteraction),
                    colors = ButtonDefaults.filledTonalButtonColors()
                ) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(tr("全屏"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Button(
                    onClick = onCopy,
                    interactionSource = copyInteraction,
                    modifier = Modifier.animateWidth(copyInteraction),
                    colors = ButtonDefaults.filledTonalButtonColors()
                ) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(tr("复制"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (message.reasoning.isNotBlank()) {
            surfaceItem(key = "full-reasoning") {
                WearActionButton(
                    label = "完整思考过程",
                    secondary = formatCharCount(message.reasoning),
                    icon = Icons.Default.Psychology,
                    onClick = { showFullReasoning = true }
                )
            }
        }
        if (citations.isNotEmpty()) {
            surfaceItem(key = "citations") {
                WearActionButton(
                    label = "联网来源",
                    secondary = "${citations.size} 篇参考资料",
                    icon = Icons.Default.Language,
                    onClick = { showSources = true }
                )
            }
        }
        if (message.toolCalls.isNotEmpty()) {
            message.toolCalls.forEachIndexed { idx, call ->
                surfaceItem(key = "tool-$idx-${call.id}") {
                    WearActionButton(
                        label = call.name.ifBlank { "工具调用" },
                        secondary = if (call.error != null) "执行失败" else "查看调用参数与结果",
                        icon = Icons.Default.Build,
                        onClick = {
                            inspectingTool = LiveToolCallLog(
                                id = call.id,
                                name = call.name,
                                arguments = call.arguments,
                                status = if (call.error != null) "failed" else "succeeded",
                                detail = call.error ?: call.result.orEmpty()
                            )
                        }
                    )
                }
            }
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

    WearReaderDialog(
        visible = showFullText,
        title = authorTitle,
        content = message.content,
        badge = "全文阅读",
        icon = Icons.Default.Description,
        onDismiss = { showFullText = false }
    )
    WearReaderDialog(
        visible = showFullReasoning,
        title = "思考过程",
        content = message.reasoning,
        badge = "完整推理",
        icon = Icons.Default.Psychology,
        onDismiss = { showFullReasoning = false }
    )
    SearchSourcesDialog(
        visible = showSources,
        citations = citations,
        onDismiss = { showSources = false }
    )
    ToolCallDetailDialog(
        log = inspectingTool,
        onDismiss = { inspectingTool = null }
    )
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
