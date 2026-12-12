package moye.wear.wraive.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.LinearProgressIndicator
import androidx.wear.compose.material3.LinearProgressIndicatorDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Slider
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import moye.wear.wraive.ui.theme.statusAccentColor
import moye.wear.wraive.ui.theme.statusContainerColor
import moye.wear.wraive.ui.tr

val LocalWearBackAction = staticCompositionLocalOf<(() -> Unit)?> { null }
val LocalSurfaceTransformation = compositionLocalOf<SurfaceTransformation?> { null }
val LocalItemTransformModifier = compositionLocalOf<Modifier> { Modifier }
val LocalHeaderPaddingModifier = compositionLocalOf<Modifier> { Modifier }
val LocalButtonPaddingModifier = compositionLocalOf<Modifier> { Modifier }
val LocalCardPaddingModifier = compositionLocalOf<Modifier> { Modifier }

@Composable
fun WearBackButton(onBack: () -> Unit) {
    EdgeButton(
        onClick = onBack,
        buttonSize = EdgeButtonSize.Small,
        colors = ButtonDefaults.filledTonalButtonColors()
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("返回"))
    }
}

class WearFisheyeScope internal constructor(
    private val lazyScope: TransformingLazyColumnScope,
    private val transformationSpec: TransformationSpec,
    private val isRound: Boolean
) {
    /**
     * Item slot for native Wear Material 3 Expressive surface components
     * (Button, FilledTonalButton, Card, TitleCard, SwitchButton, CheckboxButton,
     * RadioButton, ListHeader, ListSubHeader, ButtonGroup).
     * Applies native [SurfaceTransformation] and [transformedHeight] with zero double-transform.
     */
    fun surfaceItem(
        key: Any? = null,
        contentType: Any? = null,
        content: @Composable TransformingLazyColumnItemScope.() -> Unit
    ) {
        lazyScope.item(key = key, contentType = contentType) {
            val transformation = if (isRound) SurfaceTransformation(transformationSpec) else null
            val heightModifier = if (isRound) {
                Modifier.transformedHeight(this, transformationSpec)
            } else {
                Modifier
            }
            CompositionLocalProvider(
                LocalSurfaceTransformation provides transformation,
                LocalItemTransformModifier provides heightModifier,
                LocalHeaderPaddingModifier provides Modifier.minimumVerticalContentPadding(
                    ListHeaderDefaults.minimumTopListContentPadding
                ),
                LocalButtonPaddingModifier provides Modifier.minimumVerticalContentPadding(
                    ButtonDefaults.minimumVerticalListContentPadding
                ),
                LocalCardPaddingModifier provides Modifier.minimumVerticalContentPadding(
                    CardDefaults.minimumVerticalListContentPadding
                )
            ) {
                content()
            }
        }
    }

    fun <T> surfaceItems(
        values: List<T>,
        key: ((T) -> Any)? = null,
        contentType: ((T) -> Any?)? = null,
        content: @Composable TransformingLazyColumnItemScope.(T) -> Unit
    ) {
        values.forEach { value ->
            surfaceItem(
                key = key?.invoke(value),
                contentType = contentType?.invoke(value)
            ) {
                content(value)
            }
        }
    }

    /**
     * General item slot for arbitrary or composite content (TextField, SwipeToReveal, plain Text).
     */
    fun item(
        key: Any? = null,
        contentType: Any? = null,
        content: @Composable TransformingLazyColumnItemScope.() -> Unit
    ) {
        lazyScope.item(key = key, contentType = contentType) {
            CompositionLocalProvider(
                LocalSurfaceTransformation provides null,
                LocalItemTransformModifier provides Modifier
            ) {
                FisheyeItem(transformationSpec, isRound, content)
            }
        }
    }

    fun <T> items(
        values: List<T>,
        key: ((T) -> Any)? = null,
        contentType: ((T) -> Any?)? = null,
        content: @Composable TransformingLazyColumnItemScope.(T) -> Unit
    ) {
        values.forEach { value ->
            item(
                key = key?.invoke(value),
                contentType = contentType?.invoke(value)
            ) {
                content(value)
            }
        }
    }
}

