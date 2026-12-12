package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AgroLightColorScheme = lightColorScheme(
    primary = AgroGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = AgroMintSurface,
    onPrimaryContainer = AgroGreenDark,
    secondary = AgroAmberDark,
    onSecondary = Color.White,
    secondaryContainer = AgroPeachSurface,
    onSecondaryContainer = AgroAmberDark,
    tertiary = AgroRedFlash,
    background = AgroBackground,
    onBackground = AgroTextPrimary,
    surface = AgroCardWhite,
    onSurface = AgroTextPrimary,
    surfaceVariant = AgroInputFill,
    onSurfaceVariant = AgroTextSecondary,
    outline = AgroBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AgroLightColorScheme,
        typography = Typography,
        content = content
    )
}
