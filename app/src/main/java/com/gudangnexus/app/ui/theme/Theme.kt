package com.gudangnexus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object CyberColors {
    val ObsidianBg = Color(0xFF070B14)
    val DeepSurface = Color(0xFF0D1424)
    val GlassCard = Color(0xCC121C30)
    val GlassCardElevated = Color(0xE616233B)
    val BorderGlow = Color(0x3300E5FF)
    val BorderSubtle = Color(0x2694A3B8)

    val NeonCyan = Color(0xFF00E5FF)
    val NeonCyanSoft = Color(0x2600E5FF)
    val NeonEmerald = Color(0xFF00E676)
    val NeonEmeraldSoft = Color(0x2600E676)
    val CyberAmber = Color(0xFFFFB300)
    val CyberAmberSoft = Color(0x26FFB300)
    val CrimsonCoral = Color(0xFFFF4D6D)
    val CrimsonCoralSoft = Color(0x26FF4D6D)
    val ElectricViolet = Color(0xFF8B5CF6)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberColors.NeonCyan,
    onPrimary = CyberColors.ObsidianBg,
    primaryContainer = CyberColors.NeonCyanSoft,
    onPrimaryContainer = CyberColors.NeonCyan,
    secondary = CyberColors.NeonEmerald,
    onSecondary = CyberColors.ObsidianBg,
    secondaryContainer = CyberColors.NeonEmeraldSoft,
    onSecondaryContainer = CyberColors.NeonEmerald,
    tertiary = CyberColors.ElectricViolet,
    background = CyberColors.ObsidianBg,
    onBackground = CyberColors.TextPrimary,
    surface = CyberColors.DeepSurface,
    onSurface = CyberColors.TextPrimary,
    surfaceVariant = CyberColors.GlassCard,
    onSurfaceVariant = CyberColors.TextSecondary,
    error = CyberColors.CrimsonCoral,
    onError = Color.White,
    outline = CyberColors.BorderSubtle
)

private val CyberTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        color = CyberColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = CyberColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = CyberColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = CyberColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = CyberColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = CyberColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = CyberColors.TextSecondary
    )
)

@Composable
fun GudangNexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = CyberTypography,
        content = content
    )
}
