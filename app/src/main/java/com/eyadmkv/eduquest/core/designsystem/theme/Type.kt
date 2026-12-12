package com.eyadmkv.eduquest.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.eyadmkv.eduquest.R

/**
 * Two families, two jobs.
 *
 * Fraunces is a soft serif used only for display and large numerals: it gives EDUQUEST an
 * editorial, printed-study-guide voice instead of the geometric-sans look every quiz app has.
 * Inter carries interface text. Arabic switches the base family to IBM Plex Sans Arabic so
 * Arabic is set in a designed Arabic face rather than the platform's default fallback, and
 * the Latin serif is dropped for Arabic display roles where it would clash.
 */
object EduQuestFonts {

    val LatinText = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
    )

    val LatinDisplay = FontFamily(
        Font(R.font.fraunces_semibold, FontWeight.SemiBold),
        Font(R.font.fraunces_bold, FontWeight.Bold),
    )

    val ArabicText = FontFamily(
        Font(R.font.plex_arabic_regular, FontWeight.Normal),
        Font(R.font.plex_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.plex_arabic_bold, FontWeight.Bold),
    )
}

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Float,
    family: FontFamily,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.em,
    lineHeightStyle = TrimmedLineHeight,
)

/**
 * @param isArabic selects the Arabic-first families and relaxes tracking, because Arabic
 * letter-spacing looks broken beyond a hair of tracking.
 */
fun eduQuestTypography(isArabic: Boolean): Typography {
    val text = if (isArabic) EduQuestFonts.ArabicText else EduQuestFonts.LatinText
    val display = if (isArabic) EduQuestFonts.ArabicText else EduQuestFonts.LatinDisplay
    val track = if (isArabic) 0f else -0.01f
    val displayTrack = if (isArabic) 0f else -0.02f

    return Typography(
        displayLarge = style(44, 50, FontWeight.SemiBold, displayTrack, display),
        displayMedium = style(36, 42, FontWeight.SemiBold, displayTrack, display),
        displaySmall = style(30, 37, FontWeight.SemiBold, displayTrack, display),
        // Headlines are interface, not editorial: Inter keeps screens feeling like an app.
        // The serif is reserved for display roles (welcome, screen titles that carry voice,
        // score numerals) where it earns its place.
        headlineLarge = style(28, 35, FontWeight.SemiBold, track, text),
        headlineMedium = style(25, 32, FontWeight.SemiBold, track, text),
        headlineSmall = style(22, 29, FontWeight.SemiBold, track, text),
        titleLarge = style(20, 27, FontWeight.SemiBold, track, text),
        titleMedium = style(17, 24, FontWeight.SemiBold, 0f, text),
        titleSmall = style(15, 21, FontWeight.SemiBold, 0f, text),
        bodyLarge = style(16, 25, FontWeight.Normal, 0f, text),
        bodyMedium = style(14, 22, FontWeight.Normal, 0f, text),
        bodySmall = style(13, 19, FontWeight.Normal, 0f, text),
        labelLarge = style(14, 20, FontWeight.SemiBold, 0.005f, text),
        labelMedium = style(12, 17, FontWeight.SemiBold, 0.01f, text),
        labelSmall = style(11, 16, FontWeight.SemiBold, 0.02f, text),
    )
}

/** The numeric voice: Fraunces for scores, counts and streaks so numbers feel designed. */
fun numericStyle(sizeSp: Int, isArabic: Boolean, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = if (isArabic) EduQuestFonts.ArabicText else EduQuestFonts.LatinDisplay,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * 1.15f).sp,
    letterSpacing = if (isArabic) 0.em else (-0.02).em,
)
