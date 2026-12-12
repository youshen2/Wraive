package moye.wear.wraive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.LinearProgressIndicator
import androidx.wear.compose.material3.LinearProgressIndicatorDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import kotlinx.coroutines.launch
import moye.wear.wraive.model.CompactionResult
import moye.wear.wraive.model.ContextStatusSnapshot
import moye.wear.wraive.model.Conversation
import moye.wear.wraive.ui.theme.WraiveTokens
import moye.wear.wraive.ui.theme.formatTokenCount
import moye.wear.wraive.ui.tr

@Composable
internal fun ConversationStatusCard(
    reasoningEnabled: Boolean,
    webSearchEnabled: Boolean,
    memoryEnabled: Boolean,
    worldBookActive: Boolean,
    contextStatus: ContextStatusSnapshot?,
    isCompacting: Boolean,
    onOpenPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val total = contextStatus?.totalTokens?.toLong() ?: 0L
    val budget = contextStatus?.effectiveInputBudget?.toLong()?.coerceAtLeast(1L) ?: 1L
    val ratio = contextStatus?.usageRatio?.coerceIn(0f, 1f) ?: 0f
    val pct = (ratio * 100f).toInt()
    val meterColor = when {
        isCompacting -> WraiveTokens.warning
        ratio >= 0.85f -> WraiveTokens.danger
        ratio >= 0.65f -> WraiveTokens.warning
        else -> colors.primary
    }

    Card(
        onClick = onOpenPanel,
        modifier = modifier.fillMaxWidth(),
        shape = CardDefaults.shape,
        border = BorderStroke(0.75.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isCompacting) {
                CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 2.dp)
                Text(
                    text = tr("正在压缩上下文…"),
                    style = MaterialTheme.typography.labelSmall,
                    color = WraiveTokens.warning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = if (contextStatus != null) {
                        "${formatTokenCount(total)}/${formatTokenCount(budget)} · $pct%"
                    } else {
                        tr("左滑打开面板")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (ratio >= 0.80f) meterColor else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (reasoningEnabled) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Psychology, null, Modifier.size(11.dp), tint = colors.tertiary)
                    }
                }
                if (webSearchEnabled) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Language, null, Modifier.size(11.dp), tint = colors.secondary)
                    }
                }
                if (memoryEnabled) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Memory, null, Modifier.size(11.dp), tint = colors.primary)
                    }
                }
                if (worldBookActive) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(11.dp), tint = colors.primary)
                    }
                }
            }
        }
        if (contextStatus != null && !isCompacting) {
            Spacer(Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth(),
                strokeWidth = LinearProgressIndicatorDefaults.StrokeWidthSmall,
                colors = ProgressIndicatorDefaults.colors(
                    indicatorColor = meterColor,
                    trackColor = colors.surfaceContainerHigh
                )
            )
        }
    }
}

