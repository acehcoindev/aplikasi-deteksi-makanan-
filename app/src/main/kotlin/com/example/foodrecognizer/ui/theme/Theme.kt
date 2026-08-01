package com.example.foodrecognizer.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LightColorScheme = lightColorScheme(
    primary = Emerald500,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald700,
    secondary = Sky500,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = Sky50,
    tertiary = Amber500,
    background = Neutral50,
    onBackground = Neutral900,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = Neutral900
)

@Composable
fun FoodRecognizerTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Emerald500.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
