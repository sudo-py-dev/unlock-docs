package com.unlock.docs.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Central design tokens for Unlock-Docs liquid glass UI.
 * Neutral greys and whites only — no brand accent.
 */
@Immutable
data class GlassColorTokens(
    val backdrop: Color,
    val backdropGlow: Color,
    val glassFill: Color,
    val glassFillElevated: Color,
    val glassFillMuted: Color,
    val border: Color,
    val specular: Color,
    val innerShadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val textInverse: Color,
    val iconPrimary: Color,
    val iconSecondary: Color,
    val iconTertiary: Color,
    val ripple: Color,
    val overlay: Color,
    val success: Color,
    val danger: Color,
    val sliderTrack: Color,
    val sliderActive: Color,
    val sliderThumb: Color,
    val tabIndicator: Color,
    val controlFill: Color,
    val controlFillDisabled: Color,
    val onControl: Color,
    val onControlDisabled: Color,
    val popupFill: Color,
    val selectedFill: Color,
    /** Fully transparent: scaffold backgrounds, unselected fills, gradient starts. */
    val transparent: Color,
)

@Immutable
data class GlassSpacingTokens(
    /** 4/8 grid: 4, 8, 12, 16, 24, 32, 48 */
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
    /** Phone screen edge padding. */
    val screen: Dp = 16.dp,
    /** Desktop / tablet screen edge padding. */
    val screenDesktop: Dp = 24.dp,
    val sectionGap: Dp = 24.dp,
    val itemGap: Dp = 8.dp,
    val itemGapLoose: Dp = 12.dp,
    val panelMaxWidth: Dp = 600.dp,
    val sheetMaxHeight: Dp = 400.dp,
    val controlHeight: Dp = 48.dp,
    val rowHeight: Dp = 48.dp,
    val touchTarget: Dp = 48.dp,
    /** Shared horizontal inset for screen content columns (phone). */
    val contentInset: Dp = 16.dp,
    val contentInsetDesktop: Dp = 24.dp,
    val hairline: Dp = 1.dp,
    val iconSm: Dp = 16.dp,
    val iconMd: Dp = 20.dp,
    val iconLg: Dp = 24.dp,
    val switchTrackWidth: Dp = 48.dp,
    val switchTrackHeight: Dp = 28.dp,
    val switchThumb: Dp = 22.dp,
    val switchPad: Dp = 3.dp,
    val sliderTrackHeight: Dp = 8.dp,
    val sliderThumbSize: Dp = 24.dp,
    val spinnerStroke: Dp = 3.dp,
    val windowWidth: Dp = 800.dp,
    val windowHeight: Dp = 600.dp,
    val shotWindowWidth: Dp = 900.dp,
    val shotWindowHeight: Dp = 900.dp,
    /** Alias kept for call sites that used xxs as a tiny gap. */
    val xxs: Dp = 4.dp,
)

@Immutable
data class GlassRadiusTokens(
    val sm: Dp = 12.dp,
    val md: Dp = 20.dp,
    val lg: Dp = 28.dp,
    val pill: Dp = 999.dp,
)

@Immutable
data class GlassElevationTokens(
    val none: Dp = 0.dp,
    val soft: Dp = 4.dp,
    val medium: Dp = 10.dp,
    val floating: Dp = 16.dp,
)

@Immutable
data class GlassBlurTokens(
    val none: Dp = 0.dp,
    val soft: Dp = 12.dp,
    val medium: Dp = 24.dp,
    val strong: Dp = 40.dp,
)

@Immutable
data class GlassMotionTokens(
    val fastMs: Int = 160,
    val normalMs: Int = 240,
    val slowMs: Int = 360,
)

@Immutable
data class GlassTypeTokens(
    val display: TextUnit = 28.sp,
    val title: TextUnit = 20.sp,
    val titleMedium: TextUnit = 17.sp,
    val body: TextUnit = 15.sp,
    val bodyMedium: TextUnit = 14.sp,
    val label: TextUnit = 13.sp,
    val caption: TextUnit = 11.sp,
)

@Immutable
data class GlassOpacityTokens(
    val glass: Float = 0.14f,
    val glassElevated: Float = 0.22f,
    val glassMuted: Float = 0.08f,
    val border: Float = 0.14f,
    val specular: Float = 0.35f,
    val sheen: Float = 0.08f,
)

