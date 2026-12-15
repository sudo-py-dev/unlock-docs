package com.unlock.docs.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

enum class GlassButtonStyle {
    Primary,
    Secondary,
    Ghost,
}

@Composable
fun GlassSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    GlassCard(modifier = modifier.glassContentColumn(space)) {
        Column(
            modifier = Modifier.padding(space.lg),
            verticalArrangement = Arrangement.spacedBy(space.md),
        ) {
            Text(
                title.uppercase(),
                color = colors.textSecondary,
                fontWeight = FontWeight.SemiBold,
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            )
            content()
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val shape = RoundedCornerShape(tokens.radii.sm)
    Column(modifier = modifier) {
        if (label != null) {
            Text(
                label,
                color = if (enabled) colors.textSecondary else colors.textDisabled,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = space.sm, bottom = space.xs),
            )
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = space.controlHeight)
                    .clip(shape)
                    .background(if (enabled) colors.glassFillMuted else colors.glassFillMuted.copy(alpha = 0.5f))
                    .border(LocalGlassTokens.current.spacing.hairline, colors.border, shape)
                    .padding(horizontal = space.md, vertical = space.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder != null) {
                    Text(placeholder, color = colors.textTertiary)
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    readOnly = readOnly,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle =
                        androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                            color = if (enabled) colors.textPrimary else colors.textDisabled,
                        ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(space.sm))
                trailing()
            }
        }
    }
}

@Composable
fun <T> GlassDropdown(
    value: T,
    options: List<T>,
    onValueChange: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String,
    enabled: Boolean = true,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var anchorWidthPx by remember { mutableIntStateOf(space.hairline.value.toInt()) }
    val shape = RoundedCornerShape(tokens.radii.sm)

    Column(modifier = modifier) {
        Text(
            label,
            color = if (enabled) colors.textSecondary else colors.textDisabled,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = space.sm, bottom = space.xs),
        )
        Box(modifier = Modifier.fillMaxWidth().onSizeChanged { anchorWidthPx = it.width }) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = space.controlHeight)
                        .clip(shape)
                        .background(colors.glassFillMuted)
                        .border(space.hairline, colors.border, shape)
                        .clickable(enabled = enabled) { expanded = true }
                        .padding(horizontal = space.md, vertical = space.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    optionLabel(value),
                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (enabled) colors.iconSecondary else colors.textDisabled,
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(with(density) { anchorWidthPx.toDp() }).background(colors.glassFillMuted),
                offset = DpOffset(tokens.elevation.none, space.xs),
                shape = shape,
                containerColor = colors.popupFill,
                tonalElevation = tokens.elevation.none,
                shadowElevation = tokens.elevation.soft,
                border = BorderStroke(space.hairline, colors.border),
            ) {
                options.forEach { option ->
                    val selected = option == value
                    DropdownMenuItem(
                        text = {
                            Text(
                                optionLabel(option),
                                color = colors.textPrimary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        trailingIcon =
                            if (selected) {
                                {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = colors.iconPrimary,
                                        modifier = Modifier.size(space.iconMd),
                                    )
                                }
                            } else {
                                null
                            },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun <T> GlassSegmentedControl(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    optionLabel: (T) -> String,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val shape = RoundedCornerShape(tokens.radii.pill)

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                label,
                color = colors.textSecondary,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = space.sm, bottom = space.xs),
            )
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.glassFillMuted)
                    .border(LocalGlassTokens.current.spacing.hairline, colors.border, shape)
                    .padding(space.xxs),
            horizontalArrangement = Arrangement.spacedBy(space.xxs),
        ) {
            options.forEach { option ->
                val selectedNow = option == selected
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (selectedNow) colors.selectedFill else colors.transparent)
                            .clickable { onSelected(option) }
                            .padding(vertical = space.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        optionLabel(option),
                        color = if (selectedNow) colors.textPrimary else colors.textSecondary,
                        fontWeight = if (selectedNow) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun GlassSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = space.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = if (enabled) colors.textPrimary else colors.textDisabled,
            fontWeight = FontWeight.Medium,
            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        GlassSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    val trackWidth = space.switchTrackWidth
    val trackHeight = space.switchTrackHeight
    val thumb = space.switchThumb
    Box(
        modifier =
            Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(LocalGlassTokens.current.radii.pill))
                .background(
                    when {
                        !enabled -> colors.controlFillDisabled
                        checked -> colors.controlFill
                        else -> colors.glassFillMuted
                    },
                )
                .border(space.hairline, colors.border, RoundedCornerShape(LocalGlassTokens.current.radii.pill))
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(space.switchPad),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier =
                Modifier
                    .size(thumb)
                    .clip(CircleShape)
                    .background(if (!enabled) colors.textDisabled else if (checked) colors.onControl else colors.sliderThumb),
        )
    }
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    modifier: Modifier = Modifier,
    label: String? = null,
    valueLabel: String? = null,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val density = LocalDensity.current
    val thumb = space.sliderThumbSize
    val thumbPx = with(density) { thumb.toPx() }
    var widthPx by remember { mutableFloatStateOf(thumbPx) }
    val currentOnChange by rememberUpdatedState(onValueChange)
    val rangeSize = valueRange.endInclusive - valueRange.start
    val span = (widthPx - thumbPx).coerceAtLeast(1f)
    val fraction = ((value - valueRange.start) / rangeSize).coerceIn(0f, 1f)

    fun emit(xPx: Float) {
        val raw = ((xPx - thumbPx / 2f) / span).coerceIn(0f, 1f)
        val snapped = if (steps > 0) Math.round(raw * (steps + 1)) / (steps + 1f) else raw
        currentOnChange(valueRange.start + snapped * rangeSize)
    }

    Column(modifier = modifier) {
        if (label != null || valueLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = space.sm).padding(bottom = space.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    label.orEmpty(),
                    color = colors.textSecondary,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                )
                Text(
                    valueLabel.orEmpty(),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(space.touchTarget)
                    .onSizeChanged { widthPx = it.width.toFloat() }
                    .pointerInput(widthPx) { detectTapGestures { emit(it.x) } }
                    .pointerInput(widthPx) {
                        detectHorizontalDragGestures(onDragStart = { emit(it.x) }) { change, _ ->
                            change.consume()
                            emit(change.position.x)
                        }
                    },
            contentAlignment = Alignment.CenterStart,
        ) {
            val pill = RoundedCornerShape(tokens.radii.pill)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(space.sliderTrackHeight)
                        .clip(pill)
                        .background(colors.sliderTrack),
            )
            Box(
                modifier =
                    Modifier
                        .width(with(density) { (span * fraction + thumbPx / 2f).toDp() })
                        .height(space.sliderTrackHeight)
                        .clip(pill)
                        .background(colors.sliderActive),
            )
            Box(
                modifier =
                    Modifier
                        .offset { IntOffset((span * fraction).roundToInt(), 0) }
                        .size(thumb)
                        .shadow(tokens.elevation.soft, CircleShape)
                        .clip(CircleShape)
                        .background(colors.sliderThumb)
                        .border(space.hairline, colors.border, CircleShape)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush =
                                    Brush.verticalGradient(
                                        colors = listOf(colors.transparent, colors.innerShadow),
                                        startY = size.height * 0.5f,
                                        endY = size.height,
                                    ),
                            )
                            val inset = size.width * 0.25f
                            drawLine(
                                color = colors.specular,
                                start = Offset(inset, space.hairline.toPx() * 2f),
                                end = Offset(size.width - inset, space.hairline.toPx() * 2f),
                                strokeWidth = space.hairline.toPx(),
                            )
                        },
            )
        }
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: GlassButtonStyle = GlassButtonStyle.Primary,
    content: @Composable RowScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val shape = RoundedCornerShape(tokens.radii.pill)
    val bg =
        when {
            !enabled -> colors.controlFillDisabled
            style == GlassButtonStyle.Primary -> colors.controlFill
            style == GlassButtonStyle.Secondary -> colors.glassFillElevated
            else -> colors.transparent
        }
    val fg =
        when {
            !enabled -> colors.onControlDisabled
            else -> colors.onControl
        }
    Row(
        modifier =
            modifier
                .height(space.controlHeight)
                .clip(shape)
                .background(bg)
                .border(LocalGlassTokens.current.spacing.hairline, colors.border, shape)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = space.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides fg,
            ) {
                content()
            }
        },
    )
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = LocalGlassTokens.current.colors
    Box(
        modifier =
            modifier
                .size(LocalGlassTokens.current.spacing.touchTarget)
                .clip(CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
fun GlassNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(LocalGlassTokens.current.radii.sm))
                .clickable(onClick = onClick)
                .padding(vertical = space.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, color = colors.textSecondary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.iconSecondary,
        )
    }
}

