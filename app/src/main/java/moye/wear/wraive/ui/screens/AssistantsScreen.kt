package moye.wear.wraive.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import moye.wear.wraive.model.AssistantProfile
import moye.wear.wraive.model.BudgetLimitAction
import moye.wear.wraive.model.McpServerConfig
import moye.wear.wraive.model.ModelCapability
import moye.wear.wraive.model.ModelConfig
import moye.wear.wraive.model.ModelRef
import moye.wear.wraive.model.ProviderConfig
import moye.wear.wraive.model.ReasoningEffort
import moye.wear.wraive.model.SearchProviderConfig
import moye.wear.wraive.model.WorldBookEntry
import moye.wear.wraive.ui.components.ConfirmActionDialog
import moye.wear.wraive.ui.components.FullScreenEditor
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearBudgetProgressCard
import moye.wear.wraive.ui.components.WearCheckboxButton
import moye.wear.wraive.ui.components.WearInfoCard
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearSectionHeader
import moye.wear.wraive.ui.components.WearSelectionButton
import moye.wear.wraive.ui.components.WearSelectionField
import moye.wear.wraive.ui.components.WearSliderCard
import moye.wear.wraive.ui.components.WearSwitchButton
import moye.wear.wraive.ui.components.WearTextField
import moye.wear.wraive.ui.components.formatCompactTokens
import moye.wear.wraive.ui.tr
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt

private val REASONING_BUDGET_OPTIONS = listOf(null, 1_024, 2_048, 4_096, 8_192, 16_384, 32_768)
private val MAX_OUTPUT_TOKEN_OPTIONS = listOf(null, 512, 1_024, 2_048, 4_096, 8_192, 16_384, 32_768)
private val DAILY_BUDGET_OPTIONS = listOf(
    null, 10_000, 25_000, 50_000, 100_000, 250_000, 500_000, 1_000_000
)
private val SESSION_BUDGET_OPTIONS = listOf(
    null, 4_000, 8_000, 16_000, 32_000, 64_000, 128_000
)
private val CONTEXT_MESSAGE_OPTIONS = listOf(null, 4, 8, 12, 20, 30, 50)

@Composable
fun AssistantsScreen(
    assistants: List<AssistantProfile>,
    providers: List<ProviderConfig>,
    models: List<ModelConfig>,
    searchProviders: List<SearchProviderConfig>,
    mcpServers: List<McpServerConfig>,
    worldBookEntries: List<WorldBookEntry>,
    gson: Gson,
    onSave: (AssistantProfile) -> Unit,
    onDelete: (AssistantProfile) -> Unit,
    onOpenProviders: () -> Unit,
    autoOpenSetup: Boolean,
    onAutoOpenSetupHandled: () -> Unit,
    dailyTokensForAssistant: (String) -> Long = { 0L }
) {
    var editing by remember { mutableStateOf<AssistantProfile?>(null) }
    var showNew by remember { mutableStateOf(false) }
    val modelsByRef = remember(models) {
        models.associateBy { ModelRef(it.providerId, it.id) }
    }
    LaunchedEffect(autoOpenSetup, assistants, providers, models) {
        if (!autoOpenSetup) return@LaunchedEffect
        val enabledProviderIds = providers
            .filter(ProviderConfig::enabled)
            .mapTo(mutableSetOf(), ProviderConfig::id)
        if (models.none { it.enabled && it.providerId in enabledProviderIds }) {
            return@LaunchedEffect
        }
        editing = assistants.firstOrNull { it.model == null }
        showNew = editing == null
        onAutoOpenSetupHandled()
    }
    WearListScreen("助手") {
        surfaceItem(key = "create-assistant") {
            WearActionButton(
                "创建助手",
                { showNew = true },
                icon = Icons.Default.Add,
                primary = true
            )
        }
        assistants.forEach { assistant ->
            surfaceItem(key = assistant.id) {
                val model = assistant.model?.let(modelsByRef::get)
                val summary = buildList {
                    add(model?.displayName ?: tr("尚未选择模型"))
                    if (assistant.reasoningEnabled) {
                        val budgetTag = assistant.reasoningBudget?.let { formatCompactTokens(it.toLong()) }
                            ?: assistant.reasoningEffort.shortLabel()
                        add("${tr("思考")} $budgetTag")
                    }
                    assistant.dailyTokenBudget?.let {
                        add("${tr("日预算")} ${formatCompactTokens(it.toLong())}")
                    }
                    if (assistant.webSearchEnabled) add(tr("联网"))
                }.joinToString(" · ")
                WearActionButton(
                    label = assistant.name,
                    secondary = summary,
                    icon = Icons.Default.AutoAwesome,
                    onClick = { editing = assistant }
                )
            }
        }
    }
    AssistantEditorDialog(
        visible = showNew || editing != null,
        original = editing,
        providers = providers,
        models = models,
        searchProviders = searchProviders,
        mcpServers = mcpServers,
        worldBookEntries = worldBookEntries,
        gson = gson,
        dailyTokensUsed = editing?.let { dailyTokensForAssistant(it.id) } ?: 0L,
        onDismiss = {
            showNew = false
            editing = null
        },
        onSave = {
            onSave(it)
            showNew = false
            editing = null
        },
        onDuplicate = editing?.let { source ->
            {
                onSave(
                    source.copy(
                        id = UUID.randomUUID().toString(),
                        name = "${source.name} 副本"
                    )
                )
                editing = null
            }
        },
        onDelete = editing?.let { assistant ->
            {
                onDelete(assistant)
                editing = null
            }
        },
        onOpenProviders = {
            showNew = false
            editing = null
            onOpenProviders()
        }
    )
}

