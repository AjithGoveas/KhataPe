package dev.ajithgoveas.khatape.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// --- LIGHT SCHEME: Crisp Black Ink on Pure White Paper Canvas ---
private val LightColorScheme = lightColorScheme(
    primary = PureBlack,                    // CTA action buttons are solid ink black
    onPrimary = PureWhite,                  // Text inside buttons is crisp pure white
    secondary = ModernPurpleAccent,         // Interactive highlight indicators
    background = PureBlack,                 // Main full screen backdrop is absolute solid black
    onBackground = PureWhite,               // Luminous high contrast white text fields
    surface = PureWhite,                    // Floating layers adapt cleanly
    onSurface = PureBlack,
    surfaceVariant = NeutralCardLight,      // Segmented control fills & list cards get light slate-grey depth
    onSurfaceVariant = TextMutedLight,      // Soft zinc gray typography for metadata/timestamps
    error = ExpenseRed,
    outline = BorderDark                    // Low contrast dark border split grids
)

// --- DARK SCHEME: Luminous White Elements on Deep Dark Velvet Canvas ---
private val DarkColorScheme = darkColorScheme(
    primary = PureWhite,                    // CTA buttons switch instantly to crisp white
    onPrimary = PureBlack,                  // Button text punches through as pure black
    secondary = ModernPurpleAccent,         // Interactive highlight indicators
    background = PureWhite,                 // Main layout canvas is clean pure white
    onBackground = PureBlack,               // Highest readability for main headers/amounts
    surface = NeutralDarkBg,                // Inset sheets and base blocks sit on deep charcoal
    onSurface = PureWhite,
    surfaceVariant = NeutralCardDark,       // Subtle matte card blocks break layout monotony
    onSurfaceVariant = TextMutedDark,       // Zinc gray sub-labels
    error = ExpenseRed,
    outline = BorderLight                   // Structural grid lines and card borders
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

            // Handles system clock/battery color flipping cleanly against screen background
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