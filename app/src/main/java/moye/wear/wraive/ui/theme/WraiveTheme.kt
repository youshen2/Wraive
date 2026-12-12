package moye.wear.wraive.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.Typography
import androidx.wear.compose.material3.dynamicColorScheme
import moye.wear.wraive.ui.LocalUiLocaleTag
import java.util.Locale
import kotlin.math.round

val LocalScreenRound = staticCompositionLocalOf { true }

object WraiveTokens {
    val background = Color(0xFF000000)
    val surfaceLow = Color(0xFF1A181F)
    val surface = Color(0xFF221F28)
    val surfaceHigh = Color(0xFF2E2A35)

    // Semantic tokens for live streaming status, tools, citations, and context gauges.
    val success = Color(0xFF7CE8A8)
    val successContainer = Color(0xFF133622)
    val onSuccessContainer = Color(0xFFD5FCE4)
    val warning = Color(0xFFFFCF70)
    val warningContainer = Color(0xFF3F2D0D)
    val onWarningContainer = Color(0xFFFFEBC2)
    val danger = Color(0xFFFFB4AB)
    val dangerContainer = Color(0xFF5C1918)
    val onDangerContainer = Color(0xFFFFDAD6)
}

@Composable
fun statusAccentColor(status: String): Color = when (status) {
    "succeeded", "completed", "ok" -> WraiveTokens.success
    "running", "active", "streaming" -> MaterialTheme.colorScheme.primary
    "warning", "cancelled", "interrupted", "compacting", "pending" -> WraiveTokens.warning
    "failed", "error" -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun statusContainerColor(status: String): Color = when (status) {
    "succeeded", "completed", "ok" -> WraiveTokens.successContainer
    "running", "active", "streaming" -> MaterialTheme.colorScheme.primaryContainer
    "warning", "cancelled", "interrupted", "compacting", "pending" -> WraiveTokens.warningContainer
    "failed", "error" -> MaterialTheme.colorScheme.errorContainer
    else -> MaterialTheme.colorScheme.surfaceContainer
}

fun formatTokenCount(count: Long): String = when {
    count >= 1_000_000L -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 10_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0)
    count >= 1_000L -> String.format(Locale.US, "%.2fK", count / 1_000.0)
    else -> count.toString()
}

fun formatCacheHitPercent(cached: Int, input: Int): Int? {
    if (cached <= 0 || input <= 0) return null
    return round(cached.toDouble() * 100.0 / input.toDouble()).toInt().coerceIn(0, 100)
}

fun formatCacheHitSuffix(cached: Int, input: Int): String =
    formatCacheHitPercent(cached, input)?.let { " · ⚡$it%" } ?: ""

fun countNonWhitespaceChars(text: String): Long = text.count { !it.isWhitespace() }.toLong()

fun formatCharCount(count: Long): String = when {
    count >= 10_000L -> String.format(Locale.US, "%.1f 万字", count / 10_000.0)
    else -> "$count 字"
}

fun formatCharCount(text: String): String = formatCharCount(countNonWhitespaceChars(text))

private val NoOpHapticFeedback = object : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

private val fallbackScheme = ColorScheme(
    primary = Color(0xFFD0BCFF),
    primaryDim = Color(0xFFB69DF8),
    onPrimary = Color(0xFF2B145C),
    primaryContainer = Color(0xFF4B337F),
    onPrimaryContainer = Color(0xFFEDE0FF),
    secondary = Color(0xFFCCC2DC),
    secondaryDim = Color(0xFFB0A7C0),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF474157),
    onSecondaryContainer = Color(0xFFEAE0F7),
    tertiary = Color(0xFFFFB1C8),
    tertiaryDim = Color(0xFFE795AF),
    onTertiary = Color(0xFF54182E),
    tertiaryContainer = Color(0xFF702E46),
    onTertiaryContainer = Color(0xFFFFD9E3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color.Black,
    onBackground = Color(0xFFECE6F0),
    onSurface = Color(0xFFECE6F0),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF948F99),
    outlineVariant = Color(0xFF49454F),
    surfaceContainerLow = Color(0xFF1A181F),
    surfaceContainer = Color(0xFF221F28),
    surfaceContainerHigh = Color(0xFF2E2A35)
)

internal fun safeDynamicColorScheme(context: Context): ColorScheme? = try {
    dynamicColorScheme(context)
} catch (_: SecurityException) {
    null
}

@Composable
fun WraiveTheme(
    dynamicColor: Boolean = true,
    customFontPath: String = "",
    localeTag: String = "system",
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val dynamicScheme = remember(context) { safeDynamicColorScheme(context) }
    val scheme = if (dynamicColor) (dynamicScheme ?: fallbackScheme) else fallbackScheme
    val typography = remember(customFontPath) {
        val fontFamily = customFontPath.takeIf(String::isNotBlank)?.let { path ->
            runCatching { FontFamily(Typeface.createFromFile(path)) }.getOrNull()
        } ?: FontFamily.Default
        Typography(defaultFontFamily = fontFamily)
    }
    val motionScheme = remember { MotionScheme.expressive() }
    val hapticFeedback = if (hapticsEnabled) LocalHapticFeedback.current else NoOpHapticFeedback
    CompositionLocalProvider(
        LocalScreenRound provides LocalConfiguration.current.isScreenRound,
        LocalUiLocaleTag provides localeTag,
        LocalHapticFeedback provides hapticFeedback
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            motionScheme = motionScheme,
            content = content
        )
    }
}
