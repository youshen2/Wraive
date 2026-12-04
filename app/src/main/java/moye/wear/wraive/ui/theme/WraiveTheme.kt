package moye.wear.wraive.ui.theme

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

val LocalScreenRound = staticCompositionLocalOf { true }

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

@Composable
fun WraiveTheme(
    dynamicColor: Boolean = true,
    customFontPath: String = "",
    localeTag: String = "system",
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scheme = remember(dynamicColor, context) {
        if (dynamicColor) {
            dynamicColorScheme(context) ?: fallbackScheme
        } else {
            fallbackScheme
        }
    }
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
