package com.gudangnexus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Palet Twilight Cosmic Glass (terinspirasi UI Dusk / Cosmic Glassmorphism).
 * Tetap mempertahankan nama objek CyberColors agar seluruh referensi modul konsisten.
 */
object CyberColors {
    val ObsidianBg = Color(0xFF0E0B29)
    val DeepSurface = Color(0xFF17123E)
    val DeepVioletSurface = Color(0xFF1F1950)
    val GlassCard = Color(0x8C26205C)
    val GlassCardElevated = Color(0xB3312972)
    val BorderGlow = Color(0x40C4B5FD)
    val BorderSubtle = Color(0x28FFFFFF)

    // Aksen utama & semantik (mapped agar selaras dengan tema Cosmic Twilight)
    val NeonCyan = Color(0xFFB6A6FF)       // Soft Lavender Accent (primary action)
    val NeonCyanSoft = Color(0x339F8BFF)
    val NeonEmerald = Color(0xFF4ADE80)    // Mint Emerald (stok aman / masuk)
    val NeonEmeraldSoft = Color(0x294ADE80)
    val CyberAmber = Color(0xFFF9C89B)     // Warm Peach-Gold (opname / menipis)
    val CyberAmberSoft = Color(0x2EF9C89B)
    val CrimsonCoral = Color(0xFFFB7185)   // Soft Rose Coral (keluar / habis)
    val CrimsonCoralSoft = Color(0x29FB7185)
    val ElectricViolet = Color(0xFF8B5CF6) // Cosmic Violet
    val SkyMist = Color(0xFF7DD3FC)        // Soft Twilight Blue

    val TextPrimary = Color(0xFFF8F7FF)
    val TextSecondary = Color(0xFFC4BFE6)
    val TextMuted = Color(0xFF8F89B8)
}

private val TwilightDarkColorScheme = darkColorScheme(
    primary = CyberColors.NeonCyan,
    onPrimary = CyberColors.ObsidianBg,
    primaryContainer = CyberColors.NeonCyanSoft,
    onPrimaryContainer = CyberColors.TextPrimary,
    secondary = CyberColors.NeonEmerald,
    onSecondary = CyberColors.ObsidianBg,
    secondaryContainer = CyberColors.NeonEmeraldSoft,
    onSecondaryContainer = CyberColors.NeonEmerald,
    tertiary = CyberColors.CyberAmber,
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

private val TwilightTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = CyberColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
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
        letterSpacing = 0.4.sp,
        color = CyberColors.TextSecondary
    )
)

@Composable
fun GudangNexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TwilightDarkColorScheme,
        typography = TwilightTypography,
        content = content
    )
}
