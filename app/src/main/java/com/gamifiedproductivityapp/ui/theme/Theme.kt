package com.gamifiedproductivityapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = Purple600,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = Blue600,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = Pink600,
    background = androidx.compose.ui.graphics.Color(0xFFFAF5FF),
    surface = androidx.compose.ui.graphics.Color.White,
)

@Composable
fun GamifiedproductivityappTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
