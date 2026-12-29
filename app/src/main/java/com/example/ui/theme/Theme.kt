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
import com.example.ui.glass.GlassLightState

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val background: Color,
    val cardFillTop: Color,
    val cardFillBottom: Color,
    val cardInnerGlow: Color,
    val borderHighlightBlue: Color,
    val borderHighlightGreen: Color,
    val borderSubtle: Color,
    val specularWhite: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentBlue: Color,
    val accentCyan: Color,
    val accentEmerald: Color,
    val dockFill: Color
)

private val DarkGlassTokens = GlassTokens(
    isDark = true,
    background = ObsidianBlack,
    cardFillTop = Color(0x281B2C47),
    cardFillBottom = Color(0x18090F1A),
    cardInnerGlow = Color(0x16FFFFFF),
    borderHighlightBlue = Color(0x8838BDF8),
    borderHighlightGreen = Color(0x7710B981),
    borderSubtle = Color(0x2BFFFFFF),
    specularWhite = Color(0x40FFFFFF),
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    accentBlue = SkyBlue,
    accentCyan = CyanGlow,
    accentEmerald = EmeraldGlow,
    dockFill = Color(0xCC0A111D)
)

private val LightGlassTokens = GlassTokens(
    isDark = false,
    background = LightCanvas,
    cardFillTop = Color(0xDFFFFFFF),
    cardFillBottom = Color(0xB8F1F7FD),
    cardInnerGlow = Color(0x88FFFFFF),
    borderHighlightBlue = Color(0x990284C7),
    borderHighlightGreen = Color(0x88059669),
    borderSubtle = Color(0x260F172A),
    specularWhite = Color(0x99FFFFFF),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    accentBlue = LightBluePrimary,
    accentCyan = Color(0xFF0891B2),
    accentEmerald = LightEmeraldAccent,
    dockFill = Color(0xE6FFFFFF)
)

private val ObsidianDarkScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0C2A45),
    onPrimaryContainer = CyanGlow,
    secondary = EmeraldGlow,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF0B3529),
    onSecondaryContainer = MintBright,
    tertiary = CyanGlow,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = DarkTextPrimary,
    surface = ObsidianCharcoal,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x1EFFFFFF),
    error = StatusMissed,
    onError = Color.White
)

private val PorcelainLightScheme = lightColorScheme(
    primary = LightBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F0FD),
    onPrimaryContainer = Color(0xFF063452),
    secondary = LightEmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE3ECF5),
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0x330F172A),
    outlineVariant = Color(0x1A0F172A),
    error = StatusMissed,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val LocalGlassTokens = staticCompositionLocalOf { DarkGlassTokens }
val LocalGlassLight = staticCompositionLocalOf { GlassLightState() }

@Composable
fun BetterEverydayTheme(
    darkTheme: Boolean = true,
    glassLight: GlassLightState = GlassLightState(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianDarkScheme else PorcelainLightScheme
    val glassTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens

    CompositionLocalProvider(
        LocalGlassTokens provides glassTokens,
        LocalGlassLight provides glassLight
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
