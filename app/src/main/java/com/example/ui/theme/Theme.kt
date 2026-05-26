package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VolkanBlue,
    secondary = VolkanDarkBlue,
    tertiary = VolkanOrange,
    background = VolkanBgNearBlack,
    surface = VolkanSurfaceNavy,
    onPrimary = Color(0xFF050B14),
    onSecondary = Color.White,
    onTertiary = Color(0xFF050B14),
    onBackground = VolkanTextCyan,
    onSurface = VolkanTextCyan
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
