package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// -----------------------------------------------------------------------------
// Build Kenya Brand Palette (Light Theme Only — No Dynamic Color)
// -----------------------------------------------------------------------------
object BuildKenyaColors {
    val Green = Color(0xFF15692B)           // Primary buttons, top bar accents, active nav
    val GreenDark = Color(0xFF0E4B1E)       // Pressed / deep accent bands
    val GreenSoft = Color(0xFFE8F3EB)       // Subtle green tint container
    val Red = Color(0xFFAB0C13)             // Prices, bulk discount badges, sale highlights
    val RedSoft = Color(0xFFFBEAEC)         // Subtle red tint container
    val Yellow = Color(0xFFF6C417)          // Hard-hat highlight accent ONLY (never text on white)
    val YellowSoft = Color(0xFFFFF8DC)      // Warm alert/banner surface paired with dark text
    val Black = Color(0xFF111111)           // Body text, headings on light surfaces
    val TextMuted = Color(0xFF4F5450)       // Secondary readable copy (high contrast on white/grey)
    val TextSubtle = Color(0xFF6B706C)      // Captions, hints, metadata
    val LightGrey = Color(0xFFF4F4F4)       // Screen backgrounds
    val Border = Color(0xFFE0E2E0)          // Sharp hairline borders & dividers
    val White = Color(0xFFFFFFFF)           // Cards, top bar, logo backing
    val WhatsAppGreen = Color(0xFF1F8E47)   // Distinct accessible WhatsApp action button
    val WarningAmber = Color(0xFF8A5A00)    // Dark high-contrast amber text for low stock
    val InStockBg = Color(0xFFE6F4EA)
    val LowStockBg = Color(0xFFFFF3CD)
    val OutOfStockBg = Color(0xFFFCE8E6)
}

// -----------------------------------------------------------------------------
// Bundled Local Google Fonts (Titan One for headings, Nunito for body/prices/forms)
// -----------------------------------------------------------------------------
val TitanOneFontFamily = FontFamily(
    Font(R.font.titan_one, FontWeight.Normal)
)

val NunitoFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
    Font(R.font.nunito, FontWeight.ExtraBold)
)

private val BuildKenyaLightColorScheme = lightColorScheme(
    primary = BuildKenyaColors.Green,
    onPrimary = BuildKenyaColors.White,
    primaryContainer = BuildKenyaColors.GreenSoft,
    onPrimaryContainer = BuildKenyaColors.GreenDark,
    secondary = BuildKenyaColors.Red,
    onSecondary = BuildKenyaColors.White,
    secondaryContainer = BuildKenyaColors.RedSoft,
    onSecondaryContainer = BuildKenyaColors.Red,
    tertiary = BuildKenyaColors.Yellow,
    onTertiary = BuildKenyaColors.Black,
    tertiaryContainer = BuildKenyaColors.YellowSoft,
    onTertiaryContainer = BuildKenyaColors.Black,
    background = BuildKenyaColors.LightGrey,
    onBackground = BuildKenyaColors.Black,
    surface = BuildKenyaColors.White,
    onSurface = BuildKenyaColors.Black,
    surfaceVariant = BuildKenyaColors.LightGrey,
    onSurfaceVariant = BuildKenyaColors.TextMuted,
    outline = BuildKenyaColors.Border,
    outlineVariant = BuildKenyaColors.Border,
    error = BuildKenyaColors.Red,
    onError = BuildKenyaColors.White,
    errorContainer = BuildKenyaColors.RedSoft,
    onErrorContainer = BuildKenyaColors.Red
)

val BuildKenyaTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = TitanOneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
        color = BuildKenyaColors.Black
    ),
    headlineLarge = TextStyle(
        fontFamily = TitanOneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.sp,
        color = BuildKenyaColors.Black
    ),
    headlineMedium = TextStyle(
        fontFamily = TitanOneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp,
        color = BuildKenyaColors.Black
    ),
    headlineSmall = TextStyle(
        fontFamily = TitanOneFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
        color = BuildKenyaColors.Black
    ),
    titleLarge = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = BuildKenyaColors.Black
    ),
    titleMedium = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = BuildKenyaColors.Black
    ),
    titleSmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = BuildKenyaColors.Black
    ),
    bodyLarge = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = BuildKenyaColors.Black
    ),
    bodyMedium = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = BuildKenyaColors.Black
    ),
    bodySmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = BuildKenyaColors.TextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

// Sharp, architectural corners fitting a construction materials depot
val BuildKenyaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

/**
 * Single centralized theme for Build Kenya.
 * Strictly light theme only, with no dynamic color, preserving brand consistency.
 */
@Composable
fun BuildKenyaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BuildKenyaLightColorScheme,
        typography = BuildKenyaTypography,
        shapes = BuildKenyaShapes,
        content = content
    )
}
