package com.eyadmkv.eduquest.core.designsystem.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.text.NumberFormat
import java.util.Locale

/**
 * Extra semantic colours. Screens read these through [EduQuestTheme.colors] rather than
 * reaching for raw palette constants, so a future palette change stays in one file.
 */
val LocalEduQuestColors = compositionLocalOf { LightExtraColors }

/** True when the current UI language is Arabic. Used for typography and directional detail. */
val LocalIsArabic = compositionLocalOf { false }

/** False when the system asks for animations to be removed. */
val LocalMotionEnabled = compositionLocalOf { true }

/** Locale-aware integer formatting so Arabic screens show Arabic-Indic digits. */
val LocalNumberFormat = compositionLocalOf<NumberFormat> { NumberFormat.getIntegerInstance(Locale.ENGLISH) }

/** True when the screen is Arabic, so every printed number uses Arabic-Indic digits. */
val LocalArabicDigits = compositionLocalOf { false }

@Immutable
data class EduQuestThemeTokens(
    val colors: EduQuestExtraColors,
    val isArabic: Boolean,
    val motionEnabled: Boolean,
)

@Composable
fun EduQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]
    val isArabic = locale.language == "ar"

    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> EduQuestDarkScheme
        else -> EduQuestLightScheme
    }

    // Dynamic colour is a courtesy, not the identity: the ink/marigold pair stays on the
    // surfaces that carry learning state (feedback, progress, subject accents).
    val extras = if (darkTheme) DarkExtraColors else LightExtraColors
    val typography = remember(isArabic) { eduQuestTypography(isArabic) }
    val motionEnabled = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val numberFormat = remember(locale) { NumberFormat.getIntegerInstance(locale) }

    CompositionLocalProvider(
        LocalEduQuestColors provides extras,
        LocalIsArabic provides isArabic,
        LocalMotionEnabled provides motionEnabled,
        LocalNumberFormat provides numberFormat,
        LocalArabicDigits provides com.eyadmkv.eduquest.core.localization.Digits.usesArabicIndicDigits(
            locale.toLanguageTag(),
        ),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = EduQuestShapes,
            content = content,
        )
    }
}

/** Accessor object so screens write `EduQuestTheme.colors.success`. */
object EduQuestTheme {
    val colors: EduQuestExtraColors
        @Composable get() = LocalEduQuestColors.current

    val isArabic: Boolean
        @Composable get() = LocalIsArabic.current

    val motionEnabled: Boolean
        @Composable get() = LocalMotionEnabled.current

    /**
     * Border colour for a card. On a tinted container the plain hairline disappears, so the
     * border leans on the container's own outline instead.
     */
    @Composable
    fun hairlineFor(container: androidx.compose.ui.graphics.Color): androidx.compose.ui.graphics.Color {
        val base = colors.hairline
        return if (container == androidx.compose.material3.MaterialTheme.colorScheme.surface) {
            base
        } else {
            base.copy(alpha = 0.6f)
        }
    }

    /**
     * Formats a percentage so the sign sits after the digits in both directions.
     *
     * Arabic-Indic digits are bidi class AN and the percent sign is ET, which does not join them,
     * so in a right-to-left paragraph the sign is placed to the left of the number and the value
     * reads as "%62". An LTR isolate around the number keeps the sign where it belongs.
     */
    @Composable
    fun percent(value: Int): String {
        val digits = number(value)
        return if (LocalArabicDigits.current) "\u2066$digits%\u2069" else "$digits%"
    }

    /** Formats an integer with the current locale's digits. */
    @Composable
    fun number(value: Int): String {
        val formatted = LocalNumberFormat.current.format(value)
        // NumberFormat picks Latin digits for arz, which is not a numbering locale Android knows,
        // so the digits are mapped after formatting rather than trusting the formatter.
        return if (LocalArabicDigits.current) {
            com.eyadmkv.eduquest.core.localization.Digits.of(formatted, "ar")
        } else {
            formatted
        }
    }
}
