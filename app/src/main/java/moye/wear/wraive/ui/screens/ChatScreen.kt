package moye.wear.wraive.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.foundation.hierarchicalFocusGroup
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerDefaults
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.Dialog
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonDefaults
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.LinearProgressIndicator
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.PagerScaffoldDefaults
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import moye.wear.wraive.R
import moye.wear.wraive.model.Attachment
import moye.wear.wraive.model.ChatMessage
import moye.wear.wraive.model.ChatTurnStage
import moye.wear.wraive.model.ChatTurnStatus
import moye.wear.wraive.model.CompactionResult
import moye.wear.wraive.model.ContextStatusSnapshot
import moye.wear.wraive.model.Conversation
import moye.wear.wraive.model.LiveToolCallLog
import moye.wear.wraive.model.MessageCitation
import moye.wear.wraive.model.QuickPhrase
import moye.wear.wraive.model.TranscriptionConfig
import moye.wear.wraive.model.TranscriptionEngine
import moye.wear.wraive.ui.components.CapabilityToggleButtonGroup
import moye.wear.wraive.ui.components.ChatControlPanelPage
import moye.wear.wraive.ui.components.ConversationStatusCard
import moye.wear.wraive.ui.components.LocalButtonPaddingModifier
import moye.wear.wraive.ui.components.LocalItemTransformModifier
import moye.wear.wraive.ui.components.LocalSurfaceTransformation
import moye.wear.wraive.ui.components.MessageBubble
import moye.wear.wraive.ui.components.MessagePart
import moye.wear.wraive.ui.components.SearchSourcesDialog
import moye.wear.wraive.ui.components.StageActivityCard
import moye.wear.wraive.ui.components.ToolCallDetailDialog
import moye.wear.wraive.ui.components.ToolCallTimelineCard
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearBackButton
import moye.wear.wraive.ui.components.WearFisheyeScope
import moye.wear.wraive.ui.components.WearInfoCard
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearSectionHeader
import moye.wear.wraive.ui.components.chatMessageItems
import moye.wear.wraive.ui.components.formatCompactTokens
import moye.wear.wraive.ui.components.rememberChatRotaryScrollableBehavior
import moye.wear.wraive.ui.components.rememberWearMultiFilePicker
import moye.wear.wraive.ui.navigation.watchPagerSwipe
import moye.wear.wraive.ui.tr

