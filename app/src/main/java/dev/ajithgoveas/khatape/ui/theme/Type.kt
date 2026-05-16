package dev.ajithgoveas.khatape.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.R

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val UrbanistFontFamily = FontFamily(
    Font(googleFont = GoogleFont("Urbanist"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Urbanist"), fontProvider = provider, weight = FontWeight.Medium),
    Font(
        googleFont = GoogleFont("Urbanist"),
        fontProvider = provider,
        weight = FontWeight.SemiBold
    ),
    Font(googleFont = GoogleFont("Urbanist"), fontProvider = provider, weight = FontWeight.Bold),
    Font(
        googleFont = GoogleFont("Urbanist"),
        fontProvider = provider,
        weight = FontWeight.Black
    ) // Upgraded ExtraBold to Black for maximum impact
)

val baseline = Typography()

val AppTypography = Typography(
    // MASSIVE NUMBERS (Balances) - Tightly tracked
    displayLarge = baseline.displayLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 48.sp,
        letterSpacing = (-1.5).sp
    ),
    displayMedium = baseline.displayMedium.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        letterSpacing = (-1).sp
    ),
    displaySmall = baseline.displaySmall.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp
    ),

    // HEADERS (Screen Titles)
    headlineMedium = baseline.headlineMedium.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    ),

    // LIST ITEMS (Transaction Names, Friends)
    titleLarge = baseline.titleLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 20.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = baseline.titleMedium.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),

    // BODY TEXT
    bodyLarge = baseline.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyMedium = baseline.bodyMedium.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),

    // LABELS (Tags, Small Caps, Dates) - Widely tracked
    labelLarge = baseline.labelLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 0.5.sp
    ),
    labelMedium = baseline.labelMedium.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = baseline.labelSmall.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.5.sp
    ),
)

// Reusable custom style specifically for large currency inputs/displays
val CurrencyStyle = TextStyle(
    fontFamily = UrbanistFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 40.sp,
    letterSpacing = (-1.5).sp
)