package com.kathasutra.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0B1F5C)
val NavyLight = Color(0xFF1A3A8F)
val Gold = Color(0xFFF5B301)
val Cream = Color(0xFFFFF8EA)
val Ink = Color(0xFF07091A)
val Panel = Color(0xFF141A38)
val Paper = Color(0xFFF3EAD7)
val PaperInk = Color(0xFF2B2118)

@Composable
fun KathaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold, onPrimary = Color.Black,
            secondary = Gold, onSecondary = Color.Black,
            background = Ink, surface = Panel,
            onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}
