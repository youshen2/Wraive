package moye.wear.wraive.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.Dialog
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import moye.wear.wraive.ui.theme.formatCharCount
import moye.wear.wraive.ui.tr

@Composable
internal fun WearReaderDialog(
    visible: Boolean,
    title: String,
    content: String,
    badge: String = "全文阅读",
    icon: ImageVector = Icons.Default.Description,
    monospace: Boolean = false,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current
    val state = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val rotaryBehavior = rememberChatRotaryScrollableBehavior(state)
    var largeFont by remember(title, content) { mutableStateOf(false) }
    val chunks = remember(content, monospace) {
        if (monospace) listOf(content) else splitReaderParagraphs(content)
    }
    val metaText = remember(content, monospace) {
        if (monospace) {
            val lines = content.lineSequence().count()
            "$lines 行"
        } else {
            formatCharCount(content)
        }
    }
    val copiedToast = tr("已复制")
    val copyAll = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(title, content))
        Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
    }

    Dialog(
        visible = true,
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ScreenScaffold(
            scrollState = state,
            edgeButton = {
                EdgeButton(
                    onClick = copyAll,
                    buttonSize = EdgeButtonSize.ExtraSmall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = tr("复制"), modifier = Modifier.size(18.dp))
                }
            }
        ) { padding ->
            LazyColumn(
                state = state,
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = padding.calculateTopPadding() + 14.dp,
                    bottom = padding.calculateBottomPadding() + 26.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .requestFocusOnHierarchyActive()
                    .rotaryScrollable(rotaryBehavior, focusRequester)
            ) {
                item(key = "reader-header") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                if (monospace) Icons.Default.Code else icon,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${tr(badge)} · $metaText",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        CompactButton(
                            onClick = { largeFont = !largeFont },
                            colors = ButtonDefaults.filledTonalButtonColors()
                        ) {
                            Text(tr(if (largeFont) "字号：大 · 切标准" else "字号：标准 · 放大"))
                        }
                    }
                }
                if (monospace) {
                    item(key = "reader-code") {
                        SelectionContainer {
                            Text(
                                text = content,
                                style = if (largeFont) {
                                    MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 20.sp
                                    )
                                } else {
                                    MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 17.sp
                                    )
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .horizontalScroll(rememberScrollState())
                                    .padding(10.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(chunks, key = { idx, _ -> "reader-p-$idx" }) { _, paragraph ->
                        SelectionContainer {
                            Text(
                                text = paragraph,
                                style = if (largeFont) {
                                    MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp)
                                } else {
                                    MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp)
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun splitReaderParagraphs(text: String, maxChunk: Int = 560): List<String> {
    if (text.isBlank()) return emptyList()
    val result = mutableListOf<String>()
    text.replace("\r\n", "\n").split("\n\n").forEach { rawPara ->
        val para = rawPara.trim()
        if (para.isEmpty()) return@forEach
        if (para.length <= maxChunk) {
            result += para
        } else {
            var start = 0
            while (start < para.length) {
                var end = (start + maxChunk).coerceAtMost(para.length)
                if (end < para.length) {
                    for (i in end - 1 downTo start + maxChunk / 2) {
                        if (para[i] == '\n' || para[i] == '。' || para[i] == '！' || para[i] == '？' || para[i] == '.') {
                            end = i + 1
                            break
                        }
                    }
                    if (end < para.length && para[end - 1].isHighSurrogate() && para[end].isLowSurrogate()) {
                        end--
                    }
                }
                result += para.substring(start, end)
                start = end
            }
        }
    }
    return result
}