@Stable
private class AssistantEditorState(
    original: AssistantProfile?,
    suggestedModel: ModelRef?,
    gson: Gson
) {
    var name by mutableStateOf(original?.name.orEmpty())
    var description by mutableStateOf(original?.description.orEmpty())
    var systemPrompt by mutableStateOf(original?.systemPrompt.orEmpty())
    var model by mutableStateOf(original?.model ?: suggestedModel)

    var reasoning by mutableStateOf(original?.reasoningEnabled ?: false)
    var reasoningEffort by mutableStateOf(original?.reasoningEffort ?: ReasoningEffort.AUTO)
    var reasoningBudget by mutableStateOf(original?.reasoningBudget)
    var dailyTokenBudget by mutableStateOf(original?.dailyTokenBudget)
    var sessionTokenBudget by mutableStateOf(original?.sessionTokenBudget)
    var budgetLimitAction by mutableStateOf(original?.budgetLimitAction ?: BudgetLimitAction.WARN)

    var temperature by mutableDoubleStateOf((original?.temperature ?: 0.7).coerceIn(0.0, 2.0))
    var topP by mutableDoubleStateOf((original?.topP ?: 1.0).coerceIn(0.1, 1.0))
    var maxOutputTokens by mutableStateOf(original?.maxOutputTokens)
    var frequencyPenalty by mutableDoubleStateOf((original?.frequencyPenalty ?: 0.0).coerceIn(-2.0, 2.0))
    var presencePenalty by mutableDoubleStateOf((original?.presencePenalty ?: 0.0).coerceIn(-2.0, 2.0))
    var stopSequencesText by mutableStateOf(original?.stopSequences.orEmpty().joinToString("\n"))

    var maxContextMessages by mutableStateOf(original?.maxContextMessages)
    var maxToolRounds by mutableIntStateOf((original?.maxToolRounds ?: 8).coerceIn(1, 15))
    var builtInTools by mutableStateOf(original?.isBuiltInToolsEnabled ?: true)
    var webSearch by mutableStateOf(original?.webSearchEnabled ?: false)
    var searchProviderId by mutableStateOf(original?.searchProviderId)
    var memory by mutableStateOf(original?.memoryEnabled ?: true)
    var autoMemory by mutableStateOf(original?.autoMemoryExtraction ?: false)
    var mcpIds by mutableStateOf(original?.mcpServerIds ?: emptySet())
    var bookIds by mutableStateOf(original?.worldBookIds ?: emptySet())

    var imageSize by mutableStateOf(original?.imageSize ?: "1024x1024")
    var imageQuality by mutableStateOf(original?.imageQuality ?: "auto")
    var imageCount by mutableIntStateOf((original?.imageCount ?: 1).coerceIn(1, 4))

    var headers by mutableStateOf(gson.toJson(original?.customHeaders ?: emptyMap<String, String>()))
    var customBody by mutableStateOf(gson.toJson(original?.customBody ?: emptyMap<String, Any?>()))

    var showBudgetSection by mutableStateOf(false)
    var showGenerationSection by mutableStateOf(false)
    var showToolsSection by mutableStateOf(false)
    var showCustomJsonSection by mutableStateOf(false)

    var error by mutableStateOf<String?>(null)
    var confirmingDelete by mutableStateOf(false)

    fun toProfile(original: AssistantProfile?, gson: Gson): AssistantProfile {
        val headerType = object : TypeToken<Map<String, String>>() {}.type
        val bodyType = object : TypeToken<Map<String, Any?>>() {}.type
        val parsedStops = stopSequencesText
            .split('\n', ',', '，')
            .map(String::trim)
            .filter(String::isNotBlank)
            .distinct()
        return AssistantProfile(
            id = original?.id ?: UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "新助手" },
            description = description.trim(),
            avatarUri = original?.avatarUri,
            systemPrompt = systemPrompt.trim(),
            model = model,
            temperature = ((temperature * 10.0).roundToInt() / 10.0).coerceIn(0.0, 2.0),
            topP = ((topP * 20.0).roundToInt() / 20.0).coerceIn(0.1, 1.0),
            maxOutputTokens = maxOutputTokens,
            frequencyPenalty = frequencyPenalty.takeIf { abs(it) >= 0.05 }
                ?.let { ((it * 10.0).roundToInt() / 10.0).coerceIn(-2.0, 2.0) },
            presencePenalty = presencePenalty.takeIf { abs(it) >= 0.05 }
                ?.let { ((it * 10.0).roundToInt() / 10.0).coerceIn(-2.0, 2.0) },
            stopSequences = parsedStops,
            reasoningEnabled = reasoning,
            reasoningEffort = reasoningEffort,
            reasoningBudget = reasoningBudget,
            dailyTokenBudget = dailyTokenBudget,
            sessionTokenBudget = sessionTokenBudget,
            budgetLimitAction = budgetLimitAction,
            maxContextMessages = maxContextMessages,
            maxToolRounds = maxToolRounds.coerceIn(1, 15),
            builtInToolsEnabled = builtInTools,
            webSearchEnabled = webSearch,
            searchProviderId = searchProviderId,
            memoryEnabled = memory,
            autoMemoryExtraction = autoMemory,
            worldBookIds = bookIds,
            mcpServerIds = mcpIds,
            customHeaders = gson.fromJson(headers, headerType),
            customBody = gson.fromJson(customBody, bodyType),
            imageSize = imageSize,
            imageQuality = imageQuality,
            imageCount = imageCount.coerceIn(1, 4),
            sortOrder = original?.sortOrder ?: 0
        )
    }
}

