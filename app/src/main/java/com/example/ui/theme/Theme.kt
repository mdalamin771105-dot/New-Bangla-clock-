package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = HorologyGold,
    onPrimary = MidnightObsidian,
    primaryContainer = Color(0xFF332712),
    onPrimaryContainer = HorologyGoldLight,
    secondary = HorologyCopper,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3B2118),
    onSecondaryContainer = Color(0xFFFED7C3),
    tertiary = HorologyCyan,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = HorologyIvory,
    surface = MidnightSurface,
    onSurface = HorologyIvory,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = HorologyMuted,
    outline = MidnightBorder,
    outlineVariant = Color(0xFF1F2A40),
    error = HorologyRose,
    onError = MidnightObsidian,
)

private val LightColorScheme = lightColorScheme(
    primary = BronzePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5E6C8),
    onPrimaryContainer = Color(0xFF3B2507),
    secondary = BronzeSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1E0D2),
    onSecondaryContainer = Color(0xFF331B0B),
    tertiary = Color(0xFF0E7490),
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = HeritageInk,
    surface = AlabasterSurface,
    onSurface = HeritageInk,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = HeritageMuted,
    outline = AlabasterBorder,
    outlineVariant = Color(0xFFE6DFD0),
    error = Color(0xFFBE123C),
    onError = Color.White,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val cardBackground: Color,
    val cardBorder: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentGlow: Color,
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassTokens(
        isDark = true,
        cardBackground = MidnightSurface.copy(alpha = 0.78f),
        cardBorder = Color(0x33E8B86D),
        gradientStart = Color(0xFF0A0E17),
        gradientEnd = Color(0xFF141D32),
        accentGlow = Color(0x28E8B86D),
    )
}

@Composable
fun SmartClockTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glass = if (darkTheme) {
        GlassTokens(
            isDark = true,
            cardBackground = MidnightSurface.copy(alpha = 0.76f),
            cardBorder = Color(0x33E8B86D),
            gradientStart = Color(0xFF090D16),
            gradientEnd = Color(0xFF121B30),
            accentGlow = Color(0x26E8B86D),
        )
    } else {
        GlassTokens(
            isDark = false,
            cardBackground = AlabasterSurface.copy(alpha = 0.84f),
            cardBorder = Color(0x38946121),
            gradientStart = Color(0xFFF8F4EA),
            gradientEnd = Color(0xFFEBE4D4),
            accentGlow = Color(0x1E946121),
        )
    }

    CompositionLocalProvider(LocalGlassTokens provides glass) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
