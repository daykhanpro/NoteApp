package com.oraz.noteapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Violet = Color(0xFF7C4DFF)
val Pink = Color(0xFFFF6FB1)

private val LightPalette = listOf(
    Color(0xFFFFD9E6), Color(0xFFFFF0BF), Color(0xFFD5F5E0),
    Color(0xFFD9E8FF), Color(0xFFE8DBFF), Color(0xFFFFE0CC)
)
private val DarkPalette = listOf(
    Color(0xFF5C2B40), Color(0xFF5A4A1C), Color(0xFF1F4D35),
    Color(0xFF243F69), Color(0xFF40306A), Color(0xFF5E3A22)
)

val NoteColorCount = LightPalette.size

fun noteColor(i: Int, dark: Boolean): Color =
    (if (dark) DarkPalette else LightPalette)[i.coerceIn(0, NoteColorCount - 1)]

fun bgBrush(dark: Boolean): Brush = Brush.verticalGradient(
    if (dark) listOf(Color(0xFF15111F), Color(0xFF1B1428), Color(0xFF101620))
    else listOf(Color(0xFFF3EEFF), Color(0xFFFFF0F6), Color(0xFFEFF6FF))
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFFB79CFF), onSurface = Color(0xFFEDE9FF), surface = Color(0xFF1B1428)
    ) else lightColorScheme(
        primary = Violet, onSurface = Color(0xFF1F1B2E), surface = Color.White
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
