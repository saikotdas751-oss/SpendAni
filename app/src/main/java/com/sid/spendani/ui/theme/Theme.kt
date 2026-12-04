package com.sid.spendani.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object NeonColors {
    val Bg = Color(0xFF0A0A12)
    val BgTop = Color(0xFF16112E)
    val Surface = Color(0xFF14141F)
    val SurfaceHigh = Color(0xFF1D1D2E)
    val Green = Color(0xFF39FF88)
    val Purple = Color(0xFFB06CFF)
    val Pink = Color(0xFFFF5C8A)
    val Amber = Color(0xFFFFC857)
    val TextPrimary = Color(0xFFEDEDF7)
    val TextMuted = Color(0xFF9A9AB5)
}

private val NeonScheme = darkColorScheme(
    primary = NeonColors.Green,
    onPrimary = Color(0xFF00210F),
    primaryContainer = Color(0xFF0F3D24),
    onPrimaryContainer = NeonColors.Green,
    secondary = NeonColors.Purple,
    onSecondary = Color(0xFF1E0038),
    secondaryContainer = Color(0xFF2E1B4D),
    onSecondaryContainer = Color(0xFFE6D3FF),
    tertiary = NeonColors.Pink,
    background = NeonColors.Bg,
    onBackground = NeonColors.TextPrimary,
    surface = NeonColors.Surface,
    onSurface = NeonColors.TextPrimary,
    surfaceVariant = NeonColors.SurfaceHigh,
    onSurfaceVariant = NeonColors.TextMuted,
    surfaceContainer = NeonColors.Surface,
    surfaceContainerHigh = NeonColors.SurfaceHigh,
    outline = Color(0xFF3A3A55),
    outlineVariant = Color(0xFF2A2A40),
    error = NeonColors.Pink,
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
    MaterialTheme(colorScheme = NeonScheme, shapes = NeonShapes, content = content)
}
