package com.unlock.docs.ui.theme

import androidx.compose.foundation.background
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
            modifier = Modifier.padding(space.lg).padding(bottom = space.sm),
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
    footerLabel: String? = null,
    onFooterClick: (() -> Unit)? = null,
    forceExpanded: Boolean = false,
) {
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    var expanded by remember(forceExpanded) { mutableStateOf(forceExpanded) }
    val shape = RoundedCornerShape(tokens.radii.sm)

    Column(modifier = modifier) {
        Text(
            label,
            color = if (enabled) colors.textSecondary else colors.textDisabled,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = space.sm, bottom = space.xs),
        )
        Box {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = space.controlHeight)
                        .clip(shape)
                        .background(colors.glassFillMuted)
                        .border(LocalGlassTokens.current.spacing.hairline, colors.border, shape)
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
                modifier =
                    Modifier
                        .background(colors.backdropGlow)
                        .border(tokens.spacing.hairline, colors.border, RoundedCornerShape(tokens.radii.sm)),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                optionLabel(option),
                                color = colors.textPrimary,
                                fontWeight = if (option == value) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                    )
                }
                if (footerLabel != null && onFooterClick != null) {
                    DropdownMenuItem(
                        text = {
                            Text(footerLabel, color = colors.textSecondary, fontWeight = FontWeight.Medium)
                        },
                        onClick = {
                            expanded = false
                            onFooterClick()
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
                            .background(if (selectedNow) colors.glassFillElevated else Color.Transparent)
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
                    .background(if (enabled) colors.sliderThumb else colors.textDisabled),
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
) {
    val colors = LocalGlassTokens.current.colors
    val space = LocalGlassTokens.current.spacing
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (label != null) {
            Text(
                label,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(space.xs))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.fillMaxWidth(),
            colors =
                SliderDefaults.colors(
                    thumbColor = colors.sliderThumb,
                    activeTrackColor = colors.sliderActive,
                    inactiveTrackColor = colors.sliderTrack,
                    activeTickColor = colors.textTertiary,
                    inactiveTickColor = colors.textTertiary,
                ),
        )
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
            else -> Color.Transparent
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
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = true),
    ) {
        GlassCard(
            level = GlassLevel.Elevated,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(colors.dialogFill, RoundedCornerShape(tokens.radii.md)),
        ) {
            Column(modifier = Modifier.padding(space.xl), verticalArrangement = Arrangement.spacedBy(space.md)) {
                Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                Text(
                    text,
                    color = if (emphasizeText) colors.danger else colors.textSecondary,
                    fontWeight = if (emphasizeText) FontWeight.SemiBold else FontWeight.Normal,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissLabel != null && onDismiss != null) {
                        GlassButton(onClick = onDismiss, style = GlassButtonStyle.Ghost) {
                            Text(dismissLabel, color = colors.textSecondary)
                        }
                        Spacer(Modifier.width(space.sm))
                    }
                    GlassButton(onClick = onConfirm, style = GlassButtonStyle.Primary) {
                        Text(confirmLabel, color = colors.onControl, fontWeight = FontWeight.SemiBold)
                    }
                }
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
                                .background(if (selected) colors.tabIndicator else Color.Transparent),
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
