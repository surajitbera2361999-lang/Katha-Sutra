package com.kathasutra.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0B1F5C)
val NavyLight = Color(0xFF1A3A8F)
val Gold = Color(0xFFF5B301)
val Cream = Color(0xFFFFF8EA)

@Composable
fun KathaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy, onPrimary = Color.White,
            secondary = Gold, onSecondary = Color.Black,
            background = Cream, surface = Color.White
        ),
        content = content
    )
}
