package moye.wear.wraive.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Dialog
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconToggleButton
import androidx.wear.compose.material3.IconToggleButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import moye.wear.wraive.model.ChatTurnStage
import moye.wear.wraive.model.LiveToolCallLog
import moye.wear.wraive.model.MessageCitation
import moye.wear.wraive.ui.theme.WraiveTokens
import moye.wear.wraive.ui.theme.statusAccentColor
import moye.wear.wraive.ui.theme.statusContainerColor
import moye.wear.wraive.ui.tr

@Composable
internal fun StageActivityCard(
    stage: ChatTurnStage,
    detail: String,
    contextMeta: String = "",
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val container = when (stage) {
        ChatTurnStage.SEARCHING -> colors.secondaryContainer
        ChatTurnStage.COMPACTING -> WraiveTokens.warningContainer
        ChatTurnStage.TOOL_RUNNING -> colors.primaryContainer
        ChatTurnStage.THINKING, ChatTurnStage.EXTRACTING_MEMORY -> colors.tertiaryContainer
        else -> colors.surfaceContainer
    }
    val accent = when (stage) {
        ChatTurnStage.SEARCHING -> colors.secondary
        ChatTurnStage.COMPACTING -> WraiveTokens.warning
        ChatTurnStage.TOOL_RUNNING -> colors.primary
        ChatTurnStage.THINKING, ChatTurnStage.EXTRACTING_MEMORY -> colors.tertiary
        else -> colors.primary
    }
    val onContainer = when (stage) {
        ChatTurnStage.SEARCHING -> colors.onSecondaryContainer
        ChatTurnStage.COMPACTING -> WraiveTokens.onWarningContainer
        ChatTurnStage.TOOL_RUNNING -> colors.onPrimaryContainer
        ChatTurnStage.THINKING, ChatTurnStage.EXTRACTING_MEMORY -> colors.onTertiaryContainer
        else -> colors.onSurface
    }
    Card(
        onClick = {},
        enabled = false,
        shape = CircleShape,
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = onContainer),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.8.dp)
            }
            Text(
                text = tr(detail),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = onContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (contextMeta.isNotEmpty()) {
                Text(
                    text = tr(contextMeta),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = onContainer.copy(alpha = 0.84f),
                    maxLines = 1,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WraiveTokens.background.copy(alpha = 0.26f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun SearchSourcesCard(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(0.75.dp, colors.secondary.copy(alpha = 0.24f)),
        colors = CardDefaults.cardColors(
            containerColor = colors.secondaryContainer.copy(alpha = 0.88f),
            contentColor = colors.onSecondaryContainer
        ),
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.secondary.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(13.dp), tint = colors.secondary)
            }
            Text(
                text = tr("已检索 $count 篇资料"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = colors.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = tr("查看 ›"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.secondary,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.secondary.copy(alpha = 0.16f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
internal fun SearchSourcesDialog(
    visible: Boolean,
    citations: List<MessageCitation>,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current
    Dialog(visible = true, onDismissRequest = onDismiss) {
        WearListScreen(
            title = "联网参考资料",
            edgeButton = { WearBackButton(onDismiss) }
        ) {
            if (citations.isEmpty()) {
                surfaceItem(key = "empty-sources") {
                    WearEmptyCard("暂无来源", "本条回复未附带网页引用。", icon = Icons.Default.Language)
                }
            } else {
                citations.forEachIndexed { index, citation ->
                    surfaceItem(key = "src-$index-${citation.url}") {
                        val host = remember(citation.url) {
                            runCatching { Uri.parse(citation.url).host.orEmpty() }.getOrDefault("")
                        }
                        WearActionButton(
                            label = "[${index + 1}] ${citation.title.ifBlank { host.ifBlank { citation.url } }}",
                            secondary = host.ifBlank { citation.url },
                            icon = Icons.Default.Language,
                            onClick = {
                                val parsed = runCatching { Uri.parse(citation.url) }.getOrNull()
                                if (parsed != null && (parsed.scheme == "http" || parsed.scheme == "https")) {
                                    try {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, parsed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    } catch (_: ActivityNotFoundException) {
                                        // Watch has no browser installed.
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ToolCallTimelineCard(
    log: LiveToolCallLog,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tint = statusAccentColor(log.status)
    val container = statusContainerColor(log.status)
    val statusText = when (log.status) {
        "running" -> "执行中"
        "succeeded" -> "已完成"
        "failed" -> "失败"
        else -> log.status
    }
    val showFailureDetail = log.status == "failed" && log.detail.isNotBlank()
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = if (showFailureDetail) CardDefaults.shape else CircleShape,
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.26f)),
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                when (log.status) {
                    "running" -> CircularProgressIndicator(Modifier.size(11.dp), strokeWidth = 1.8.dp)
                    "succeeded" -> Icon(Icons.Default.Check, null, Modifier.size(13.dp), tint = WraiveTokens.success)
                    "failed" -> Icon(Icons.Default.ErrorOutline, null, Modifier.size(13.dp), tint = WraiveTokens.danger)
                    else -> Icon(Icons.Default.Build, null, Modifier.size(13.dp), tint = tint)
                }
            }
            Text(
                text = log.name.ifBlank { tr("工具") },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = tr(statusText),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WraiveTokens.background.copy(alpha = 0.28f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        if (showFailureDetail) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = log.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun ToolCallDetailDialog(
    log: LiveToolCallLog?,
    onDismiss: () -> Unit
) {
    if (log == null) return
    val statusText = when (log.status) {
        "running" -> "执行中"
        "succeeded" -> "已完成"
        "failed" -> "失败"
        else -> log.status
    }
    Dialog(visible = true, onDismissRequest = onDismiss) {
        WearListScreen(
            title = log.name.ifBlank { "工具调用" },
            edgeButton = { WearBackButton(onDismiss) }
        ) {
            surfaceItem(key = "tool-status") {
                WearStatusCard(
                    title = log.name.ifBlank { tr("工具") },
                    statusKey = log.status,
                    statusLabel = statusText,
                    icon = Icons.Default.Build
                )
            }
            if (log.arguments.isNotBlank()) {
                surfaceItem(key = "tool-args") {
                    WearInfoCard("调用参数", log.arguments.take(1200))
                }
            }
            if (log.detail.isNotBlank()) {
                surfaceItem(key = "tool-result") {
                    WearInfoCard(
                        title = if (log.status == "failed") "错误信息" else "返回结果",
                        description = log.detail.take(2400)
                    )
                }
            }
        }
    }
}

@Composable
internal fun CapabilityToggleButtonGroup(
    reasoningEnabled: Boolean,
    webSearchEnabled: Boolean,
    memoryEnabled: Boolean,
    enabled: Boolean = true,
    transformation: SurfaceTransformation? = null,
    modifier: Modifier = Modifier,
    onToggleReasoning: () -> Unit,
    onToggleWebSearch: () -> Unit,
    onToggleMemory: () -> Unit
) {
    ButtonGroup(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        spacing = 6.dp,
        transformation = transformation
    ) {
        val iThinking = remember { MutableInteractionSource() }
        IconToggleButton(
            checked = reasoningEnabled,
            onCheckedChange = { onToggleReasoning() },
            enabled = enabled,
            interactionSource = iThinking,
            modifier = Modifier
                .height(IconToggleButtonDefaults.Size)
                .animateWidth(iThinking),
            shapes = IconToggleButtonDefaults.variantAnimatedShapes()
        ) {
            Icon(
                Icons.Default.Psychology,
                contentDescription = tr("深度思考"),
                modifier = Modifier.size(IconToggleButtonDefaults.DefaultIconSize)
            )
        }

        val iSearch = remember { MutableInteractionSource() }
        IconToggleButton(
            checked = webSearchEnabled,
            onCheckedChange = { onToggleWebSearch() },
            enabled = enabled,
            interactionSource = iSearch,
            modifier = Modifier
                .height(IconToggleButtonDefaults.Size)
                .animateWidth(iSearch),
            shapes = IconToggleButtonDefaults.variantAnimatedShapes()
        ) {
            Icon(
                Icons.Default.Language,
                contentDescription = tr("联网搜索"),
                modifier = Modifier.size(IconToggleButtonDefaults.DefaultIconSize)
            )
        }

        val iMemory = remember { MutableInteractionSource() }
        IconToggleButton(
            checked = memoryEnabled,
            onCheckedChange = { onToggleMemory() },
            enabled = enabled,
            interactionSource = iMemory,
            modifier = Modifier
                .height(IconToggleButtonDefaults.Size)
                .animateWidth(iMemory),
            shapes = IconToggleButtonDefaults.variantAnimatedShapes()
        ) {
            Icon(
                Icons.Default.Memory,
                contentDescription = tr("长期记忆"),
                modifier = Modifier.size(IconToggleButtonDefaults.DefaultIconSize)
            )
        }
    }
}
