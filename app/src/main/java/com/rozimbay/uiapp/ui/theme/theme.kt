package com.rozimbay.uiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = SurfaceCard,
    primaryContainer = VioletSoft,
    onPrimaryContainer = VioletDark,
    secondary = VioletDark,
    background = LavenderBgTop,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = DangerRed
)

@Composable
fun RozimbayUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}