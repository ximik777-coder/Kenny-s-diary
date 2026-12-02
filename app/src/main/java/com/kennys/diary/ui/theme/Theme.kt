package com.kennys.diary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KennysColors = darkColorScheme(
    primary = OrangeKenny,
    onPrimary = Color.White,
    secondary = HoodBrown,
    onSecondary = Color.White,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = HoodBrown,
    error = RedHigh,
    onError = Color.White
)

@Composable
fun KennysDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KennysColors,
        typography = AppTypography,
        content = content
    )
}
