package dev.ajithgoveas.khatape.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBrand,
    onPrimary = Color.White,
    secondary = PrimaryBrandVariant,
    background = BackgroundDark,
    surface = SurfaceDark,
    onBackground = TextHighDark,
    onSurface = TextHighDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextLowDark,
    error = ExpenseRed,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBrand,
    onPrimary = Color.White,
    secondary = PrimaryBrandVariant,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = TextHighLight,
    onSurface = TextHighLight,
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = TextLowLight,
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
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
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