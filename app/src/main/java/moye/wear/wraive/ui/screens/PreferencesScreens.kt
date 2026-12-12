package moye.wear.wraive.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Upload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.launch
import moye.wear.wraive.data.BackupService
import moye.wear.wraive.data.ForeignImportService
import moye.wear.wraive.model.AppPreferences
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearInfoCard
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearSectionHeader
import moye.wear.wraive.ui.components.WearSelectionField
import moye.wear.wraive.ui.components.WearSwitchButton
import moye.wear.wraive.ui.components.rememberWearFilePicker
import moye.wear.wraive.ui.theme.safeDynamicColorScheme
import moye.wear.wraive.ui.tr
import java.io.File

@Composable
fun AppearanceScreen(
    preferences: AppPreferences,
    onUpdate: ((AppPreferences) -> AppPreferences) -> Unit
) {
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onUpdate { it.copy(backgroundGeneration = granted) }
    }
    val fontPicker = rememberWearFilePicker { uri ->
        runCatching {
            val file = File(context.filesDir, "custom-font.ttf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use(input::copyTo)
            } ?: error("无法读取字体文件")
            onUpdate { it.copy(customFontPath = file.absolutePath) }
        }
    }
    WearListScreen("外观与行为") {
        surfaceItem(key = "section-display") { WearSectionHeader("显示") }
        surfaceItem(key = "dynamic-color") {
            val dynamicColorAvailable = remember(context) { safeDynamicColorScheme(context) != null }
            WearSwitchButton(
                label = "动态配色",
                secondary = if (dynamicColorAvailable) "跟随手表系统主题" else "当前系统不支持动态配色",
                checked = preferences.dynamicColor && dynamicColorAvailable,
                enabled = dynamicColorAvailable,
                onCheckedChange = { checked -> onUpdate { it.copy(dynamicColor = checked) } }
            )
        }
        surfaceItem(key = "language") {
            WearSelectionField(
                "语言",
                preferences.localeTag,
                listOf("system", "zh", "en"),
                onSelect = { value -> onUpdate { it.copy(localeTag = value) } },
                optionLabel = { value ->
                    when (value) {
                        "zh" -> "简体中文"
                        "en" -> "English"
                        else -> "跟随系统"
                    }
                }
            )
        }
        surfaceItem(key = "custom-font") {
            WearActionButton(
                label = if (preferences.customFontPath.isBlank()) "选择自定义字体" else "更换自定义字体",
                secondary = "支持 TTF / OTF",
                icon = Icons.Default.FontDownload,
                onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream")) }
            )
        }
        if (preferences.customFontPath.isNotBlank()) {
            surfaceItem(key = "reset-font") {
                WearActionButton(
                    "恢复系统字体",
                    {
                        File(preferences.customFontPath).delete()
                        onUpdate { it.copy(customFontPath = "") }
                    },
                    icon = Icons.Default.Delete
                )
            }
        }
        surfaceItem(key = "section-reply") { WearSectionHeader("回复内容") }
        surfaceItem(key = "show-reasoning") {
            WearSwitchButton(
                label = "显示思考过程",
                secondary = "可在回复气泡中展开",
                checked = preferences.showReasoning,
                onCheckedChange = { checked -> onUpdate { it.copy(showReasoning = checked) } }
            )
        }
        surfaceItem(key = "show-provider") {
            WearSwitchButton(
                label = "显示供应商",
                secondary = "在消息详情展示来源",
                checked = preferences.showProvider,
                onCheckedChange = { checked -> onUpdate { it.copy(showProvider = checked) } }
            )
        }
        surfaceItem(key = "markdown") {
            WearSwitchButton(
                label = "Markdown 渲染",
                secondary = "代码、强调与列表格式",
                checked = preferences.markdownEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(markdownEnabled = checked) } }
            )
        }
        surfaceItem(key = "section-behavior") { WearSectionHeader("对话行为") }
        surfaceItem(key = "bg-gen") {
            WearSwitchButton(
                label = "后台生成",
                secondary = "离开应用后继续接收回复",
                checked = preferences.backgroundGeneration,
                onCheckedChange = { checked ->
                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onUpdate { it.copy(backgroundGeneration = checked) }
                    }
                }
            )
        }
        surfaceItem(key = "context-compression") {
            WearSwitchButton(
                label = "上下文压缩",
                secondary = "接近模型限制时自动总结早期消息",
                checked = preferences.contextCompressionEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(contextCompressionEnabled = checked) } }
            )
        }
        surfaceItem(key = "auto-title") {
            WearSwitchButton(
                label = "自动标题",
                secondary = "使用首条消息生成会话标题",
                checked = preferences.autoTitle,
                onCheckedChange = { checked -> onUpdate { it.copy(autoTitle = checked) } }
            )
        }
        surfaceItem(key = "auto-speak") {
            WearSwitchButton(
                label = "自动朗读回复",
                secondary = "使用当前语音服务朗读新回复",
                checked = preferences.autoSpeakReplies,
                onCheckedChange = { checked -> onUpdate { it.copy(autoSpeakReplies = checked) } }
            )
        }
        surfaceItem(key = "section-feedback") { WearSectionHeader("操作反馈") }
        surfaceItem(key = "haptics") {
            WearSwitchButton(
                label = "触觉反馈",
                secondary = "旋钮与操作反馈",
                checked = preferences.hapticsEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(hapticsEnabled = checked) } }
            )
        }
    }
}

@Composable
fun BackupScreen(
    backupService: BackupService,
    foreignImportService: ForeignImportService
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { backupService.export(it) }
                    ?: error("无法创建备份文件")
            }.onSuccess {
                status = "备份已导出"
            }.onFailure {
                status = it.message
            }
        }
    }
    val importLauncher = rememberWearFilePicker { uri ->
        scope.launch {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { backupService.import(it) }
                    ?: error("无法读取备份文件")
            }.onSuccess {
                status = "恢复完成"
            }.onFailure {
                status = it.message
            }
        }
    }
    val foreignImportLauncher = rememberWearFilePicker { uri ->
        scope.launch {
            runCatching {
                val name = uri.lastPathSegment.orEmpty()
                context.contentResolver.openInputStream(uri)?.use {
                    foreignImportService.import(it, name)
                } ?: error("无法读取导入文件")
            }.onSuccess {
                status = it.displayText()
            }.onFailure {
                status = it.message
            }
        }
    }
    WearListScreen("备份与恢复") {
        surfaceItem(key = "backup-info") {
            WearInfoCard(
                "本地备份说明",
                "备份包含会话、助手、供应商、密钥、搜索、MCP、记忆与设置。请妥善保管文件。"
            )
        }
        surfaceItem(key = "export") {
            WearActionButton(
                "导出完整备份",
                { exportLauncher.launch("Wraive-backup.json") },
                icon = Icons.Default.Upload,
                primary = true
            )
        }
        surfaceItem(key = "import") {
            WearActionButton(
                "从备份恢复",
                { importLauncher.launch(arrayOf("application/json", "text/json", "*/*")) },
                icon = Icons.Default.Download
            )
        }
        surfaceItem(key = "foreign-import") {
            WearActionButton(
                "导入应用备份",
                { foreignImportLauncher.launch(arrayOf("application/json", "application/zip", "*/*")) },
                secondary = "Chatbox / Cherry · JSON / ZIP",
                icon = Icons.Default.Download
            )
        }
        status?.let { item(key = "status") { Text(tr(it), color = MaterialTheme.colorScheme.primary) } }
    }
}
