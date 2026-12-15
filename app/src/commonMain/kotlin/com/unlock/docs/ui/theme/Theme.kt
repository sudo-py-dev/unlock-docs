package com.unlock.docs.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Neutral Material3 bridge so existing M3 widgets stay on-token without purple/teal accents.
 * Primary is a soft grey interactive fill — not a brand color.
 */
private fun neutralDarkScheme(c: GlassColorTokens) =
    darkColorScheme(
        primary = c.glassFillElevated,
        onPrimary = c.textPrimary,
        primaryContainer = c.glassFill,
        onPrimaryContainer = c.textPrimary,
        secondary = c.glassFillMuted,
        onSecondary = c.textSecondary,
        secondaryContainer = c.glassFillMuted,
        onSecondaryContainer = c.textSecondary,
        tertiary = c.glassFillMuted,
        onTertiary = c.textTertiary,
        background = c.backdrop,
        onBackground = c.textPrimary,
        surface = c.backdropGlow,
        onSurface = c.textPrimary,
        surfaceVariant = c.glassFill,
        onSurfaceVariant = c.textSecondary,
        outline = c.border,
        outlineVariant = c.border.copy(alpha = c.border.alpha * 0.6f),
        error = c.danger,
        onError = c.textInverse,
        inverseSurface = c.textPrimary,
        inverseOnSurface = c.textInverse,
        scrim = c.overlay,
    )

private fun neutralLightScheme(c: GlassColorTokens) =
    lightColorScheme(
        primary = Color(0xFF3A3A40),
        onPrimary = c.textInverse,
        primaryContainer = c.glassFillElevated,
        onPrimaryContainer = c.textPrimary,
        secondary = Color(0xFF5C5C66),
        onSecondary = c.textInverse,
        secondaryContainer = c.glassFillMuted,
        onSecondaryContainer = c.textSecondary,
        tertiary = Color(0xFF8E8E96),
        onTertiary = c.textInverse,
        background = c.backdrop,
        onBackground = c.textPrimary,
        surface = c.backdropGlow,
        onSurface = c.textPrimary,
        surfaceVariant = c.glassFill,
        onSurfaceVariant = c.textSecondary,
        outline = c.border,
        outlineVariant = c.border.copy(alpha = c.border.alpha * 0.7f),
        error = c.danger,
        onError = c.textInverse,
        inverseSurface = c.textPrimary,
        inverseOnSurface = c.textInverse,
        scrim = c.overlay,
    )

private fun glassTypography(tokens: GlassTokens): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontSize = tokens.type.display),
        titleLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = tokens.type.title,
            ),
        titleMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = tokens.type.body,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = tokens.type.label,
            ),
        labelSmall =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = tokens.type.caption,
            ),
    )
}

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    val tokens = glassTokens(darkTheme)
    val colorScheme = if (darkTheme) neutralDarkScheme(tokens.colors) else neutralLightScheme(tokens.colors)

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = glassTypography(tokens),
            content = content,
        )
    }
}
