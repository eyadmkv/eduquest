package com.eyadmkv.eduquest.domain.model

import kotlinx.serialization.Serializable

/**
 * A string that exists in all three shipped content locales.
 *
 * Content locale codes are `en`, `ar` (Modern Standard Arabic) and `arz` (Egyptian Arabic).
 * They are content identifiers, deliberately separate from Android resource qualifiers.
 * Resolution never silently substitutes one Arabic variety for the other: if the requested
 * locale is missing the caller decides what to do, and validation is what prevents that
 * situation for shipped packs.
 */
@Serializable
data class LocalizedText(
    val en: String = "",
    val ar: String = "",
    val arz: String = "",
) {
    fun resolve(languageTag: String): String = when (languageTag.substringBefore('-').lowercase()) {
        "ar" -> ar.ifBlank { en }
        "arz" -> arz.ifBlank { ar }.ifBlank { en }
        else -> en.ifBlank { ar }
    }

    /** True when the requested locale has its own reviewed string rather than a fallback. */
    fun has(languageTag: String): Boolean = when (languageTag.substringBefore('-').lowercase()) {
        "ar" -> ar.isNotBlank()
        "arz" -> arz.isNotBlank()
        else -> en.isNotBlank()
    }

    fun isComplete(): Boolean = en.isNotBlank() && ar.isNotBlank() && arz.isNotBlank()

    companion object {
        val EMPTY = LocalizedText()
    }
}

/** The content locales a pack may declare. */
object ContentLocales {
    const val EN = "en"
    const val AR = "ar"
    const val ARZ = "arz"
    val ALL = listOf(EN, AR, ARZ)
}

/** Review status travels with content so nothing unreviewed can pass as curriculum. */
enum class ReviewStatus {
    DRAFT,
    IN_REVIEW,
    APPROVED,
    RETIRED,
    ;

    companion object {
        fun parse(raw: String?): ReviewStatus = when (raw?.lowercase()) {
            "approved" -> APPROVED
            "in_review" -> IN_REVIEW
            "retired" -> RETIRED
            else -> DRAFT
        }
    }
}
