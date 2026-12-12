package com.eyadmkv.eduquest.core.localization

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Interface language.
 *
 * Three shipped languages: English (`en`), Modern Standard Arabic (`ar`) and Egyptian Arabic
 * (`arz`). Egyptian Arabic is a separate locale, not a fallback for MSA: the resource
 * qualifier is `b+arz`, which is the BCP-47 form Android needs for a language subtag that is
 * not a plain ISO-639 code.
 *
 * The selection is applied through [AppCompatDelegate.setApplicationLocales], which backports
 * per-app language to API 30 without reimplementing configuration handling, and it is
 * persisted by AppCompat, so a process restart keeps the choice.
 */
enum class AppLanguage(
    val tag: String,
    val contentLocale: String,
    val labelResId: Int,
    val descriptionResId: Int,
) {
    ENGLISH("en", "en", com.eyadmkv.eduquest.R.string.ob_language_en, com.eyadmkv.eduquest.R.string.ob_language_en_desc),
    ARABIC("ar", "ar", com.eyadmkv.eduquest.R.string.ob_language_ar, com.eyadmkv.eduquest.R.string.ob_language_ar_desc),
    EGYPTIAN("arz", "arz", com.eyadmkv.eduquest.R.string.ob_language_arz, com.eyadmkv.eduquest.R.string.ob_language_arz_desc),
    ;

    companion object {
        val ALL = listOf(ENGLISH, ARABIC, EGYPTIAN)

        fun fromTag(tag: String?): AppLanguage? = ALL.firstOrNull { it.tag == tag?.substringBefore('-') }

        /** The language actually in effect, following the device when no choice was made. */
        fun current(): AppLanguage {
            val applied = AppCompatDelegate.getApplicationLocales()
            val tag = applied.toLanguageTags().substringBefore(',').substringBefore('-')
            return fromTag(tag) ?: fromTag(java.util.Locale.getDefault().language) ?: ENGLISH
        }
    }
}

object LocaleController {

    /** Applies an interface language immediately; null follows the device language again. */
    fun apply(language: AppLanguage?) {
        val locales = if (language == null) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun applyTag(tag: String?) {
        apply(AppLanguage.fromTag(tag))
    }

    /** True when the interface is currently right-to-left. */
    fun isRtl(): Boolean = AppLanguage.current() != AppLanguage.ENGLISH
}