@Composable
internal fun ChatControlPanelPage(
    conversation: Conversation,
    assistantName: String,
    modelLabel: String,
    contextStatus: ContextStatusSnapshot?,
    reasoningEnabled: Boolean,
    webSearchEnabled: Boolean,
    memoryEnabled: Boolean,
    generating: Boolean,
    isCompacting: Boolean,
    sessionTokensUsed: Long,
    sessionBudgetLimit: Int?,
    dailyBudgetUsed: Long,
    dailyBudgetLimit: Int?,
    onToggleReasoning: (() -> Unit)?,
    onToggleWebSearch: (() -> Unit)?,
    onToggleMemory: (() -> Unit)?,
    onCompactContext: (suspend () -> CompactionResult)?,
    onOpenSummary: ((String) -> Unit)?,
    onConversationActions: (() -> Unit)?,
    onOpenAssistants: (() -> Unit)?
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val isRound = LocalConfiguration.current.isScreenRound
    val scope = rememberCoroutineScope()
    var compactingLocally by remember(conversation.id) { mutableStateOf(false) }
    var compactionFeedback by remember(conversation.id) { mutableStateOf<Pair<String, String>?>(null) }
    val busyCompacting = isCompacting || compactingLocally

    val total = contextStatus?.totalTokens?.toLong() ?: 0L
    val budget = contextStatus?.effectiveInputBudget?.toLong()?.coerceAtLeast(1L) ?: 1L
    val window = contextStatus?.contextWindow?.toLong() ?: budget
    val ratio = contextStatus?.usageRatio?.coerceIn(0f, 1f) ?: 0f
    val percent = (ratio * 100f).toInt()
    val meterColor = when {
        busyCompacting -> WraiveTokens.warning
        ratio >= 0.85f -> WraiveTokens.danger
        ratio >= 0.65f -> WraiveTokens.warning
        else -> MaterialTheme.colorScheme.primary
    }

    val runCompact: () -> Unit = {
        val compact = onCompactContext
        if (compact != null && !busyCompacting && !generating) {
            compactingLocally = true
            scope.launch {
                runCatching { compact() }
                    .onSuccess { res ->
                        compactionFeedback = "压缩完成" to
                            "已归档 ${res.compactedMessageCount} 条较早消息，预计节省约 ${formatTokenCount(res.estimatedSavedTokens.toLong())} tokens。"
                    }
                    .onFailure { error ->
                        compactionFeedback = "无法压缩上下文" to (error.message ?: "请稍后重试")
                    }
                compactingLocally = false
            }
        }
    }

    ScreenScaffold(scrollState = listState) { padding ->
        TransformingLazyColumn(
            state = listState,
            rotaryScrollableBehavior = rememberChatRotaryScrollableBehavior(listState),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            with(WearFisheyeScope(this, transformationSpec, isRound)) {
                surfaceItem(key = "panel-header") {
                    ListHeader(
                        modifier = Modifier
                            .then(LocalHeaderPaddingModifier.current)
                            .fillMaxWidth()
                            .then(LocalItemTransformModifier.current),
                        transformation = LocalSurfaceTransformation.current
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = tr("会话面板"),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = modelLabel.ifBlank { assistantName.ifBlank { conversation.title } },
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (onToggleReasoning != null && onToggleWebSearch != null && onToggleMemory != null) {
                    surfaceItem(key = "panel-capabilities") {
                        CapabilityToggleButtonGroup(
                            reasoningEnabled = reasoningEnabled,
                            webSearchEnabled = webSearchEnabled,
                            memoryEnabled = memoryEnabled,
                            enabled = !busyCompacting,
                            transformation = LocalSurfaceTransformation.current,
                            modifier = Modifier
                                .then(LocalButtonPaddingModifier.current)
                                .fillMaxWidth()
                                .then(LocalItemTransformModifier.current),
                            onToggleReasoning = onToggleReasoning,
                            onToggleWebSearch = onToggleWebSearch,
                            onToggleMemory = onToggleMemory
                        )
                    }
                }

                if (contextStatus != null) {
                    surfaceItem(key = "panel-context-gauge") {
                        WearMetricCard(
                            title = if (busyCompacting) "正在压缩上下文" else "上下文容量",
                            value = "$percent%",
                            detail = "${formatTokenCount(total)} / ${formatTokenCount(budget)} · ${tr("窗口")} ${formatTokenCount(window)}",
                            progress = ratio,
                            accent = meterColor,
                            onClick = if (onCompactContext != null && !generating && !busyCompacting) runCompact else null
                        )
                    }

                    surfaceItem(key = "panel-token-breakdown") {
                        TitleCard(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .then(LocalCardPaddingModifier.current)
                                .fillMaxWidth()
                                .then(LocalItemTransformModifier.current),
                            transformation = LocalSurfaceTransformation.current,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                titleColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            title = { Text(tr("Token 构成"), style = MaterialTheme.typography.titleSmall) }
                        ) {
                            val histTotal = (contextStatus.historyTokens + contextStatus.summaryTokens).toLong()
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${tr("系统与工具")}：${formatTokenCount(contextStatus.systemTokens.toLong())}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${tr("记忆与世界书")}：${formatTokenCount(contextStatus.memoryWorldBookTokens.toLong())}（${contextStatus.memoryCount} ${tr("记忆")} · ${contextStatus.worldBookCount} ${tr("世界书")}）",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = buildString {
                                        append("${tr("历史消息")}：${formatTokenCount(histTotal)}（${contextStatus.includedMessageCount}/${contextStatus.totalMessageCount} ${tr("条")}")
                                        if (contextStatus.hasSummary) append(" · ${tr("含摘要")}")
                                        append("）")
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (sessionBudgetLimit != null && sessionBudgetLimit > 0) {
                    surfaceItem(key = "panel-session-budget") {
                        WearBudgetProgressCard(
                            title = "会话预算",
                            used = sessionTokensUsed,
                            limit = sessionBudgetLimit
                        )
                    }
                }

                if (dailyBudgetLimit != null && dailyBudgetLimit > 0) {
                    surfaceItem(key = "panel-daily-budget") {
                        WearBudgetProgressCard(
                            title = "今日预算",
                            used = dailyBudgetUsed,
                            limit = dailyBudgetLimit
                        )
                    }
                }

                surfaceItem(key = "panel-manage-header") {
                    WearSectionHeader("会话管理")
                }

                if (conversation.summary.isNotBlank() && onOpenSummary != null) {
                    surfaceItem(key = "panel-summary") {
                        WearActionButton(
                            label = "查看会话摘要",
                            secondary = conversation.summary.take(36),
                            icon = Icons.Default.Description,
                            onClick = { onOpenSummary(conversation.summary) }
                        )
                    }
                }

                if (onCompactContext != null) {
                    surfaceItem(key = "panel-compact") {
                        WearActionButton(
                            label = if (busyCompacting) "正在压缩上下文…" else "压缩上下文",
                            secondary = "总结较早消息以释放窗口",
                            icon = Icons.Default.Compress,
                            enabled = !busyCompacting && !generating,
                            onClick = runCompact
                        )
                    }
                }

                if (onConversationActions != null && !conversation.temporary) {
                    surfaceItem(key = "panel-conversation-actions") {
                        WearActionButton(
                            label = "管理会话",
                            secondary = "标题、置顶、归档与导出",
                            icon = Icons.Default.Tune,
                            onClick = onConversationActions
                        )
                    }
                }

                if (onOpenAssistants != null) {
                    surfaceItem(key = "panel-assistants") {
                        WearActionButton(
                            label = "助手设置",
                            secondary = assistantName.ifBlank { "切换模型与生成参数" },
                            icon = Icons.Default.AutoAwesome,
                            onClick = onOpenAssistants
                        )
                    }
                }
            }
        }
    }

    compactionFeedback?.let { (title, body) ->
        AlertDialog(
            visible = true,
            onDismissRequest = { compactionFeedback = null },
            title = { Text(tr(title)) },
            text = { Text(tr(body), color = MaterialTheme.colorScheme.onSurfaceVariant) },
            edgeButton = {
                AlertDialogDefaults.EdgeButton(onClick = { compactionFeedback = null }) {
                    Text(tr("知道了"))
                }
            }
        )
    }
}
