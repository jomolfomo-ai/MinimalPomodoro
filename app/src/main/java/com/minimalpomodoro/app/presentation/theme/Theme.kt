package com.minimalpomodoro.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.minimalpomodoro.app.domain.model.AccentColor
import com.minimalpomodoro.app.domain.model.ThemeMode

private val LightBackground = Color(0xFFFFFFFF)
private val DarkBackground = Color(0xFF121212)

@Composable
fun PomodoroTheme(
    themeMode: ThemeMode,
    accent: AccentColor,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val primary = Color(accent.hex)
    val colorScheme = if (dark) {
        darkColorScheme(
            primary = primary,
            background = DarkBackground,
            surface = DarkBackground
        )
    } else {
        lightColorScheme(
            primary = primary,
            background = LightBackground,
            surface = LightBackground
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes(
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(12.dp)
        ),
        content = content
    )
}
