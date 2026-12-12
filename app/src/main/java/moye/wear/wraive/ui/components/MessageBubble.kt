package moye.wear.wraive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import coil.compose.AsyncImage
import moye.wear.wraive.model.Attachment
import moye.wear.wraive.model.AttachmentKind
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.LiveToolCallLog
import moye.wear.wraive.model.MessageCitation
import moye.wear.wraive.model.MessageRole
import moye.wear.wraive.model.MessageStatus
import moye.wear.wraive.ui.theme.WraiveTokens
import moye.wear.wraive.ui.theme.formatCacheHitSuffix
import moye.wear.wraive.ui.theme.formatCharCount
import moye.wear.wraive.ui.theme.formatTokenCount
import moye.wear.wraive.ui.tr
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun MessageBubble(
    message: ChatMessage,
    showReasoning: Boolean,
    markdownEnabled: Boolean,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    onReasoningToggle: () -> Unit,
    reasoningExpanded: Boolean,
    part: MessagePart = MessagePart.FULL,
    reasoningText: String = "",
    assistantName: String = "",
    contextMeta: String = "",
    thinkingSeconds: Double? = null,
    onOpenSources: ((List<MessageCitation>) -> Unit)? = null,
    onInspectTool: ((LiveToolCallLog) -> Unit)? = null,
    onRetry: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    if (part == MessagePart.REASONING) {
        val blockShape = RoundedCornerShape(14.dp)
        SelectionContainer(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .clip(blockShape)
                .background(colors.tertiaryContainer.copy(alpha = 0.50f))
                .border(0.75.dp, colors.tertiary.copy(alpha = 0.22f), blockShape)
        ) {
            Text(
                text = reasoningText.removeSuffix("\n"),
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                color = colors.onTertiaryContainer.copy(alpha = 0.90f)
            )
        }
        return
    }
    if (message.role == MessageRole.TOOL) {
        val call = message.toolCalls.firstOrNull()
        val log = remember(message.id, message.status, message.content, call) {
            LiveToolCallLog(
                id = call?.id ?: message.id,
                name = call?.name.orEmpty(),
                arguments = call?.arguments.orEmpty(),
                status = when (message.status) {
                    MessageStatus.FAILED -> "failed"
                    MessageStatus.STREAMING -> "running"
                    else -> "succeeded"
                },
                detail = message.content
            )
        }
        ToolCallTimelineCard(
            log = log,
            onClick = onInspectTool?.let { inspect -> { inspect(log) } },
            modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        return
    }

    val mine = message.role == MessageRole.USER
    val assistant = message.role == MessageRole.ASSISTANT
    val streaming = message.status == MessageStatus.STREAMING
    val container = when {
        mine -> colors.primaryContainer
        assistant -> colors.surfaceContainer
        else -> colors.surfaceContainerLow
    }
    val contentColor = if (mine) {
        colors.onPrimaryContainer
    } else {
        colors.onSurface
    }
    val borderColor = when {
        streaming && assistant -> colors.primary.copy(alpha = 0.48f)
        mine -> colors.primary.copy(alpha = 0.24f)
        else -> colors.outlineVariant.copy(alpha = 0.55f)
    }
    val shape = when (part) {
        MessagePart.HEADER -> RoundedCornerShape(
            topStart = 12.dp,
            topEnd = 26.dp,
            bottomStart = 14.dp,
            bottomEnd = 14.dp
        )
        MessagePart.FOOTER -> RoundedCornerShape(
            topStart = 14.dp,
            topEnd = 14.dp,
            bottomStart = 26.dp,
            bottomEnd = 26.dp
        )
        else -> RoundedCornerShape(
            topStart = if (assistant) 12.dp else 26.dp,
            topEnd = 26.dp,
            bottomStart = 26.dp,
            bottomEnd = if (mine) 10.dp else 26.dp
        )
    }
    val timestamp = remember(message.createdAt) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(message.createdAt))
    }
    val tokenMeta = remember(message.usage, assistant, streaming) {
        if (assistant && !streaming && message.usage.totalTokens > 0) {
            "${formatTokenCount(message.usage.inputTokens.toLong())}↑ " +
                "${formatTokenCount(message.usage.outputTokens.toLong())}↓" +
                formatCacheHitSuffix(message.usage.cachedTokens, message.usage.inputTokens)
        } else {
            ""
        }
    }
    var previewImage by remember(message.id) { mutableStateOf<Attachment?>(null) }
    var localShowSources by remember(message.id) { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (mine) 10.dp else 2.dp, end = if (mine) 2.dp else 4.dp),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 264.dp)
                .clip(shape)
                .background(container)
                .border(if (streaming && assistant) 1.dp else 0.8.dp, borderColor, shape)
                .combinedClickable(
                    onClick = {
                        if (!assistant && showReasoning && message.reasoning.isNotBlank()) {
                            onReasoningToggle()
                        }
                    },
                    onLongClick = onLongClick
                )
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (part == MessagePart.FOOTER) 9.dp else 11.dp,
                    bottom = if (part == MessagePart.HEADER) 9.dp else 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (assistant) 8.dp else 6.dp)
        ) {
            if (assistant && part != MessagePart.FOOTER) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (streaming) {
                            CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.8.dp)
                        } else {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = assistantName.ifBlank { tr("助手") },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val timeLabel = if (streaming) tr("生成中") else timestamp
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (streaming) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (streaming) colors.primary else contentColor.copy(alpha = 0.72f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (streaming) colors.primaryContainer.copy(alpha = 0.9f)
                                else WraiveTokens.background.copy(alpha = 0.24f)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            } else if (!assistant) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr(if (mine) "你" else "助手"),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = contentColor.copy(alpha = 0.72f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(WraiveTokens.background.copy(alpha = 0.24f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (assistant && part != MessagePart.FOOTER && showReasoning && message.reasoning.isNotBlank()) {
                val isThinkingNow = streaming && message.content.isBlank()
                val reasoningBadge = remember(message.reasoning.length, thinkingSeconds, isThinkingNow) {
                    val chars = formatCharCount(message.reasoning)
                    if (!isThinkingNow && thinkingSeconds != null && thinkingSeconds >= 0.2) {
                        String.format(Locale.US, "%.1fs · %s", thinkingSeconds, chars)
                    } else {
                        chars
                    }
                }
                ReasoningHeaderPill(
                    thinking = isThinkingNow,
                    expanded = reasoningExpanded,
                    metaBadge = reasoningBadge,
                    onToggle = onReasoningToggle
                )
            } else if (!assistant && showReasoning && message.reasoning.isNotBlank()) {
                Text(
                    text = tr(if (reasoningExpanded) "思考过程" else "思考过程 · 点击展开"),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.68f)
                )
                if (reasoningExpanded) {
                    SelectionContainer {
                        Text(
                            text = message.reasoning,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            val citations = message.providerContent?.citations.orEmpty()
            if (assistant && part != MessagePart.HEADER && citations.isNotEmpty()) {
                SearchSourcesCard(
                    count = citations.size,
                    onClick = {
                        if (onOpenSources != null) onOpenSources(citations) else localShowSources = true
                    }
                )
            }

            if (part != MessagePart.HEADER && message.content.isNotBlank()) {
                SelectionContainer {
                    if (markdownEnabled) {
                        MarkdownMessageText(message.content, contentColor)
                    } else {
                        Text(
                            text = message.content,
                            color = contentColor,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp)
                        )
                    }
                }
            }

            message.attachments.takeIf { part != MessagePart.HEADER }.orEmpty().forEach { attachment ->
                if (attachment.kind == AttachmentKind.IMAGE) {
                    AsyncImage(
                        model = attachment.uri,
                        contentDescription = attachment.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { previewImage = attachment },
                        contentScale = ContentScale.Crop
                    )
                    attachment.extractedText?.takeIf(String::isNotBlank)?.let { revisedPrompt ->
                        Text(
                            text = revisedPrompt,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.72f),
                            maxLines = 3
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(WraiveTokens.background.copy(alpha = 0.26f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            Icons.Default.AttachFile,
                            contentDescription = null,
                            modifier = Modifier.size(11.dp),
                            tint = colors.primary
                        )
                        Text(
                            text = tr("附件 · ${attachment.name}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (assistant && part != MessagePart.HEADER) {
                AssistantMessageStatus(message, showReasoning, onRetry)
                if (tokenMeta.isNotEmpty() || contextMeta.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (tokenMeta.isNotEmpty()) {
                            Text(
                                text = tokenMeta,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = contentColor.copy(alpha = 0.72f),
                                maxLines = 1,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(WraiveTokens.background.copy(alpha = 0.22f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (contextMeta.isNotEmpty()) {
                            Text(
                                text = tr(contextMeta),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = colors.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.tertiaryContainer.copy(alpha = 0.65f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            } else if (!assistant && message.status != MessageStatus.COMPLETE) {
                val status = when (message.status) {
                    MessageStatus.STREAMING -> "生成中"
                    MessageStatus.FAILED -> "失败"
                    MessageStatus.CANCELLED -> "已停止"
                    MessageStatus.COMPLETE -> ""
                }
                if (status.isNotEmpty()) {
                    Text(
                        text = tr(status),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.68f)
                    )
                }
            }

            message.error?.takeIf { part != MessagePart.HEADER }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.error
                )
            }
        }
    }

    if (localShowSources) {
        SearchSourcesDialog(
            visible = true,
            citations = message.providerContent?.citations.orEmpty(),
            onDismiss = { localShowSources = false }
        )
    }

    previewImage?.let { attachment ->
        var scale by remember(attachment.uri) { mutableStateOf(1f) }
        var offset by remember(attachment.uri) { mutableStateOf(Offset.Zero) }
        val transformState = rememberTransformableState { _, zoom, pan, _ ->
            scale = (scale * zoom).coerceIn(1f, 5f)
            offset = if (scale == 1f) Offset.Zero else offset + pan
        }
        Dialog(
            onDismissRequest = { previewImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .clickable { previewImage = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = attachment.uri,
                    contentDescription = attachment.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                        .transformable(transformState)
                        .clickable { }
                )
            }
        }
    }
}

@Composable
private fun ReasoningHeaderPill(
    thinking: Boolean,
    expanded: Boolean,
    metaBadge: String,
    onToggle: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val expansionState = tr(if (expanded) "已展开" else "已收起")
    Card(
        onClick = onToggle,
        shape = CircleShape,
        border = BorderStroke(0.75.dp, colors.tertiary.copy(alpha = 0.28f)),
        colors = CardDefaults.cardColors(
            containerColor = colors.tertiaryContainer.copy(alpha = 0.88f),
            contentColor = colors.onTertiaryContainer
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { stateDescription = expansionState }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.tertiary.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                if (thinking) {
                    CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.8.dp)
                } else {
                    Icon(
                        Icons.Default.Psychology,
                        contentDescription = null,
                        tint = colors.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = tr(if (thinking) "思考中" else "思考过程"),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onTertiaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (metaBadge.isNotBlank()) {
                Text(
                    text = metaBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = colors.onTertiaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WraiveTokens.background.copy(alpha = 0.26f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = colors.tertiary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun AssistantMessageStatus(
    message: ChatMessage,
    showReasoning: Boolean,
    onRetry: (() -> Unit)? = null
) {
    val streaming = message.status == MessageStatus.STREAMING
    // The reasoning header already communicates progress while thinking.
    if (message.status == MessageStatus.COMPLETE ||
        (streaming && showReasoning && message.reasoning.isNotBlank() && message.content.isBlank())
    ) return
    val label = when (message.status) {
        MessageStatus.STREAMING -> when {
            message.content.isNotBlank() -> "回复中"
            message.reasoning.isNotBlank() -> "思考中"
            else -> "等待回复"
        }
        MessageStatus.FAILED -> "回复失败"
        MessageStatus.CANCELLED -> "已停止"
        MessageStatus.COMPLETE -> return
    }
    val tint = when (message.status) {
        MessageStatus.FAILED -> MaterialTheme.colorScheme.error
        MessageStatus.CANCELLED -> WraiveTokens.warning
        else -> MaterialTheme.colorScheme.primary
    }
    val pillBg = when (message.status) {
        MessageStatus.FAILED -> WraiveTokens.dangerContainer
        MessageStatus.CANCELLED -> WraiveTokens.warningContainer
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(CircleShape)
                .background(pillBg)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            if (streaming) {
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.8.dp)
            } else {
                Icon(
                    if (message.status == MessageStatus.FAILED) Icons.Default.ErrorOutline
                    else Icons.Default.StopCircle,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = tint
                )
            }
            Text(
                text = tr(label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = tint
            )
        }
        if (onRetry != null && (message.status == MessageStatus.FAILED || message.status == MessageStatus.CANCELLED)) {
            FilledTonalButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = MaterialTheme.colorScheme.primary
                ),
                icon = {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(tr("重新生成"), style = MaterialTheme.typography.labelSmall)
                }
            )
        }
    }
}
