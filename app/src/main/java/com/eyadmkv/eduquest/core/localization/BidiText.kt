package com.eyadmkv.eduquest.core.localization

/**
 * Text that keeps a fraction the right way up in a right-to-left paragraph.
 *
 * Arabic-Indic digits are bidi class AN and a slash between them is neutral, so in a
 * right-to-left paragraph the two numbers are ordered by the paragraph and "١/٣" draws as "٣/١".
 * The same happens to "1/3" when the paragraph is Arabic. Wrapping the fraction in an LTR isolate
 * (U+2066 ... U+2069) gives the sequence one direction of its own, so the numerator stays on the
 * left where a reader of either script expects it.
 *
 * Only number-slash-number is wrapped: isolating whole sentences would fight the paragraph instead
 * of helping it.
 */
object BidiText {

    private val FRACTION = Regex("([0-9\\u0660-\\u0669\\u06F0-\\u06F9]+)\\s*[/\\u2044]\\s*([0-9\\u0660-\\u0669\\u06F0-\\u06F9]+)")
    private const val LRI = "\u2066"
    private const val PDI = "\u2069"

    fun isolateFractions(text: String): String =
        FRACTION.replace(text) { match -> "$LRI${match.value}$PDI" }
}
