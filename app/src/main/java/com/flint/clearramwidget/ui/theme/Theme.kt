package com.flint.clearramwidget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandCyan = Color(0xFF00B4FF)
val BrandGreen = Color(0xFF00E676)
val BrandAmber = Color(0xFFFFC107)
val DeepBackground = Color(0xFF0B1320)
val CardSurface = Color(0xFF132033)
val CardSurfaceVariant = Color(0xFF1B2C44)
val TextPrimary = Color(0xFFF4F9FF)
val TextSecondary = Color(0xFF9FB8CF)

private val DarkPalette = darkColorScheme(
    primary = BrandCyan,
    onPrimary = Color(0xFF041421),
    secondary = BrandGreen,
    onSecondary = Color(0xFF042112),
    background = DeepBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF2B4260)
)

@Composable
fun ClearRamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPalette,
        content = content
    )
}
