package dev.ajithgoveas.khatape.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBrand,
    onPrimary = Color.White,
    secondary = PrimaryBrandVariant,
    background = AppLightBackground,
    surface = SurfaceDark,
    onBackground = TextHighLight,
    onSurface = TextHighDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextMediumDark,
    error = ExpenseRed,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBrand,
    onPrimary = Color.White,
    secondary = PrimaryBrandVariant,
    background = AppDarkBackground,
    surface = SurfaceLight,
    onBackground = TextHighDark,
    onSurface = TextHighLight,
    surfaceVariant = SoftGreyContainer,
    onSurfaceVariant = TextMediumLight,
    error = ExpenseRed,
    outline = OutlineLight
)

@Composable
fun KhataPeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)

            // Ensures status bar icons (clock, battery) are white on dark backgrounds and black on light backgrounds
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}