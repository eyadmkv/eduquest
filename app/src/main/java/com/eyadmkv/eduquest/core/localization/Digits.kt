package com.eyadmkv.eduquest.core.localization

/**
 * Digits as the learner's own textbook prints them.
 *
 * A school app in Arabic should show ٥ and ١٢, not 5 and 12: the rest of the page is Arabic and
 * the badge is already Arabic-Indic, so Latin digits read as a different document. Android's
 * `%d` formatting does not localise digits by itself, so every number that reaches a screen
 * formatted for Arabic goes through here.
 */
object Digits {

    private const val ARABIC_INDIC_ZERO = '\u0660'

    fun of(value: Int, languageTag: String): String =
        of(value.toString(), languageTag)

    fun of(value: String, languageTag: String): String {
        if (!usesArabicIndicDigits(languageTag)) return value
        return value.map { char ->
            if (char in '0'..'9') ARABIC_INDIC_ZERO + (char - '0') else char
        }.joinToString("")
    }

    /** Arabic and Egyptian Arabic both print Arabic-Indic digits; English prints Latin ones. */
    fun usesArabicIndicDigits(languageTag: String): Boolean =
        languageTag.substringBefore('-').lowercase() in setOf("ar", "arz")
}