@Immutable
data class GlassTokens(
    val colors: GlassColorTokens,
    val spacing: GlassSpacingTokens = GlassSpacingTokens(),
    val radii: GlassRadiusTokens = GlassRadiusTokens(),
    val elevation: GlassElevationTokens = GlassElevationTokens(),
    val blur: GlassBlurTokens = GlassBlurTokens(),
    val motion: GlassMotionTokens = GlassMotionTokens(),
    val type: GlassTypeTokens = GlassTypeTokens(),
    val opacity: GlassOpacityTokens = GlassOpacityTokens(),
    val isDark: Boolean,
)

val LocalGlassTokens =
    staticCompositionLocalOf<GlassTokens> {
        error("GlassTokens not provided")
    }

fun darkGlassColors(): GlassColorTokens =
    GlassColorTokens(
        backdrop = Color(0xFF0B0B0D),
        backdropGlow = Color(0xFF1A1A1F),
        glassFill = Color(0x1FFFFFFF),
        glassFillElevated = Color(0x2AFFFFFF),
        glassFillMuted = Color(0x14FFFFFF),
        border = Color(0x28FFFFFF),
        specular = Color(0x59FFFFFF),
        innerShadow = Color(0x66000000),
        textPrimary = Color(0xFFF5F5F7),
        textSecondary = Color(0xFFB0B0B8),
        textTertiary = Color(0xFF7A7A82),
        textDisabled = Color(0xFF55555C),
        textInverse = Color(0xFF0B0B0D),
        iconPrimary = Color(0xFFF5F5F7),
        iconSecondary = Color(0xFFB0B0B8),
        iconTertiary = Color(0xFF7A7A82),
        ripple = Color(0x33FFFFFF),
        overlay = Color(0x99000000),
        success = Color(0xFFD0D0D4),
        danger = Color(0xFFE8E8EA),
        sliderTrack = Color(0x55FFFFFF),
        sliderActive = Color(0xFFF5F5F7),
        sliderThumb = Color(0xFFFFFFFF),
        tabIndicator = Color(0xFFF5F5F7),
        controlFill = Color(0x47FFFFFF),
        controlFillDisabled = Color(0x28FFFFFF),
        onControl = Color(0xFFF5F5F7),
        onControlDisabled = Color(0xFFB0B0B8),
        popupFill = Color(0xFF1E1E23),
        selectedFill = Color(0x38FFFFFF),
        transparent = Color.Transparent,
    )

fun lightGlassColors(): GlassColorTokens =
    GlassColorTokens(
        backdrop = Color(0xFFE8E8ED),
        backdropGlow = Color(0xFFF7F7FA),
        glassFill = Color(0xB3FFFFFF),
        glassFillElevated = Color(0xE6FFFFFF),
        glassFillMuted = Color(0x66FFFFFF),
        border = Color(0x33000000),
        specular = Color(0xCCFFFFFF),
        innerShadow = Color(0x14000000),
        textPrimary = Color(0xFF1C1C1E),
        textSecondary = Color(0xFF5C5C66),
        textTertiary = Color(0xFF8E8E96),
        textDisabled = Color(0xFFB0B0B8),
        textInverse = Color(0xFFF5F5F7),
        iconPrimary = Color(0xFF1C1C1E),
        iconSecondary = Color(0xFF5C5C66),
        iconTertiary = Color(0xFF8E8E96),
        ripple = Color(0x22000000),
        overlay = Color(0x66000000),
        success = Color(0xFF3A3A40),
        danger = Color(0xFF2C2C30),
        sliderTrack = Color(0x33000000),
        sliderActive = Color(0xFF3A3A40),
        sliderThumb = Color(0xFF1C1C1E),
        tabIndicator = Color(0xFF1C1C1E),
        controlFill = Color(0xFF2C2C30),
        controlFillDisabled = Color(0xFFD0D0D4),
        onControl = Color(0xFFF5F5F7),
        onControlDisabled = Color(0xFF5C5C66),
        popupFill = Color(0xFFF7F7FA),
        selectedFill = Color(0x1F000000),
        transparent = Color.Transparent,
    )

fun glassTokens(darkTheme: Boolean): GlassTokens =
    GlassTokens(
        colors = if (darkTheme) darkGlassColors() else lightGlassColors(),
        opacity =
            if (darkTheme) {
                GlassOpacityTokens(
                    glass = 0.14f,
                    glassElevated = 0.22f,
                    glassMuted = 0.08f,
                    border = 0.16f,
                    specular = 0.38f,
                    sheen = 0.10f,
                )
            } else {
                GlassOpacityTokens(
                    glass = 0.70f,
                    glassElevated = 0.88f,
                    glassMuted = 0.45f,
                    border = 0.12f,
                    specular = 0.80f,
                    sheen = 0.18f,
                )
            },
        isDark = darkTheme,
    )
