package moye.wear.wraive.ui.components

import android.content.Context
import android.util.LruCache
import android.util.TypedValue
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Schema
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import moye.wear.wraive.ui.theme.WraiveTokens
import moye.wear.wraive.ui.tr
import io.noties.markwon.Markwon
import io.noties.markwon.SoftBreakAddsNewLinePlugin
import io.noties.markwon.ext.latex.JLatexMathPlugin
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.ext.tasklist.TaskListPlugin
import io.noties.markwon.html.HtmlPlugin
import io.noties.markwon.inlineparser.MarkwonInlineParserPlugin
import io.noties.markwon.image.AsyncDrawableScheduler

@Composable
internal fun MarkdownMessageText(text: String, color: Color) {
    val segments = remember(text) { splitFencedSegments(text) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        segments.forEach { segment ->
            when (segment.kind) {
                MarkdownSegmentKind.MARKDOWN -> NativeMarkdownText(segment.content, color)
                MarkdownSegmentKind.CODE -> CodeCard(segment.content, segment.language)
                MarkdownSegmentKind.MERMAID -> MermaidCard(segment.content)
            }
        }
    }
}

@Composable
private fun NativeMarkdownText(markdown: String, color: Color) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val textSize = MaterialTheme.typography.bodyMedium.fontSize
    val textSizePx = with(density) { textSize.toPx() }
    val textColor = color.toArgb()
    val markwon = remember(context, textSizePx, textColor) {
        cachedNativeMarkwon(context, textSizePx, textColor)
    }
    val normalized = remember(markdown) { normalizeLatexDelimiters(markdown.trim()) }
    AndroidView(
        factory = { viewContext ->
            TextView(viewContext).apply {
                setTextColor(textColor)
                setLinkTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize.value)
                includeFontPadding = false
                setLineSpacing(0f, 1.08f)
                setTextIsSelectable(true)
            }
        },
        update = { textView ->
            textView.setTextColor(textColor)
            textView.setLinkTextColor(textColor)
            setStreamingMarkdown(markwon, textView, normalized)
        },
        onReset = null,
        onRelease = { AsyncDrawableScheduler.unschedule(it) },
        modifier = Modifier.fillMaxWidth()
    )
}

private val markwonCache = object : LruCache<Long, Markwon>(8) {}

internal fun cachedNativeMarkwon(
    context: Context,
    textSizePx: Float,
    textColor: Int
): Markwon {
    val appContext = context.applicationContext ?: context
    val key = (textSizePx.toBits().toLong() shl 32) xor (textColor.toLong() and 0xFFFFFFFFL)
    synchronized(markwonCache) {
        markwonCache.get(key)?.let { return it }
        return createNativeMarkwon(appContext, textSizePx, textColor).also {
            markwonCache.put(key, it)
        }
    }
}

internal fun createNativeMarkwon(
    context: Context,
    textSizePx: Float,
    textColor: Int
): Markwon = Markwon.builder(context)
    .usePlugin(MarkwonInlineParserPlugin.create())
    .usePlugin(TablePlugin.create(context))
    .usePlugin(StrikethroughPlugin.create())
    .usePlugin(TaskListPlugin.create(context))
    .usePlugin(HtmlPlugin.create())
    .usePlugin(SoftBreakAddsNewLinePlugin.create())
    .usePlugin(StreamingLatexPlugin(JLatexMathPlugin.create(textSizePx) { builder ->
        builder.inlinesEnabled(true)
        builder.theme().textColor(textColor)
    }))
    .build()

@Composable
private fun CodeCard(source: String, language: String) {
    val colors = MaterialTheme.colorScheme
    val keywordColor = colors.tertiary
    val literalColor = colors.secondary
    val commentColor = colors.onSurfaceVariant.copy(alpha = 0.68f)
    val numberColor = colors.primary
    val highlighted = remember(source, keywordColor, literalColor, commentColor, numberColor) {
        highlightCode(source, keywordColor, literalColor, commentColor, numberColor)
    }
    val lineCount = remember(source) { source.lineSequence().count() }
    val displayLang = language.ifBlank { "code" }.lowercase()
    var openFullscreen by remember(source) { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            .border(BorderStroke(0.75.dp, colors.outlineVariant.copy(alpha = 0.55f)), shape)
            .clickable { openFullscreen = true }
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.secondary.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(12.dp), tint = colors.secondary)
            }
            Text(
                text = displayLang,
                color = colors.secondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "$lineCount ${tr("行")} ›",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WraiveTokens.background.copy(alpha = 0.28f))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            )
        }
        Text(
            text = highlighted,
            color = colors.onSurface,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 12,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
    }

    WearReaderDialog(
        visible = openFullscreen,
        title = displayLang,
        content = source,
        badge = "完整代码",
        icon = Icons.Default.Code,
        monospace = true,
        onDismiss = { openFullscreen = false }
    )
}

