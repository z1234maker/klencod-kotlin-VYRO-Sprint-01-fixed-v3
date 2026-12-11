package com.vyro.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** Brand colors from the VYRO identity sheet. */
object VyroColors {
    val Black = Color(0xFF0A0A0A)      // Deep Black
    val White = Color(0xFFFFFFFF)      // Pure White
    val Graphite = Color(0xFF4A4A4A)   // Graphite
    val Silver = Color(0xFFD1D1D6)     // Silver
    val Surface = Color(0xFF141414)
    val Border = Color(0xFF2A2A2A)
}

// Brand font is "Montserrat (Customized)". To use it, add montserrat_*.ttf to res/font
// and replace this with FontFamily(Font(R.font.montserrat_bold, FontWeight.Bold), ...).
val VyroFont: FontFamily = FontFamily.SansSerif

@Composable
fun VyroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = VyroColors.White,
            onPrimary = VyroColors.Black,
            secondary = VyroColors.Silver,
            onSecondary = VyroColors.Black,
            background = VyroColors.Black,
            onBackground = VyroColors.White,
            surface = VyroColors.Surface,
            onSurface = VyroColors.White,
            surfaceVariant = VyroColors.Surface,
            onSurfaceVariant = VyroColors.Silver,
            outline = VyroColors.Graphite,
            error = Color(0xFFFF8A80)
        ),
        content = content
    )
}
