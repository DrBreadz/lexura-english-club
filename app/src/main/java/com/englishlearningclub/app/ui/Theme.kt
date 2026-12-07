package com.englishlearningclub.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Green = Color(0xFF58CC02)
val GreenDark = Color(0xFF58A700)
val Blue = Color(0xFF1CB0F6)
val Orange = Color(0xFFFF9600)
val Red = Color(0xFFFF4B4B)
val Gray = Color(0xFFE5E5E5)
val GrayDark = Color(0xFFAFAFAF)
val LightGreen = Color(0xFFD7FFB8)
val LightRed = Color(0xFFFFDFE0)
val Ink = Color(0xFF3C3C3C)

@Composable
fun ElcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, secondary = Blue,
            background = Color.White, surface = Color.White, onSurface = Ink
        ),
        content = content
    )
}
