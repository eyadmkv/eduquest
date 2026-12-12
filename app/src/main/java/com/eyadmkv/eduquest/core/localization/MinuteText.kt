package com.eyadmkv.eduquest.core.localization

import android.content.res.Resources
import com.eyadmkv.eduquest.R

/**
 * "5 minutes" in the learner's own language and digits.
 *
 * MSA and English have real CLDR plural rules, so their plural resource answers correctly.
 * Egyptian Arabic does not: ICU falls back to the root rules, which only know one and other, so
 * `getQuantityString(5)` returns the "other" form and five minutes reads "٥ دقيقة" instead of
 * "٥ دقائق". The category is therefore chosen here, by the Arabic rules themselves, and the arz
 * forms are plain strings.
 */
object MinuteText {

    fun of(count: Int, languageTag: String, resources: Resources): String {
        val digits = Digits.of(count, languageTag)
        if (!languageTag.startsWith("arz")) {
            return resources.getQuantityString(R.plurals.plurals_minutes, count, digits)
        }
        return when {
            count == 1 -> resources.getString(R.string.minutes_arz_one)
            count == 2 -> resources.getString(R.string.minutes_arz_two)
            count % 100 in 3..10 -> resources.getString(R.string.minutes_arz_few, digits)
            else -> resources.getString(R.string.minutes_arz_other, digits)
        }
    }
}
