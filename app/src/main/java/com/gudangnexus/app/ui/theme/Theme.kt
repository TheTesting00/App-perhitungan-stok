package com.gudangnexus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode(val label: String) {
    NORDIC_BLUSH("Nordic Blush"),
    TWILIGHT_DUSK("Twilight Dusk")
}

data class AppPalette(
    val isLight: Boolean,
    val obsidianBg: Color,
    val deepSurface: Color,
    val deepVioletSurface: Color,
    val glassCard: Color,
    val glassCardElevated: Color,
    val borderGlow: Color,
    val borderSubtle: Color,
    val neonCyan: Color,
    val neonCyanSoft: Color,
    val neonEmerald: Color,
    val neonEmeraldSoft: Color,
    val cyberAmber: Color,
    val cyberAmberSoft: Color,
    val crimsonCoral: Color,
    val crimsonCoralSoft: Color,
    val electricViolet: Color,
    val skyMist: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val NordicBlushPalette = AppPalette(
    isLight = true,
    obsidianBg = Color(0xFFFDF2ED),
    deepSurface = Color(0xFFFFFAF7),
    deepVioletSurface = Color(0xFFF9E5DC),
    glassCard = Color(0xFFFFFFFF),
    glassCardElevated = Color(0xFFFFFFFF),
    borderGlow = Color(0xFFEBD4CA),
    borderSubtle = Color(0xFFF1E2DC),
    neonCyan = Color(0xFF232F46),          // Deep Ink Navy (primary buttons & accents)
    neonCyanSoft = Color(0xFFE7EFF2),      // Soft Nordic Slate Mist
    neonEmerald = Color(0xFF3A8A7B),       // Sage Mint Emerald
    neonEmeraldSoft = Color(0xFFE1F2EE),
    cyberAmber = Color(0xFFE3826B),        // Warm Coral Peach
    cyberAmberSoft = Color(0xFFFCE7DF),
    crimsonCoral = Color(0xFFD65D68),      // Nordic Rose Coral
    crimsonCoralSoft = Color(0xFFFCE5E7),
    electricViolet = Color(0xFF7B9BA7),    // Dusty Slate Teal
    skyMist = Color(0xFF9BB6C1),
    textPrimary = Color(0xFF1F293D),
    textSecondary = Color(0xFF5A657A),
    textMuted = Color(0xFF8C96A8)
)

val TwilightDuskPalette = AppPalette(
    isLight = false,
    obsidianBg = Color(0xFF0E0B29),
    deepSurface = Color(0xFF17123E),
    deepVioletSurface = Color(0xFF1F1950),
    glassCard = Color(0x8C26205C),
    glassCardElevated = Color(0xB3312972),
    borderGlow = Color(0x40C4B5FD),
    borderSubtle = Color(0x28FFFFFF),
    neonCyan = Color(0xFFB6A6FF),
    neonCyanSoft = Color(0x339F8BFF),
    neonEmerald = Color(0xFF4ADE80),
    neonEmeraldSoft = Color(0x294ADE80),
    cyberAmber = Color(0xFFF9C89B),
    cyberAmberSoft = Color(0x2EF9C89B),
    crimsonCoral = Color(0xFFFB7185),
    crimsonCoralSoft = Color(0x29FB7185),
    electricViolet = Color(0xFF8B5CF6),
    skyMist = Color(0xFF7DD3FC),
    textPrimary = Color(0xFFF8F7FF),
    textSecondary = Color(0xFFC4BFE6),
    textMuted = Color(0xFF8F89B8)
)

val LocalAppPalette = staticCompositionLocalOf { NordicBlushPalette }

object CyberColors {
    val IsLight: Boolean @Composable @ReadOnlyComposable get() = LocalAppPalette.current.isLight
    val ObsidianBg: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.obsidianBg
    val DeepSurface: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.deepSurface
    val DeepVioletSurface: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.deepVioletSurface
    val GlassCard: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.glassCard
    val GlassCardElevated: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.glassCardElevated
    val BorderGlow: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.borderGlow
    val BorderSubtle: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.borderSubtle
    val NeonCyan: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.neonCyan
    val NeonCyanSoft: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.neonCyanSoft
    val NeonEmerald: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.neonEmerald
    val NeonEmeraldSoft: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.neonEmeraldSoft
    val CyberAmber: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.cyberAmber
    val CyberAmberSoft: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.cyberAmberSoft
    val CrimsonCoral: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.crimsonCoral
    val CrimsonCoralSoft: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.crimsonCoralSoft
    val ElectricViolet: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.electricViolet
    val SkyMist: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.skyMist
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.textSecondary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.textMuted
}

private fun buildTypography(palette: AppPalette) = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = palette.textPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = palette.textPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        color = palette.textSecondary
    )
)

@Composable
fun GudangNexusTheme(
    themeMode: AppThemeMode = AppThemeMode.NORDIC_BLUSH,
    content: @Composable () -> Unit
) {
    val palette = if (themeMode == AppThemeMode.NORDIC_BLUSH) {
        NordicBlushPalette
    } else {
        TwilightDuskPalette
    }
    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.neonCyan,
            onPrimary = palette.obsidianBg,
            primaryContainer = palette.neonCyanSoft,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.neonEmerald,
            onSecondary = Color.White,
            secondaryContainer = palette.neonEmeraldSoft,
            onSecondaryContainer = palette.neonEmerald,
            tertiary = palette.cyberAmber,
            background = palette.obsidianBg,
            onBackground = palette.textPrimary,
            surface = palette.deepSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.crimsonCoral,
            onError = Color.White,
            outline = palette.borderSubtle
        )
    } else {
        darkColorScheme(
            primary = palette.neonCyan,
            onPrimary = palette.obsidianBg,
            primaryContainer = palette.neonCyanSoft,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.neonEmerald,
            onSecondary = palette.obsidianBg,
            secondaryContainer = palette.neonEmeraldSoft,
            onSecondaryContainer = palette.neonEmerald,
            tertiary = palette.cyberAmber,
            background = palette.obsidianBg,
            onBackground = palette.textPrimary,
            surface = palette.deepSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.crimsonCoral,
            onError = Color.White,
            outline = palette.borderSubtle
        )
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(palette),
            content = content
        )
    }
}
