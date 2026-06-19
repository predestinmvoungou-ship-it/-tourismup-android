package com.tourismup.rca.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Palette TourismUp RCA
val PrimaryGreen = Color(0xFF1A5F2A)
val PrimaryGreenLight = Color(0xFF2D8A4E)
val SecondaryGold = Color(0xFFD4A017)
val AccentTerracotta = Color(0xFFC75B39)
val DarkBackground = Color(0xFF1A1A2E)
val LightBackground = Color(0xFFF5F5F0)
val SurfaceLight = Color(0xFFFFFFFF)
val ErrorRed = Color(0xFFB00020)

private val LightColors = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = PrimaryGreenLight,
    onPrimaryContainer = Color.White,
    secondary = SecondaryGold,
    onSecondary = DarkBackground,
    secondaryContainer = SecondaryGold.copy(alpha = 0.2f),
    onSecondaryContainer = DarkBackground,
    tertiary = AccentTerracotta,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = DarkBackground,
    surface = SurfaceLight,
    onSurface = DarkBackground,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = PrimaryGreenLight,
    onPrimary = Color.White,
    secondary = SecondaryGold,
    onSecondary = DarkBackground,
    tertiary = AccentTerracotta,
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkBackground.copy(alpha = 0.8f),
    onSurface = Color.White
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun TourismUpTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