@Composable
private fun TransformingLazyColumnItemScope.FisheyeItem(
    transformationSpec: TransformationSpec,
    isRound: Boolean,
    content: @Composable TransformingLazyColumnItemScope.() -> Unit
) {
    val itemModifier = if (isRound) {
        Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .graphicsLayer {
                with(transformationSpec) {
                    applyContainerTransformation(scrollProgress)
                }
            }
    } else {
        Modifier.fillMaxWidth()
    }
    Box(modifier = itemModifier) {
        this@FisheyeItem.content()
    }
}

@Composable
fun WearListScreen(
    title: String,
    modifier: Modifier = Modifier,
    edgeButton: (@Composable BoxScope.() -> Unit)? = null,
    showBackButton: Boolean = true,
    headerContent: (@Composable () -> Unit)? = null,
    scrollState: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
    content: WearFisheyeScope.() -> Unit
) {
    val transformationSpec = rememberTransformationSpec()
    val isRound = LocalConfiguration.current.isScreenRound
    val onBack = LocalWearBackAction.current
    val resolvedEdgeButton: (@Composable BoxScope.() -> Unit)? = edgeButton
        ?: if (showBackButton) onBack?.let { { WearBackButton(it) } } else null
    val listContent: @Composable BoxScope.(PaddingValues) -> Unit = { contentPadding ->
        TransformingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = scrollState,
            rotaryScrollableBehavior = rememberChatRotaryScrollableBehavior(scrollState),
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            with(WearFisheyeScope(this, transformationSpec, isRound)) {
                surfaceItem(key = "screen-title", contentType = "header") {
                    ListHeader(
                        modifier = Modifier
                            .then(LocalHeaderPaddingModifier.current)
                            .fillMaxWidth()
                            .then(LocalItemTransformModifier.current),
                        transformation = LocalSurfaceTransformation.current
                    ) {
                        if (headerContent != null) {
                            headerContent()
                        } else {
                            Text(
                                text = tr(title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                content()
            }
        }
    }
    if (resolvedEdgeButton == null) {
        ScreenScaffold(
            modifier = modifier.fillMaxSize(),
            scrollState = scrollState,
            content = listContent
        )
    } else {
        ScreenScaffold(
            modifier = modifier.fillMaxSize(),
            scrollState = scrollState,
            edgeButton = resolvedEdgeButton,
            content = listContent
        )
    }
}

@Composable
fun WearActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    secondary: String? = null,
    enabled: Boolean = true,
    primary: Boolean = false,
    danger: Boolean = false,
    secondaryMaxLines: Int = 2,
    onLongClick: (() -> Unit)? = null
) {
    val transformation = LocalSurfaceTransformation.current
    val mergedModifier = modifier
        .then(LocalButtonPaddingModifier.current)
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .then(LocalItemTransformModifier.current)
    val iconSlot: (@Composable BoxScope.() -> Unit)? = icon?.let { image ->
        { Icon(image, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize)) }
    }
    val labelSlot: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Text(
            tr(label),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
    val secondarySlot: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? =
        secondary?.takeIf(String::isNotBlank)?.let { value ->
            {
                Text(
                    tr(value),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = secondaryMaxLines,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

    when {
        danger -> Button(
            onClick = onClick,
            onLongClick = onLongClick,
            enabled = enabled,
            modifier = mergedModifier,
            transformation = transformation,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                secondaryContentColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.82f),
                iconColor = MaterialTheme.colorScheme.onErrorContainer
            ),
            icon = iconSlot,
            label = labelSlot,
            secondaryLabel = secondarySlot
        )
        primary -> Button(
            onClick = onClick,
            onLongClick = onLongClick,
            enabled = enabled,
            modifier = mergedModifier,
            transformation = transformation,
            colors = ButtonDefaults.buttonColors(),
            icon = iconSlot,
            label = labelSlot,
            secondaryLabel = secondarySlot
        )
        else -> FilledTonalButton(
            onClick = onClick,
            onLongClick = onLongClick,
            enabled = enabled,
            modifier = mergedModifier,
            transformation = transformation,
            colors = ButtonDefaults.filledTonalButtonColors(
                iconColor = MaterialTheme.colorScheme.primary
            ),
            icon = iconSlot,
            label = labelSlot,
            secondaryLabel = secondarySlot
        )
    }
}

@Composable
fun WearSwitchButton(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    secondary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    SwitchButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier
            .then(LocalButtonPaddingModifier.current)
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        icon = icon?.let { image ->
            { Icon(image, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize)) }
        },
        label = {
            Text(
                tr(label),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        secondaryLabel = secondary?.takeIf(String::isNotBlank)?.let { value ->
            {
                Text(
                    tr(value),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

@Composable
fun WearSectionHeader(
    title: String,
    icon: ImageVector? = null
) {
    ListSubHeader(
        modifier = Modifier
            .then(LocalHeaderPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        contentColor = MaterialTheme.colorScheme.primary,
        icon = icon?.let { image ->
            {
                Icon(
                    image,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        label = {
            Text(
                tr(title),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

@Composable
fun WearInfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    TitleCard(
        title = {
            Text(
                tr(title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            titleColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(
            tr(description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun WearEmptyCard(
    title: String,
    description: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    TitleCard(
        onClick = {},
        enabled = false,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = tr(title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            titleColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        if (description.isNotBlank()) {
            Text(
                text = tr(description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WearStatusCard(
    title: String,
    statusKey: String,
    statusLabel: String,
    detail: String = "",
    subtitle: String = "",
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tint = statusAccentColor(statusKey)
    val container = statusContainerColor(statusKey)
    val running = statusKey == "running" || statusKey == "streaming"
    TitleCard(
        onClick = { onClick?.invoke() },
        onLongClick = onLongClick,
        enabled = onClick != null,
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = container,
            titleColor = MaterialTheme.colorScheme.onSurface,
            timeColor = tint,
            subtitleColor = tint,
            contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        ),
        time = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (running) {
                    CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 2.dp)
                }
                if (statusLabel.isNotBlank()) {
                    Text(tr(statusLabel), maxLines = 1)
                }
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (icon != null && !running) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = tint)
                }
                Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        },
        subtitle = subtitle.takeIf(String::isNotBlank)?.let { value ->
            { Text(tr(value), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        content = detail.takeIf(String::isNotBlank)?.let { value ->
            { Text(tr(value), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
    )
}

@Composable
fun WearMetricCard(
    title: String,
    value: String,
    detail: String = "",
    progress: Float? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = tr(title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (value.isNotBlank()) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1
                )
            }
        }
        progress?.let { ratio ->
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                strokeWidth = LinearProgressIndicatorDefaults.StrokeWidthSmall,
                colors = ProgressIndicatorDefaults.colors(
                    indicatorColor = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            )
        }
        if (detail.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = tr(detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WearSliderCard(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    segmented: Boolean = steps <= 8,
    enabled: Boolean = true
) {
    TitleCard(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        },
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = tr(subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Slider(
                value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                onValueChange = onValueChange,
                steps = steps,
                valueRange = valueRange,
                segmented = segmented,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun WearBudgetProgressCard(
    title: String,
    used: Long,
    limit: Int,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val ratio = (used.toFloat() / limit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val overBudget = used >= limit
    val nearBudget = !overBudget && ratio >= 0.8f
    val indicatorColor = when {
        overBudget -> MaterialTheme.colorScheme.error
        nearBudget -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    TitleCard(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${formatCompactTokens(used)} / ${formatCompactTokens(limit.toLong())}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = indicatorColor,
                    maxLines = 1
                )
            }
        },
        modifier = modifier
            .then(LocalCardPaddingModifier.current)
            .fillMaxWidth()
            .then(LocalItemTransformModifier.current),
        transformation = LocalSurfaceTransformation.current,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
                progress = { ratio },
                colors = ProgressIndicatorDefaults.colors(
                    indicatorColor = indicatorColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = tr(subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun formatCompactTokens(tokens: Long): String = when {
    tokens >= 1_000_000L -> String.format("%.1fM", tokens / 1_000_000.0)
    tokens >= 10_000L -> "${tokens / 1_000L}K"
    tokens >= 1_000L -> String.format("%.1fK", tokens / 1_000.0)
    else -> tokens.toString()
}
