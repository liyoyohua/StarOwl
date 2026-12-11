package com.starowl.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CreamBg = Color(0xFFFFFDF7)
val CardWhite = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFF0E8D8)
val StarGold = Color(0xFFFFB800)
val StarGoldDark = Color(0xFFD99200)
val StarGoldSoft = Color(0xFFFFF4D6)
val MintGreen = Color(0xFF4CAF50)
val MintGreenSoft = Color(0xFFE8F7E9)
val SkyBlue = Color(0xFF38BDF8)
val SkyBlueSoft = Color(0xFFE6F6FE)
val CoralSoft = Color(0xFFFF7A59)
val CoralBg = Color(0xFFFFEFEA)
val TextPrimary = Color(0xFF2D2A26)
val TextSecondary = Color(0xFF7A7267)

private val StarOwlColorScheme = lightColorScheme(
    primary = StarGold,
    onPrimary = Color.White,
    primaryContainer = StarGoldSoft,
    onPrimaryContainer = TextPrimary,
    secondary = MintGreen,
    onSecondary = Color.White,
    secondaryContainer = MintGreenSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = SkyBlue,
    background = CreamBg,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF7F2E7),
    onSurfaceVariant = TextSecondary,
    error = CoralSoft
)

@Composable
fun StarOwlTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StarOwlColorScheme,
        content = content
    )
}