@Composable
fun GlassDialogContainer(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    val space = tokens.spacing
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        GlassCard(
            level = GlassLevel.Elevated,
            modifier =
                Modifier
                    .padding(horizontal = space.contentInset)
                    .glassContentColumn(space)
                    .background(tokens.colors.popupFill, RoundedCornerShape(tokens.radii.lg)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(space.xl),
                verticalArrangement = Arrangement.spacedBy(space.md),
                content = content,
            )
        }
    }
}

@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
    emphasizeText: Boolean = false,
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    GlassDialogContainer(onDismissRequest = onDismissRequest) {
        Text(
            title,
            color = colors.textPrimary,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        )
        Text(
            text,
            color = if (emphasizeText) colors.danger else colors.textSecondary,
            fontWeight = if (emphasizeText) FontWeight.SemiBold else FontWeight.Normal,
            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dismissLabel != null && onDismiss != null) {
                GlassButton(onClick = onDismiss, style = GlassButtonStyle.Secondary) {
                    Text(dismissLabel, color = colors.textPrimary)
                }
                Spacer(Modifier.width(space.sm))
            }
            GlassButton(onClick = onConfirm, style = GlassButtonStyle.Primary) {
                Text(confirmLabel, color = colors.onControl, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun GlassTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clickable { onSelected(index) }
                            .padding(vertical = space.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        title,
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                    Spacer(Modifier.height(space.xs))
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(0.55f)
                                .height(space.xs)
                                .clip(RoundedCornerShape(tokens.radii.pill))
                                .background(if (selected) colors.tabIndicator else colors.transparent),
                    )
                }
            }
        }
    }
}

@Composable
fun GlassLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    val shape = RoundedCornerShape(LocalGlassTokens.current.radii.pill)
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(space.xs)
                .clip(shape)
                .background(colors.sliderTrack),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(space.xs)
                    .clip(shape)
                    .background(colors.sliderActive),
        )
    }
}

@Composable
fun GlassCircularProgress(
    modifier: Modifier = Modifier,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val transition = rememberInfiniteTransition(label = "GlassCircularProgress")
    val rotation by
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = tokens.motion.slowMs * 3, easing = LinearEasing),
                ),
            label = "GlassCircularProgressRotation",
        )
    androidx.compose.foundation.Canvas(modifier = modifier.rotate(rotation)) {
        val stroke = space.spinnerStroke.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = colors.sliderTrack,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = colors.sliderActive,
            startAngle = -90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}