@Composable
private fun AssistantEditorDialog(
    visible: Boolean,
    original: AssistantProfile?,
    providers: List<ProviderConfig>,
    models: List<ModelConfig>,
    searchProviders: List<SearchProviderConfig>,
    mcpServers: List<McpServerConfig>,
    worldBookEntries: List<WorldBookEntry>,
    gson: Gson,
    dailyTokensUsed: Long,
    onDismiss: () -> Unit,
    onSave: (AssistantProfile) -> Unit,
    onDuplicate: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onOpenProviders: () -> Unit
) {
    if (!visible) return
    val readyProviders = remember(providers) { providers.filter(ProviderConfig::enabled) }
    val readyProvidersById = remember(readyProviders) { readyProviders.associateBy(ProviderConfig::id) }
    val readyModels = remember(models, readyProvidersById) {
        models.filter { it.enabled && it.providerId in readyProvidersById }
    }
    val readyModelsByRef = remember(readyModels) {
        readyModels.associateBy { ModelRef(it.providerId, it.id) }
    }
    val suggestedModel = remember(readyModels) {
        readyModels.singleOrNull()?.let { ModelRef(providerId = it.providerId, modelId = it.id) }
    }
    val originalId = original?.id
    val form = remember(originalId, visible) {
        AssistantEditorState(original, suggestedModel, gson)
    }
    LaunchedEffect(suggestedModel) {
        if (form.model == null && suggestedModel != null) {
            form.model = suggestedModel
        }
    }

    val distinctBooks = remember(worldBookEntries) {
        worldBookEntries.distinctBy(WorldBookEntry::bookId)
    }
    val selectedModel = form.model?.let(readyModelsByRef::get)
    val modelIsReady = selectedModel != null

    FullScreenEditor(
        visible = visible,
        title = original?.name ?: "创建助手",
        onDismiss = onDismiss,
        saveEnabled = modelIsReady,
        onSave = {
            runCatching { onSave(form.toProfile(original, gson)) }
                .onFailure { form.error = it.message }
        }
    ) {
        surfaceItem(key = "section-core") { WearSectionHeader("模型与身份") }
        if (readyModels.isEmpty()) {
            surfaceItem(key = "no-models-card") {
                WearInfoCard("还没有可用模型", "连接供应商后添加或拉取模型")
            }
            surfaceItem(key = "open-providers") {
                WearActionButton(
                    label = "先添加模型",
                    secondary = "连接供应商后添加或拉取模型",
                    icon = Icons.Default.CloudOff,
                    primary = true,
                    onClick = onOpenProviders
                )
            }
        } else {
            surfaceItem(key = "model-selector") {
                WearSelectionField(
                    label = "选择模型",
                    value = form.model,
                    options = readyModels.map { ModelRef(it.providerId, it.id) },
                    icon = Icons.Default.AutoAwesome,
                    onSelect = { form.model = it },
                    optionLabel = { ref ->
                        val candidate = ref?.let(readyModelsByRef::get)
                        val provider = ref?.let { readyProvidersById[it.providerId] }
                        candidate?.let { "${it.displayName} · ${provider?.name.orEmpty()}" } ?: "尚未选择模型"
                    }
                )
            }
            if (!modelIsReady) {
                item(key = "model-required-hint") {
                    Text(
                        tr("选择一个模型后即可保存"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        item(key = "field-name") { WearTextField(form.name, { form.name = it }, "名称") }
        item(key = "field-prompt") { WearTextField(form.systemPrompt, { form.systemPrompt = it }, "系统提示词", 8) }

        // --- Section 1: Reasoning & Token Budgets ---
        surfaceItem(key = "toggle-budgets") {
            val budgetSummary = buildList {
                if (form.reasoning) {
                    val b = form.reasoningBudget?.let { formatCompactTokens(it.toLong()) }
                        ?: form.reasoningEffort.displayName()
                    add("${tr("思考")}: $b")
                }
                form.dailyTokenBudget?.let { add("${tr("日预算")}: ${formatCompactTokens(it.toLong())}") }
                form.sessionTokenBudget?.let { add("${tr("会话预算")}: ${formatCompactTokens(it.toLong())}") }
            }.joinToString(" · ").ifBlank { "思考强度、思考预算与 Token 限额" }
            WearActionButton(
                label = if (form.showBudgetSection) "收起推理与预算" else "推理与预算",
                secondary = budgetSummary,
                icon = Icons.Default.AccountBalanceWallet,
                onClick = { form.showBudgetSection = !form.showBudgetSection }
            )
        }
        if (form.showBudgetSection) {
            surfaceItem(key = "switch-reasoning") {
                WearSwitchButton(
                    label = "推理 / 思考",
                    secondary = "启用深度思考模式",
                    icon = Icons.Default.Psychology,
                    checked = form.reasoning,
                    onCheckedChange = { form.reasoning = it }
                )
            }
            if (form.reasoning) {
                surfaceItem(key = "select-reasoning-effort") {
                    WearSelectionField(
                        label = "思考强度",
                        value = form.reasoningEffort,
                        options = ReasoningEffort.entries,
                        onSelect = { form.reasoningEffort = it },
                        optionLabel = { it.displayName() }
                    )
                }
                surfaceItem(key = "select-reasoning-budget") {
                    WearSelectionField(
                        label = "思考 Token 预算",
                        value = form.reasoningBudget,
                        options = REASONING_BUDGET_OPTIONS,
                        onSelect = { form.reasoningBudget = it },
                        optionLabel = { budget ->
                            budget?.let { "${formatCompactTokens(it.toLong())} tokens" } ?: "自动"
                        }
                    )
                }
            }
            val currentDailyBudget = form.dailyTokenBudget
            if (original != null && currentDailyBudget != null) {
                surfaceItem(key = "daily-budget-progress") {
                    WearBudgetProgressCard(
                        title = "今日已用预算",
                        used = dailyTokensUsed,
                        limit = currentDailyBudget
                    )
                }
            }
            surfaceItem(key = "select-daily-budget") {
                WearSelectionField(
                    label = "每日 Token 预算",
                    value = form.dailyTokenBudget,
                    options = DAILY_BUDGET_OPTIONS,
                    onSelect = { form.dailyTokenBudget = it },
                    optionLabel = { budget ->
                        budget?.let { "${formatCompactTokens(it.toLong())} tokens" } ?: "不限"
                    }
                )
            }
            surfaceItem(key = "select-session-budget") {
                WearSelectionField(
                    label = "单次会话预算",
                    value = form.sessionTokenBudget,
                    options = SESSION_BUDGET_OPTIONS,
                    onSelect = { form.sessionTokenBudget = it },
                    optionLabel = { budget ->
                        budget?.let { "${formatCompactTokens(it.toLong())} tokens" } ?: "不限"
                    }
                )
            }
            if (form.dailyTokenBudget != null || form.sessionTokenBudget != null) {
                surfaceItem(key = "select-budget-action") {
                    WearSelectionField(
                        label = "超预算处理",
                        value = form.budgetLimitAction,
                        options = BudgetLimitAction.entries,
                        onSelect = { form.budgetLimitAction = it },
                        optionLabel = { it.displayName() }
                    )
                }
            }
        }

        // --- Section 2: Generation Parameters ---
        surfaceItem(key = "toggle-generation") {
            val genSummary = buildString {
                append("T=${String.format("%.1f", form.temperature)} · P=${String.format("%.2f", form.topP)}")
                form.maxOutputTokens?.let { append(" · Max ${formatCompactTokens(it.toLong())}") }
            }
            WearActionButton(
                label = if (form.showGenerationSection) "收起生成参数" else "生成参数",
                secondary = genSummary,
                icon = Icons.Default.Tune,
                onClick = { form.showGenerationSection = !form.showGenerationSection }
            )
        }
        if (form.showGenerationSection) {
            surfaceItem(key = "slider-temperature") {
                WearSliderCard(
                    label = "Temperature",
                    valueText = String.format("%.1f", form.temperature),
                    subtitle = "越低越稳定，越高越有创意",
                    value = form.temperature.toFloat(),
                    valueRange = 0.0f..2.0f,
                    steps = 19,
                    segmented = false,
                    onValueChange = { form.temperature = it.toDouble() }
                )
            }
            surfaceItem(key = "slider-top-p") {
                WearSliderCard(
                    label = "Top-P",
                    valueText = String.format("%.2f", form.topP),
                    subtitle = "核采样概率阈值",
                    value = form.topP.toFloat(),
                    valueRange = 0.1f..1.0f,
                    steps = 17,
                    segmented = false,
                    onValueChange = { form.topP = it.toDouble() }
                )
            }
            surfaceItem(key = "select-max-output") {
                WearSelectionField(
                    label = "最大输出 Token",
                    value = form.maxOutputTokens,
                    options = MAX_OUTPUT_TOKEN_OPTIONS,
                    onSelect = { form.maxOutputTokens = it },
                    optionLabel = { limit ->
                        limit?.let { "${formatCompactTokens(it.toLong())} tokens" } ?: "模型默认"
                    }
                )
            }
            surfaceItem(key = "slider-freq-penalty") {
                WearSliderCard(
                    label = "频率惩罚",
                    valueText = if (abs(form.frequencyPenalty) < 0.05) tr("默认") else String.format("%.1f", form.frequencyPenalty),
                    subtitle = "减少重复用词",
                    value = form.frequencyPenalty.toFloat(),
                    valueRange = -2.0f..2.0f,
                    steps = 19,
                    segmented = false,
                    onValueChange = { form.frequencyPenalty = it.toDouble() }
                )
            }
            surfaceItem(key = "slider-pres-penalty") {
                WearSliderCard(
                    label = "存在惩罚",
                    valueText = if (abs(form.presencePenalty) < 0.05) tr("默认") else String.format("%.1f", form.presencePenalty),
                    subtitle = "鼓励引入新话题",
                    value = form.presencePenalty.toFloat(),
                    valueRange = -2.0f..2.0f,
                    steps = 19,
                    segmented = false,
                    onValueChange = { form.presencePenalty = it.toDouble() }
                )
            }
            item(key = "field-stops") {
                WearTextField(form.stopSequencesText, { form.stopSequencesText = it }, "停止词（每行一个）", 4)
            }
        }

        // --- Section 3: Context, Tools & Memory ---
        surfaceItem(key = "toggle-tools") {
            val toolsSummary = buildList {
                form.maxContextMessages?.let { add("${tr("上下文")} $it") }
                if (form.webSearch) add(tr("联网"))
                if (form.memory) add(tr("记忆"))
                if (form.mcpIds.isNotEmpty()) add("MCP ${form.mcpIds.size}")
            }.joinToString(" · ").ifBlank { "上下文限制、联网、记忆与 MCP" }
            WearActionButton(
                label = if (form.showToolsSection) "收起工具与记忆" else "工具与记忆",
                secondary = toolsSummary,
                icon = Icons.Default.Memory,
                onClick = { form.showToolsSection = !form.showToolsSection }
            )
        }
        if (form.showToolsSection) {
            surfaceItem(key = "select-context-messages") {
                WearSelectionField(
                    label = "上下文携带消息数",
                    value = form.maxContextMessages,
                    options = CONTEXT_MESSAGE_OPTIONS,
                    onSelect = { form.maxContextMessages = it },
                    optionLabel = { count -> count?.let { "$it 条消息" } ?: "全部消息" }
                )
            }
            surfaceItem(key = "switch-builtin-tools") {
                WearSwitchButton(
                    label = "内置工具",
                    secondary = "网页抓取、时间与计算器",
                    checked = form.builtInTools,
                    onCheckedChange = { form.builtInTools = it }
                )
            }
            surfaceItem(key = "slider-tool-rounds") {
                WearSliderCard(
                    label = "最大工具轮次",
                    valueText = "${form.maxToolRounds}",
                    subtitle = "限制单次回复最多连续调用工具次数",
                    value = form.maxToolRounds.toFloat(),
                    valueRange = 1f..15f,
                    steps = 13,
                    segmented = false,
                    onValueChange = { form.maxToolRounds = it.roundToInt().coerceIn(1, 15) }
                )
            }
            surfaceItem(key = "switch-web-search") {
                WearSwitchButton(
                    label = "联网搜索",
                    checked = form.webSearch,
                    onCheckedChange = { form.webSearch = it }
                )
            }
            if (form.webSearch) {
                searchProviders.filter(SearchProviderConfig::enabled).forEach { search ->
                    surfaceItem(key = "search-${search.id}") {
                        WearSelectionButton(
                            label = search.name,
                            selected = form.searchProviderId == search.id,
                            onClick = { form.searchProviderId = search.id }
                        )
                    }
                }
            }
            surfaceItem(key = "switch-memory") {
                WearSwitchButton(
                    label = "长期记忆",
                    checked = form.memory,
                    onCheckedChange = { form.memory = it }
                )
            }
            if (form.memory) {
                surfaceItem(key = "switch-auto-memory") {
                    WearSwitchButton(
                        label = "自动提炼记忆",
                        secondary = "从对话中保存稳定偏好与事实",
                        checked = form.autoMemory,
                        onCheckedChange = { form.autoMemory = it }
                    )
                }
            }
            if (mcpServers.isNotEmpty()) {
                surfaceItem(key = "header-mcp") { WearSectionHeader("MCP") }
                mcpServers.forEach { server ->
                    surfaceItem(key = "mcp-${server.id}") {
                        WearCheckboxButton(
                            label = server.name,
                            checked = server.id in form.mcpIds,
                            onCheckedChange = {
                                form.mcpIds = if (server.id in form.mcpIds) {
                                    form.mcpIds - server.id
                                } else {
                                    form.mcpIds + server.id
                                }
                            }
                        )
                    }
                }
            }
            if (distinctBooks.isNotEmpty()) {
                surfaceItem(key = "header-worldbook") { WearSectionHeader("世界书") }
                distinctBooks.forEach { entry ->
                    surfaceItem(key = "book-${entry.bookId}") {
                        WearCheckboxButton(
                            label = entry.bookId,
                            checked = entry.bookId in form.bookIds,
                            onCheckedChange = {
                                form.bookIds = if (entry.bookId in form.bookIds) {
                                    form.bookIds - entry.bookId
                                } else {
                                    form.bookIds + entry.bookId
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- Image generation (contextual) ---
        if (selectedModel?.capabilities?.contains(ModelCapability.IMAGE_GENERATION) == true) {
            surfaceItem(key = "header-image") { WearSectionHeader("图片生成") }
            surfaceItem(key = "select-image-size") {
                WearSelectionField(
                    "图片尺寸",
                    form.imageSize,
                    listOf("1024x1024", "1024x1536", "1536x1024", "auto"),
                    onSelect = { form.imageSize = it }
                )
            }
            surfaceItem(key = "select-image-quality") {
                WearSelectionField(
                    "图片质量",
                    form.imageQuality,
                    listOf("auto", "low", "medium", "high"),
                    onSelect = { form.imageQuality = it }
                )
            }
            surfaceItem(key = "slider-image-count") {
                WearSliderCard(
                    label = "图片数量 1–4",
                    valueText = "${form.imageCount}",
                    value = form.imageCount.toFloat(),
                    valueRange = 1f..4f,
                    steps = 2,
                    segmented = true,
                    onValueChange = { form.imageCount = it.roundToInt().coerceIn(1, 4) }
                )
            }
        }

        // --- Section 4: Description & Custom JSON ---
        surfaceItem(key = "toggle-custom-json") {
            WearActionButton(
                label = if (form.showCustomJsonSection) "收起高级与请求定制" else "高级与请求定制",
                secondary = "描述、自定义请求头与请求体 JSON",
                icon = Icons.Default.Code,
                onClick = { form.showCustomJsonSection = !form.showCustomJsonSection }
            )
        }
        if (form.showCustomJsonSection) {
            item(key = "field-description") { WearTextField(form.description, { form.description = it }, "描述", 3) }
            item(key = "field-headers") { WearTextField(form.headers, { form.headers = it }, "自定义请求头 JSON", 5) }
            item(key = "field-body") { WearTextField(form.customBody, { form.customBody = it }, "自定义请求体 JSON", 6) }
        }

        form.error?.let {
            item(key = "editor-error") { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        if (onDuplicate != null || onDelete != null) {
            surfaceItem(key = "header-manage") { WearSectionHeader("管理") }
            onDuplicate?.let { duplicate ->
                surfaceItem(key = "duplicate-assistant") {
                    WearActionButton(
                        "复制助手",
                        duplicate,
                        icon = Icons.Default.ContentCopy
                    )
                }
            }
            onDelete?.let {
                surfaceItem(key = "delete-assistant") {
                    WearActionButton(
                        "删除助手",
                        { form.confirmingDelete = true },
                        icon = Icons.Default.Delete,
                        danger = true
                    )
                }
            }
        }
    }
    ConfirmActionDialog(
        visible = form.confirmingDelete,
        title = "删除助手？",
        message = "删除后，这个助手将无法恢复。",
        confirmLabel = "确认删除",
        onDismiss = { form.confirmingDelete = false },
        onConfirm = {
            form.confirmingDelete = false
            onDelete?.invoke()
        }
    )
}

private fun ReasoningEffort.displayName(): String = when (this) {
    ReasoningEffort.AUTO -> "自动"
    ReasoningEffort.LOW -> "低（快速）"
    ReasoningEffort.MEDIUM -> "中（均衡）"
    ReasoningEffort.HIGH -> "高（深入）"
}

private fun ReasoningEffort.shortLabel(): String = when (this) {
    ReasoningEffort.AUTO -> "自动"
    ReasoningEffort.LOW -> "低"
    ReasoningEffort.MEDIUM -> "中"
    ReasoningEffort.HIGH -> "高"
}

private fun BudgetLimitAction.displayName(): String = when (this) {
    BudgetLimitAction.WARN -> "仅提醒继续发送"
    BudgetLimitAction.BLOCK -> "达到上限时停止发送"
}
