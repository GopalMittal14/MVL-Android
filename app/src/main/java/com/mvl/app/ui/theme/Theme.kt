package com.mvl.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val YellowPrimary = Color(0xFFFFC107)
val YellowDark = Color(0xFFFFB300)
val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF5F5F5)
val MediumGray = Color(0xFF9E9E9E)
val DividerColor = Color(0xFFE0E0E0)
val TextPrimary = Color(0xFF000000)
val TextSecondary = Color(0xFF757575)
val BlueBorder = Color(0xFF64B5F6)

private val LightColorScheme = lightColorScheme(
    primary = YellowPrimary,
    onPrimary = Black,
    secondary = YellowDark,
    onSecondary = Black,
    background = White,
    onBackground = TextPrimary,
    surface = White,
    onSurface = TextPrimary,
)

@Composable
fun MVLTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
