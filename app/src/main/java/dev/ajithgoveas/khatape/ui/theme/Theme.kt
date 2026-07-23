package dev.ajithgoveas.khatape.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// --- LIGHT SCHEME: Electric Indigo + Crisp Monochrome on Warm Floral Paper ---
private val LightColorScheme = lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = PureWhite,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = AshGray,
    onSecondary = PureWhite,
    secondaryContainer = SnowWhite,
    onSecondaryContainer = KhataBlack,
    tertiary = IncomeGreen,
    onTertiary = PureWhite,
    tertiaryContainer = IncomeGreenContainer,
    onTertiaryContainer = IncomeGreen,
    error = ExpenseRed,
    onError = PureWhite,
    errorContainer = ExpenseRedContainer,
    onErrorContainer = ExpenseRed,
    background = FloralWhite,
    onBackground = KhataBlack,
    surface = PureWhite,
    onSurface = KhataBlack,
    surfaceVariant = CloudGray,
    onSurfaceVariant = AshGray,
    surfaceTint = ElectricIndigo,
    inverseSurface = CharcoalBlack,
    inverseOnSurface = PureWhite,
    inversePrimary = IndigoLight,
    outline = SilverMist,
    outlineVariant = CloudGray,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SnowWhite,
    surfaceContainer = SnowWhite,
    surfaceContainerHigh = CloudGray,
    surfaceContainerHighest = SilverMist,
    scrim = KhataBlack
)

// --- DARK SCHEME: Indigo Light + Absolute Monochrome Velvet Canvas ---
private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = KhataBlack,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = DoveGray,
    onSecondary = KhataBlack,
    secondaryContainer = CharcoalBlack,
    onSecondaryContainer = PureWhite,
    tertiary = IncomeGreenBright,
    onTertiary = KhataBlack,
    tertiaryContainer = IncomeGreenContainerDark,
    onTertiaryContainer = IncomeGreenBright,
    error = ExpenseRedBright,
    onError = KhataBlack,
    errorContainer = ExpenseRedContainerDark,
    onErrorContainer = ExpenseRedBright,
    background = KhataBlack,
    onBackground = PureWhite,
    surface = CarbonBlack,
    onSurface = PureWhite,
    surfaceVariant = CharcoalBlack,
    onSurfaceVariant = DoveGray,
    surfaceTint = IndigoLight,
    inverseSurface = PureWhite,
    inverseOnSurface = KhataBlack,
    inversePrimary = ElectricIndigo,
    outline = SlateGray,
    outlineVariant = OnyxGray,
    surfaceContainerLowest = KhataBlack,
    surfaceContainerLow = CarbonBlack,
    surfaceContainer = CharcoalBlack,
    surfaceContainerHigh = OnyxGray,
    surfaceContainerHighest = SlateGray,
    scrim = KhataBlack
)

// --- CUSTOM SEMANTIC COLOR ARCHITECTURE ---
data class KhataSemanticColors(
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val warning: Color,
    val info: Color,
    val headerSurface: Color,
    val onHeaderSurface: Color,
    val pastelIceSky: Color = PastelIceSky,
    val pastelIceSkyText: Color = PastelIceSkyText,
    val pastelLavender: Color = PastelLavender,
    val pastelLavenderText: Color = PastelLavenderText,
    val pastelBlushRose: Color = PastelBlushRose,
    val pastelBlushRoseText: Color = PastelBlushRoseText,
    val pastelMatchaSage: Color = PastelMatchaSage,
    val pastelMatchaSageText: Color = PastelMatchaSageText,
    val borderSubtle: Color = BorderSubtle,
    val carbonSurface: Color = CarbonSurface
)

val LightSemanticColors = KhataSemanticColors(
    income = IncomeGreen,
    incomeContainer = IncomeGreenContainer,
    onIncomeContainer = IncomeGreen,
    expense = ExpenseRed,
    expenseContainer = ExpenseRedContainer,
    onExpenseContainer = ExpenseRed,
    warning = WarningAmber,
    info = InfoBlue,
    headerSurface = KhataBlack,
    onHeaderSurface = PureWhite
)

val DarkSemanticColors = KhataSemanticColors(
    income = IncomeGreenBright,
    incomeContainer = IncomeGreenContainerDark,
    onIncomeContainer = IncomeGreenBright,
    expense = ExpenseRedBright,
    expenseContainer = ExpenseRedContainerDark,
    onExpenseContainer = ExpenseRedBright,
    warning = WarningAmber,
    info = InfoBlue,
    headerSurface = PureWhite,
    onHeaderSurface = KhataBlack
)

val LocalKhataColors = staticCompositionLocalOf { LightSemanticColors }

@Composable
fun KhataPeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)

            // Status bars and navigation bars follow the inversion design spec
            controller.isAppearanceLightStatusBars = darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val windowSizeClass = calculateWindowSizeClass()

    CompositionLocalProvider(
        LocalKhataColors provides semanticColors,
        LocalWindowSizeClass provides windowSizeClass
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = KhataShapes,
            content = content
        )
    }
}