@Composable
private fun MermaidCard(source: String) {
    val colors = MaterialTheme.colorScheme
    val lineCount = remember(source) { source.lineSequence().count() }
    var openFullscreen by remember(source) { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            .border(BorderStroke(0.75.dp, colors.tertiary.copy(alpha = 0.30f)), shape)
            .clickable { openFullscreen = true }
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.tertiary.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Schema, contentDescription = null, modifier = Modifier.size(12.dp), tint = colors.tertiary)
            }
            Text(
                text = "Mermaid",
                color = colors.tertiary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "$lineCount ${tr("行")} ›",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WraiveTokens.background.copy(alpha = 0.28f))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            )
        }
        Text(
            text = source,
            color = colors.onSurface,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 10,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
    }

    WearReaderDialog(
        visible = openFullscreen,
        title = "Mermaid",
        content = source,
        badge = "图表源码",
        icon = Icons.Default.Schema,
        monospace = true,
        onDismiss = { openFullscreen = false }
    )
}

private data class MarkdownSegment(
    val content: String,
    val kind: MarkdownSegmentKind,
    val language: String = ""
)

private enum class MarkdownSegmentKind { MARKDOWN, CODE, MERMAID }

private val FENCE_REGEX = Regex("```([^\\n`]*)\\n([\\s\\S]*?)(?:```|$)")
private val NUMBER_REGEX = Regex("\\b(?:true|false|null|nil|None|[0-9]+(?:\\.[0-9]+)?)\\b")
private val KEYWORD_REGEX = Regex(
    "\\b(?:abstract|as|async|await|break|case|catch|class|const|continue|data|def|do|else|enum|extends|false|final|finally|for|fun|function|if|implements|import|in|interface|internal|is|let|new|null|object|override|package|private|protected|public|return|sealed|static|struct|super|suspend|switch|this|throw|true|try|typealias|typeof|val|var|void|when|while|with|yield)\\b"
)
private val LITERAL_REGEX = Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'")
private val COMMENT_REGEX = Regex("(?m)//.*$|/\\*[\\s\\S]*?\\*/|(?m)^\\s*#.*$")

private fun splitFencedSegments(text: String): List<MarkdownSegment> {
    val result = mutableListOf<MarkdownSegment>()
    var cursor = 0
    FENCE_REGEX.findAll(text).forEach { match ->
        if (match.range.first > cursor) {
            result += MarkdownSegment(text.substring(cursor, match.range.first), MarkdownSegmentKind.MARKDOWN)
        }
        val language = match.groupValues[1].trim()
        val content = match.groupValues[2].trimEnd()
        result += MarkdownSegment(
            content = content,
            kind = if (language.equals("mermaid", ignoreCase = true)) {
                MarkdownSegmentKind.MERMAID
            } else {
                MarkdownSegmentKind.CODE
            },
            language = language
        )
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        result += MarkdownSegment(text.substring(cursor), MarkdownSegmentKind.MARKDOWN)
    }
    return result.filter { it.content.isNotBlank() }
}

private fun highlightCode(
    source: String,
    keywordColor: Color,
    literalColor: Color,
    commentColor: Color,
    numberColor: Color
): AnnotatedString {
    val builder = AnnotatedString.Builder(source)
    fun add(pattern: Regex, color: Color, weight: FontWeight? = null) {
        pattern.findAll(source).forEach { match ->
            builder.addStyle(
                SpanStyle(color = color, fontWeight = weight),
                match.range.first,
                match.range.last + 1
            )
        }
    }
    add(NUMBER_REGEX, numberColor)
    add(KEYWORD_REGEX, keywordColor, FontWeight.SemiBold)
    add(LITERAL_REGEX, literalColor)
    add(COMMENT_REGEX, commentColor)
    return builder.toAnnotatedString()
}
