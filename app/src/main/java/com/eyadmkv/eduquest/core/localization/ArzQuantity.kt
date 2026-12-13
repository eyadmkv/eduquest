package com.eyadmkv.eduquest.core.localization

import android.content.res.Resources

/**
 * Quantities in Egyptian Arabic, chosen by the Arabic rules.
 *
 * ICU has no CLDR plural rules for arz, so getQuantityString resolves every Egyptian count to
 * "other" and a count of five reads with the singular noun. The category is decided here from the
 * Arabic rules, and each resource carries its four Egyptian forms as plain strings. The words are
 * the ones already in the arz plural resources; only the selection changed.
 */
object ArzQuantity {

    enum class Category { ZERO, ONE, TWO, FEW, OTHER }

    fun category(count: Int): Category {
        val n = if (count < 0) -count else count
        return when {
            n == 0 -> Category.ZERO
            n == 1 -> Category.ONE
            n == 2 -> Category.TWO
            n % 100 in 3..10 -> Category.FEW
            else -> Category.OTHER
        }
    }

    /** True when the locale is the one whose plurals never resolve. */
    fun applies(languageTag: String): Boolean = languageTag.substringBefore('-').lowercase() == "arz"

    fun text(pluralRes: Int, count: Int, resources: Resources): String {
        val category = category(count)
        return when (pluralRes) {
        com.eyadmkv.eduquest.R.plurals.noun_lessons_completed -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_lessons_completed_arz_zero)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.noun_lessons_completed_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_lessons_completed_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.noun_lessons_completed_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.noun_lessons_completed_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.noun_questions_answered -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_questions_answered_arz_zero)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.noun_questions_answered_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_questions_answered_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.noun_questions_answered_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.noun_questions_answered_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.noun_days_active -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_days_active_arz_zero)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.noun_days_active_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.noun_days_active_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.noun_days_active_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.noun_days_active_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.plurals_days -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_days_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_days_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_days_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_days_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_days_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.plurals_lessons -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_lessons_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_lessons_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_lessons_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_lessons_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_lessons_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.plurals_answers -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_answers_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_answers_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_answers_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_answers_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_answers_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.plurals_questions -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_questions_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_questions_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_questions_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_questions_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_questions_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.plurals_sessions -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_sessions_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_sessions_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_sessions_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_sessions_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.plurals_sessions_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.progress_topic_detail -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_detail_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_detail_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_detail_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_detail_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_detail_arz_other)
        }
        com.eyadmkv.eduquest.R.plurals.progress_topic_practised -> when (category) {
            ArzQuantity.Category.ZERO -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_practised_arz_other)
            ArzQuantity.Category.ONE -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_practised_arz_one)
            ArzQuantity.Category.TWO -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_practised_arz_two)
            ArzQuantity.Category.FEW -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_practised_arz_few)
            ArzQuantity.Category.OTHER -> resources.getString(com.eyadmkv.eduquest.R.string.progress_topic_practised_arz_other)
        }
            else -> resources.getQuantityString(pluralRes, count)
        }
    }
}
