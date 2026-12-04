package moye.wear.wraive.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import moye.wear.wraive.ui.components.WearActionButton
import moye.wear.wraive.ui.components.WearListScreen
import moye.wear.wraive.ui.components.WearSectionHeader

@Composable
fun MainMenuScreen(
    onNewConversation: (Boolean) -> Unit,
    newConversationHint: String?,
    onOpenArchive: () -> Unit,
    onOpenAssistants: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    onOpenTranslate: (() -> Unit)? = null
) {
    WearListScreen("菜单") {
        surfaceItem(key = "new-conversation") {
            WearActionButton(
                "新对话",
                { onNewConversation(false) },
                icon = Icons.Default.Add,
                primary = true,
                secondary = newConversationHint
            )
        }
        surfaceItem(key = "temporary-conversation") {
            WearActionButton(
                "临时对话",
                { onNewConversation(true) },
                icon = Icons.Default.VisibilityOff,
                secondary = "关闭后不写入历史记录"
            )
        }
        surfaceItem(key = "assistants") {
            WearActionButton("管理助手", onOpenAssistants, icon = Icons.Default.AutoAwesome)
        }
        if (onOpenSearch != null || onOpenTranslate != null) {
            surfaceItem(key = "tools-section") { WearSectionHeader("快捷工具") }
            onOpenSearch?.let { openSearch ->
                surfaceItem(key = "global-search") {
                    WearActionButton("全局搜索", openSearch, icon = Icons.Default.Search)
                }
            }
            onOpenTranslate?.let { openTranslate ->
                surfaceItem(key = "translate") {
                    WearActionButton("翻译工作台", openTranslate, icon = Icons.Default.Translate)
                }
            }
        }
        surfaceItem(key = "manage-section") { WearSectionHeader("管理") }
        surfaceItem(key = "archive") {
            WearActionButton("归档会话", onOpenArchive, icon = Icons.Default.Archive)
        }
        surfaceItem(key = "settings") {
            WearActionButton("设置", onOpenSettings, icon = Icons.Default.Settings)
        }
    }
}