@Composable
fun ChatScreen(
    conversation: Conversation,
    messages: List<ChatMessage>,
    quickPhrases: List<QuickPhrase>,
    generating: Boolean,
    showReasoning: Boolean,
    markdownEnabled: Boolean,
    readAttachment: suspend (Uri) -> List<Attachment>,
    transcriptionConfig: TranscriptionConfig,
    startRecording: () -> Unit,
    stopAndTranscribe: suspend (TranscriptionConfig) -> String,
    cancelRecording: () -> Unit,
    onSend: (String, List<Attachment>) -> Unit,
    onStop: () -> Unit,
    onMessageActions: (ChatMessage) -> Unit,
    assistantName: String = "",
    modelLabel: String = "",
    routeId: String? = null,
    turnStatus: ChatTurnStatus? = null,
    contextStatus: ContextStatusSnapshot? = null,
    messageContextMeta: Map<String, String> = emptyMap(),
    messageThinkingSeconds: Map<String, Double> = emptyMap(),
    reasoningEnabled: Boolean = false,
    webSearchEnabled: Boolean = false,
    memoryEnabled: Boolean = true,
    worldBookActive: Boolean = false,
    onToggleReasoning: (() -> Unit)? = null,
    onToggleWebSearch: (() -> Unit)? = null,
    onToggleMemory: (() -> Unit)? = null,
    onCompactContext: (suspend () -> CompactionResult)? = null,
    onOpenAssistants: (() -> Unit)? = null,
    onRetry: ((ChatMessage) -> Unit)? = null,
    onConversationActions: (() -> Unit)? = null,
    dailyBudgetUsed: Long = 0L,
    dailyBudgetLimit: Int? = null,
    sessionBudgetLimit: Int? = null
) {
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val rotaryBehavior = rememberChatRotaryScrollableBehavior(state)
    val configuration = LocalConfiguration.current
    val floatingButtonBottom = (configuration.screenHeightDp.dp * 0.25f).coerceIn(36.dp, 52.dp)
    val hasControlPanel = contextStatus != null || onToggleReasoning != null || onCompactContext != null
    val pagerState = rememberPagerState(pageCount = { if (hasControlPanel) 2 else 1 })
    var followLatest by remember(conversation.id) { mutableStateOf(true) }
    var lastMessageLayoutRevision by remember(conversation.id) { mutableIntStateOf(0) }
    var expandedReasoningIds by rememberSaveable(conversation.id) { mutableStateOf(emptyList<String>()) }
    val expandedReasoningSet = remember(expandedReasoningIds) { expandedReasoningIds.toSet() }
    val chatItems = remember(messages, expandedReasoningIds, showReasoning) {
        chatMessageItems(messages, expandedReasoningIds, showReasoning)
    }
    val filteredQuickPhrases = remember(quickPhrases, conversation.assistantId) {
        quickPhrases.filter { it.assistantId == null || it.assistantId == conversation.assistantId }
    }
    val sessionTokensUsed = remember(messages) {
        messages.sumOf { it.usage.totalTokens.toLong() }
    }
    val showLiveStage = generating && turnStatus != null && (
        turnStatus.stage == ChatTurnStage.COMPACTING ||
            turnStatus.stage == ChatTurnStage.SEARCHING ||
            turnStatus.stage == ChatTurnStage.TOOL_RUNNING ||
            turnStatus.stage == ChatTurnStage.EXTRACTING_MEMORY ||
            turnStatus.awaitingPostToolText
        )
    val liveRunningTools = remember(generating, turnStatus) {
        if (generating) turnStatus?.toolLogs?.filter { it.status == "running" }.orEmpty() else emptyList()
    }
    val extraLiveItems = (if (showLiveStage) 1 else 0) + liveRunningTools.size
    val bottomIndex = (if (messages.isEmpty()) 2 else chatItems.size + 1) + extraLiveItems
    var showInput by remember { mutableStateOf(false) }
    var draftText by rememberSaveable(conversation.id) { mutableStateOf("") }
    var draftAttachments by remember(conversation.id) { mutableStateOf<List<Attachment>>(emptyList()) }
    var viewingCitations by remember(conversation.id) { mutableStateOf<List<MessageCitation>?>(null) }
    var inspectingTool by remember(conversation.id) { mutableStateOf<LiveToolCallLog?>(null) }
    var viewingSummary by remember(conversation.id) { mutableStateOf<String?>(null) }
    val scrollConnection = remember(state) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0) followLatest = false
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(state) {
        var wasScrolling = false
        snapshotFlow { state.isScrollInProgress to state.canScrollForward }
            .collect { (scrolling, canScrollForward) ->
                if (scrolling) {
                    wasScrolling = true
                    if (canScrollForward) followLatest = false
                } else if (wasScrolling) {
                    wasScrolling = false
                    followLatest = !canScrollForward
                }
            }
    }
    // Follow measured growth instead of restarting an animation for every token.
    LaunchedEffect(bottomIndex, lastMessageLayoutRevision, followLatest, state.isScrollInProgress) {
        if (followLatest && (messages.isNotEmpty() || extraLiveItems > 0) && !state.isScrollInProgress) {
            state.requestScrollToItem(bottomIndex)
        }
    }

    val feedContent: @Composable () -> Unit = {
        Box(
            Modifier
                .fillMaxSize()
                .hierarchicalFocusGroup(
                    active = !showInput &&
                        viewingCitations == null &&
                        inspectingTool == null &&
                        viewingSummary == null &&
                        pagerState.currentPage == 0
                )
        ) {
            ScreenScaffold(
                modifier = Modifier.fillMaxSize(),
                scrollState = state,
                edgeButton = {
                    val size = EdgeButtonSize.ExtraSmall
                    EdgeButton(
                        onClick = if (generating) onStop else ({ showInput = true }),
                        modifier = Modifier.fillMaxWidth(),
                        buttonSize = size,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (generating) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = if (generating) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        )
                    ) {
                        Icon(
                            imageVector = if (generating) Icons.Default.Stop else Icons.Default.Edit,
                            contentDescription = tr(if (generating) "停止" else "输入"),
                            modifier = Modifier.size(EdgeButtonDefaults.iconSizeFor(size))
                        )
                    }
                }
            ) { contentPadding ->
                // Chat feed intentionally stays on LazyColumn (no fisheye distortion on reading bubbles).
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .testTag("chat-list")
                        .nestedScroll(scrollConnection)
                        .onPreRotaryScrollEvent {
                            if (it.verticalScrollPixels < 0) followLatest = false
                            false
                        }
                        .requestFocusOnHierarchyActive()
                        .rotaryScrollable(rotaryBehavior, focusRequester),
                    state = state,
                    contentPadding = contentPadding
                ) {
                    item(key = "chat-title") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (onConversationActions != null && !conversation.temporary) {
                                            Modifier.clickable(onClick = onConversationActions)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ListHeader(Modifier.fillMaxWidth()) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            conversation.title,
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (modelLabel.isNotBlank()) {
                                            Text(
                                                modelLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (hasControlPanel) {
                                ConversationStatusCard(
                                    reasoningEnabled = reasoningEnabled,
                                    webSearchEnabled = webSearchEnabled,
                                    memoryEnabled = memoryEnabled,
                                    worldBookActive = worldBookActive,
                                    contextStatus = contextStatus,
                                    isCompacting = generating && turnStatus?.stage == ChatTurnStage.COMPACTING,
                                    onOpenPanel = { scope.launch { pagerState.animateScrollToPage(1) } },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            ChatBudgetBanner(
                                sessionUsed = sessionTokensUsed,
                                sessionLimit = sessionBudgetLimit,
                                dailyUsed = dailyBudgetUsed,
                                dailyLimit = dailyBudgetLimit
                            )
                        }
                    }
                    if (messages.isEmpty()) {
                        item(key = "chat-empty") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.wraive_mark),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    tr("想聊点什么？"),
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (hasControlPanel) {
                                    Text(
                                        tr("左滑查看上下文与开关"),
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                filteredQuickPhrases.take(3).forEach { phrase ->
                                    FilledTonalButton(
                                        onClick = {
                                            draftText = phrase.content
                                            showInput = true
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        icon = {
                                            Icon(
                                                Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                phrase.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                    items(chatItems, key = { it.key }, contentType = {
                        if (it.part == MessagePart.FULL) it.message.role else it.part
                    }) { item ->
                        val message = item.message
                        val isLastMessage = message.id == messages.lastOrNull()?.id
                        MessageBubble(
                            message = message,
                            part = item.part,
                            reasoningText = item.reasoningText,
                            reasoningExpanded = message.id in expandedReasoningSet,
                            assistantName = assistantName,
                            contextMeta = messageContextMeta[message.id]
                                ?: if (isLastMessage && generating) turnStatus?.contextMetaLabel().orEmpty() else "",
                            thinkingSeconds = messageThinkingSeconds[message.id]
                                ?: if (isLastMessage && generating) turnStatus?.thinkingSeconds() else null,
                            showReasoning = showReasoning,
                            markdownEnabled = markdownEnabled,
                            onLongClick = { onMessageActions(message) },
                            onOpenSources = { viewingCitations = it },
                            onInspectTool = { inspectingTool = it },
                            onRetry = if (onRetry != null && !generating && isLastMessage) {
                                { onRetry(message) }
                            } else null,
                            onReasoningToggle = {
                                val expanding = message.id !in expandedReasoningSet
                                if (expanding) followLatest = false
                                expandedReasoningIds = if (expanding) expandedReasoningIds + message.id
                                else expandedReasoningIds - message.id
                            },
                            modifier = Modifier.testTag("message-${item.key}")
                                .onSizeChanged {
                                    if (isLastMessage) lastMessageLayoutRevision++
                                }
                                .padding(
                                    bottom = if (item.part == MessagePart.FULL || item.part == MessagePart.FOOTER) 8.dp else 0.dp
                                )
                        )
                    }
                    turnStatus?.takeIf { showLiveStage }?.let { status ->
                        item(key = "live-stage") {
                            StageActivityCard(
                                stage = status.stage,
                                detail = status.detail.ifBlank { "处理中…" },
                                contextMeta = status.contextMetaLabel(),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 3.dp)
                                    .onSizeChanged { lastMessageLayoutRevision++ }
                            )
                        }
                    }
                    if (liveRunningTools.isNotEmpty()) {
                        items(liveRunningTools, key = { "live-tool-${it.id}" }) { toolLog ->
                            ToolCallTimelineCard(
                                log = toolLog,
                                onClick = { inspectingTool = toolLog },
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .onSizeChanged { lastMessageLayoutRevision++ }
                            )
                        }
                    }
                    item(key = "chat-bottom") {
                        Spacer(Modifier.fillMaxWidth().height(8.dp).testTag("chat-bottom"))
                    }
                }
            }
            if (!followLatest && !state.isScrollInProgress && state.canScrollForward) {
                FilledTonalIconButton(
                    onClick = {
                        scope.launch {
                            state.scrollToItem(bottomIndex)
                            followLatest = true
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(
                            end = if (configuration.isScreenRound) 16.dp else 4.dp,
                            bottom = floatingButtonBottom
                        )
                        .size(40.dp)
                        .testTag("chat-jump-to-bottom"),
                    shapes = IconButtonDefaults.animatedShapes()
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = tr("回到最新消息"))
                }
            }
        }
    }

    if (hasControlPanel) {
        HorizontalPagerScaffold(
            pagerState = pagerState,
            pageIndicatorAnimationSpec = PagerScaffoldDefaults.FadeOutAnimationSpec
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.watchPagerSwipe(pagerState, routeId),
                flingBehavior = PagerDefaults.snapFlingBehavior(
                    state = pagerState,
                    maxFlingPages = 1,
                    snapPositionalThreshold = PagerScaffoldDefaults.HighSnapPositionalThreshold,
                    snapAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                ),
                rotaryScrollableBehavior = null
            ) { pageIndex ->
                if (pageIndex == 0) {
                    feedContent()
                } else {
                    ChatControlPanelPage(
                        conversation = conversation,
                        assistantName = assistantName,
                        modelLabel = modelLabel,
                        contextStatus = contextStatus,
                        reasoningEnabled = reasoningEnabled,
                        webSearchEnabled = webSearchEnabled,
                        memoryEnabled = memoryEnabled,
                        generating = generating,
                        isCompacting = generating && turnStatus?.stage == ChatTurnStage.COMPACTING,
                        sessionTokensUsed = sessionTokensUsed,
                        sessionBudgetLimit = sessionBudgetLimit,
                        dailyBudgetUsed = dailyBudgetUsed,
                        dailyBudgetLimit = dailyBudgetLimit,
                        onToggleReasoning = onToggleReasoning,
                        onToggleWebSearch = onToggleWebSearch,
                        onToggleMemory = onToggleMemory,
                        onCompactContext = onCompactContext,
                        onOpenSummary = { viewingSummary = it },
                        onConversationActions = onConversationActions,
                        onOpenAssistants = onOpenAssistants
                    )
                }
            }
        }
    } else {
        feedContent()
    }

    ChatInputDialog(
        visible = showInput,
        text = draftText,
        onTextChange = { draftText = it },
        attachments = draftAttachments,
        onAttachmentsChange = { draftAttachments = it },
        quickPhrases = filteredQuickPhrases,
        readAttachment = readAttachment,
        transcriptionConfig = transcriptionConfig,
        startRecording = startRecording,
        stopAndTranscribe = stopAndTranscribe,
        cancelRecording = cancelRecording,
        reasoningEnabled = reasoningEnabled,
        webSearchEnabled = webSearchEnabled,
        memoryEnabled = memoryEnabled,
        onToggleReasoning = onToggleReasoning,
        onToggleWebSearch = onToggleWebSearch,
        onToggleMemory = onToggleMemory,
        onDismiss = {
            cancelRecording()
            showInput = false
        },
        onSend = { text, attachments ->
            cancelRecording()
            draftText = ""
            draftAttachments = emptyList()
            followLatest = true
            showInput = false
            scope.launch { pagerState.scrollToPage(0) }
            onSend(text, attachments)
        }
    )
    SearchSourcesDialog(
        visible = viewingCitations != null,
        citations = viewingCitations.orEmpty(),
        onDismiss = { viewingCitations = null }
    )
    ToolCallDetailDialog(
        log = inspectingTool,
        onDismiss = { inspectingTool = null }
    )
    viewingSummary?.let { summaryText ->
        Dialog(visible = true, onDismissRequest = { viewingSummary = null }) {
            WearListScreen(
                title = "会话摘要",
                edgeButton = { WearBackButton { viewingSummary = null } }
            ) {
                surfaceItem(key = "summary-card") {
                    WearInfoCard("已压缩的早期对话", summaryText)
                }
            }
        }
    }
}

@Composable
private fun ChatBudgetBanner(
    sessionUsed: Long,
    sessionLimit: Int?,
    dailyUsed: Long,
    dailyLimit: Int?
) {
    val activeBudget = when {
        sessionLimit != null && sessionLimit > 0 -> Triple("会话预算", sessionUsed, sessionLimit)
        dailyLimit != null && dailyLimit > 0 -> Triple("今日预算", dailyUsed, dailyLimit)
        else -> null
    } ?: return
    val (label, used, limit) = activeBudget
    val ratio = (used.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
    val tint = when {
        used >= limit -> MaterialTheme.colorScheme.error
        ratio >= 0.8f -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "${tr(label)} ${formatCompactTokens(used)} / ${formatCompactTokens(limit.toLong())}",
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        LinearProgressIndicator(
            progress = { ratio },
            colors = ProgressIndicatorDefaults.colors(
                indicatorColor = tint,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ChatInputDialog(
    visible: Boolean,
    text: String,
    onTextChange: (String) -> Unit,
    attachments: List<Attachment>,
    onAttachmentsChange: (List<Attachment>) -> Unit,
    quickPhrases: List<QuickPhrase>,
    readAttachment: suspend (Uri) -> List<Attachment>,
    transcriptionConfig: TranscriptionConfig,
    startRecording: () -> Unit,
    stopAndTranscribe: suspend (TranscriptionConfig) -> String,
    cancelRecording: () -> Unit,
    reasoningEnabled: Boolean,
    webSearchEnabled: Boolean,
    memoryEnabled: Boolean,
    onToggleReasoning: (() -> Unit)?,
    onToggleWebSearch: (() -> Unit)?,
    onToggleMemory: (() -> Unit)?,
    onDismiss: () -> Unit,
    onSend: (String, List<Attachment>) -> Unit
) {
    if (!visible) return
    var attachmentError by remember(visible) { mutableStateOf<String?>(null) }
    var recording by remember(visible) { mutableStateOf(false) }
    var transcribing by remember(visible) { mutableStateOf(false) }
    var readingAttachments by remember(visible) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val isRound = LocalConfiguration.current.isScreenRound
    val microphonePermissionError = tr("需要麦克风权限才能录音")
    val voicePrompt = tr("说点什么")
    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val recognized = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!recognized.isNullOrBlank()) {
                onTextChange(
                    listOf(text, recognized).filter(String::isNotBlank).joinToString(" ")
                )
            }
        }
    }
    val recordPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { startRecording() }
                .onSuccess { recording = true }
                .onFailure { attachmentError = it.message }
        } else {
            attachmentError = microphonePermissionError
        }
    }
    val attachmentLauncher = rememberWearMultiFilePicker { uris ->
        scope.launch {
            attachmentError = null
            readingAttachments = true
            runCatching { uris.flatMap { readAttachment(it) } }
                .onSuccess { onAttachmentsChange(attachments + it) }
                .onFailure { attachmentError = it.message }
            readingAttachments = false
        }
    }
    val inputBusy = recording || transcribing || readingAttachments
    val canSend = !inputBusy && (text.isNotBlank() || attachments.isNotEmpty())
    val submit = {
        if (canSend) {
            onSend(text.trim(), attachments)
        }
    }
    val triggerVoice: () -> Unit = {
        if (transcriptionConfig.engine == TranscriptionEngine.SYSTEM) {
            voiceLauncher.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        transcriptionConfig.languageCode
                    )
                    putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
                }
            )
        } else if (recording) {
            recording = false
            transcribing = true
            scope.launch {
                runCatching { stopAndTranscribe(transcriptionConfig) }
                    .onSuccess { recognized ->
                        onTextChange(
                            listOf(text, recognized)
                                .filter(String::isNotBlank)
                                .joinToString(" ")
                        )
                    }
                    .onFailure { attachmentError = it.message }
                transcribing = false
            }
        } else {
            recordPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    Dialog(
        visible = visible,
        onDismissRequest = {
            if (recording) cancelRecording()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LaunchedEffect(Unit) {
            delay(200)
            focusRequester.requestFocus()
        }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ScreenScaffold(
                scrollState = listState,
                edgeButton = {
                    val size = EdgeButtonSize.ExtraSmall
                    EdgeButton(
                        onClick = submit,
                        enabled = canSend,
                        modifier = Modifier.fillMaxWidth(),
                        buttonSize = size
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = tr("发送"),
                            modifier = Modifier.size(EdgeButtonDefaults.iconSizeFor(size))
                        )
                    }
                }
            ) { contentPadding ->
                TransformingLazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = contentPadding,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    rotaryScrollableBehavior = rememberChatRotaryScrollableBehavior(listState)
                ) {
                    with(WearFisheyeScope(this, transformationSpec, isRound)) {
                        surfaceItem(key = "input-header") {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(LocalItemTransformModifier.current),
                                transformation = LocalSurfaceTransformation.current
                            ) {
                                Text(tr("输入消息"))
                            }
                        }
                        item(key = "input-field") {
                            OutlinedTextField(
                                value = text,
                                onValueChange = onTextChange,
                                placeholder = { Text(tr("输入内容")) },
                                minLines = 3,
                                maxLines = 8,
                                shape = RoundedCornerShape(24.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { submit() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                            )
                        }
                        surfaceItem(key = "input-quick-actions") {
                            val voiceInteraction = remember { MutableInteractionSource() }
                            val attachInteraction = remember { MutableInteractionSource() }
                            ButtonGroup(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(LocalItemTransformModifier.current),
                                contentPadding = PaddingValues(0.dp),
                                spacing = 6.dp,
                                transformation = LocalSurfaceTransformation.current
                            ) {
                                FilledTonalIconButton(
                                    onClick = triggerVoice,
                                    enabled = !transcribing && !readingAttachments,
                                    interactionSource = voiceInteraction,
                                    shapes = IconButtonDefaults.animatedShapes(),
                                    colors = if (recording) {
                                        IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    } else {
                                        IconButtonDefaults.filledTonalIconButtonColors()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .animateWidth(voiceInteraction)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        if (recording) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = tr(
                                            when {
                                                transcribing -> "正在转写…"
                                                recording -> "停止并转写"
                                                else -> "语音输入"
                                            }
                                        )
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { attachmentLauncher.launch(arrayOf("*/*")) },
                                    enabled = !inputBusy,
                                    interactionSource = attachInteraction,
                                    shapes = IconButtonDefaults.animatedShapes(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .animateWidth(attachInteraction)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AttachFile,
                                        contentDescription = tr(
                                            if (readingAttachments) "正在读取附件…" else "添加附件"
                                        )
                                    )
                                }
                            }
                        }
                        if (recording || transcribing || readingAttachments) {
                            item(key = "input-busy-status") {
                                Text(
                                    text = tr(
                                        when {
                                            transcribing -> "正在转写…"
                                            recording -> "正在录音，再次点击停止并转写"
                                            else -> "正在读取附件…"
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (recording) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        attachments.forEach { attachment ->
                            surfaceItem(key = "attachment-${attachment.id}") {
                                WearActionButton(
                                    label = attachment.name,
                                    secondary = "点击移除附件",
                                    icon = Icons.Default.Close,
                                    onClick = {
                                        onAttachmentsChange(
                                            attachments.filterNot { it.id == attachment.id }
                                        )
                                    },
                                    enabled = !inputBusy
                                )
                            }
                        }
                        attachmentError?.let { error ->
                            item(key = "attachment-error") {
                                Text(error, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        if (onToggleReasoning != null && onToggleWebSearch != null && onToggleMemory != null) {
                            surfaceItem(key = "input-capabilities") {
                                CapabilityToggleButtonGroup(
                                    reasoningEnabled = reasoningEnabled,
                                    webSearchEnabled = webSearchEnabled,
                                    memoryEnabled = memoryEnabled,
                                    enabled = !inputBusy,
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
                        if (quickPhrases.isNotEmpty()) {
                            surfaceItem(key = "quick-phrases-header") {
                                WearSectionHeader("快捷短语")
                            }
                            quickPhrases.forEach { phrase ->
                                surfaceItem(key = phrase.id) {
                                    WearActionButton(
                                        label = phrase.title,
                                        secondary = phrase.content,
                                        onClick = { onTextChange(phrase.content) }
                                    )
                                }
                            }
                        }
                        item(key = "input-bottom-spacer") { Spacer(Modifier.height(36.dp)) }
                    }
                }
            }
        }
    }
}
