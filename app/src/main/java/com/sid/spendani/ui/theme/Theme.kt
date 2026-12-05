package com.sid.spendani.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

/** Neon Red + Black palette. Green is kept only to mean "income / on track". */
object NeonColors {
    val Bg = Color(0xFF000000)
    val BgTop = Color(0xFF1C050B)
    val Surface = Color(0xFF0E0E11)
    val SurfaceHigh = Color(0xFF1A1A1F)
    val Red = Color(0xFFFF1F3D)
    val RedSoft = Color(0xFFFF6B7F)
    val RedDeep = Color(0xFF8A0F25)
    val Income = Color(0xFF39FF88)
    val Expense = Color(0xFFFF5A6E)
    val Amber = Color(0xFFFFC857)
    val TextPrimary = Color(0xFFF4F4F7)
    val TextMuted = Color(0xFFA3A3AE)
}

private val NeonScheme = darkColorScheme(
    primary = NeonColors.Red,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4A0A16),
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = NeonColors.RedSoft,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF3A0A14),
    onSecondaryContainer = Color(0xFFFFDADF),
    tertiary = NeonColors.Expense,
    background = NeonColors.Bg,
    onBackground = NeonColors.TextPrimary,
    surface = NeonColors.Surface,
    onSurface = NeonColors.TextPrimary,
    surfaceVariant = NeonColors.SurfaceHigh,
    onSurfaceVariant = NeonColors.TextMuted,
    surfaceContainer = NeonColors.Surface,
    surfaceContainerHigh = NeonColors.SurfaceHigh,
    outline = Color(0xFF4A3037),
    outlineVariant = Color(0xFF2A1B20),
    error = NeonColors.Expense,
    onError = Color.Black,
)

private val NeonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SpendAniTheme(content: @Composable () -> Unit) {
    val bengali = LocalConfiguration.current.locales[0].language == "bn"
    MaterialTheme(
        colorScheme = NeonScheme,
        shapes = NeonShapes,
        typography = spendAniTypography(bengali),
        content = content,
    )
}
