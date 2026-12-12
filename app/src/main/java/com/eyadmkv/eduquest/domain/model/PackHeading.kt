package com.eyadmkv.eduquest.domain.model

/**
 * What an installed pack is called on screen.
 *
 * A pack carries no title of its own: the only human-ish fields are a region code, a curriculum id
 * and an academic year. The curriculum id is dotted and machine-shaped
 * (`eduquest.eg.baccalaureate-2026-2027.draft`), so showing it to a learner is showing an id.
 * This reads the parts that mean something and leaves the rest to the details panel, where the id
 * itself stays visible for provenance.
 */
data class PackHeading(
    /** Region as stored, e.g. `EG`. Empty when the pack did not carry one. */
    val region: String,
    /** The grade or grades the pack covers, e.g. `Secondary 1`. Null when it did not say. */
    val stage: String?,
    /** The curriculum's own words, e.g. `Baccalaureate`, or null when the id gave nothing usable. */
    val curriculum: String?,
    /** Years as a learner reads them, e.g. `2026/2027`. */
    val year: String?,
) {
    val isEmpty: Boolean get() = region.isBlank() && curriculum == null && year == null
}

object PackHeadings {

    /** Segments that describe a review state rather than a curriculum. */
    private val statusWords = setOf("draft", "final", "published", "review", "wip", "test", "sample", "demo")

    private val yearPattern = Regex("""(19|20)\d{2}""")

    fun of(pack: ContentPack): PackHeading =
        of(
            curriculumId = pack.curriculumId,
            region = pack.region,
            academicYear = pack.academicYear,
            gradeIds = pack.gradeIds,
        )

    fun of(
        curriculumId: String,
        region: String,
        academicYear: String,
        gradeIds: List<String> = emptyList(),
    ): PackHeading {
        val tokens = curriculumId
            .split('.', '/')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .filterNot { it.equals("eduquest", ignoreCase = true) }
            .filterNot { it.equals(region.trim(), ignoreCase = true) }
            .filterNot { it.lowercase() in statusWords }

        var curriculum: String? = null
        var year: String? = null
        for (token in tokens) {
            val years = yearPattern.findAll(token).map { it.value }.toList()
            if (years.isNotEmpty()) {
                if (year == null) year = yearLabel(years)
                val words = token.replace(yearPattern, " ").trim('-', '_', ' ')
                if (curriculum == null && words.isNotEmpty()) curriculum = wordsOf(words)
            } else if (curriculum == null && token.any { it.isLetter() }) {
                curriculum = wordsOf(token)
            }
        }

        if (year == null) year = yearLabel(yearPattern.findAll(academicYear).map { it.value }.toList())

        return PackHeading(
            region = region.trim(),
            stage = stageOf(gradeIds),
            curriculum = curriculum,
            year = year,
        )
    }

    /**
     * `secondary-1` -> `Secondary 1`. Several grades that share a name and run in order read as a
     * range, because a learner's own year is what tells two packs apart.
     */
    private fun stageOf(gradeIds: List<String>): String? {
        val ids = gradeIds.filter { it.isNotBlank() }
        if (ids.isEmpty()) return null
        if (ids.size == 1) return wordsOf(ids[0])
        val names = ids.map { it.substringBeforeLast('-', it) }
        val numbers = ids.map { it.substringAfterLast('-', "") }
        val sameName = names.distinct().size == 1
        if (sameName && numbers.all { n -> n.toIntOrNull() != null }) {
            return wordsOf(names[0]) + " " + numbers.first() + "\u2013" + numbers.last()
        }
        return ids.joinToString(", ") { wordsOf(it) }
    }

    /** `2026-2027` reads as `2026/2027`; a single year stays a single year. */
    private fun yearLabel(years: List<String>): String? = when {
        years.isEmpty() -> null
        years.size == 1 -> years[0]
        else -> years.take(2).joinToString("/")
    }

    /** `baccalaureate` -> `Baccalaureate`, `primary-3` -> `Primary 3`, `igcse` -> `IGCSE`. */
    private fun wordsOf(token: String): String =
        token.split('-', '_', ' ')
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                if (word.length <= 4 && word.all { it.isUpperCase() || it.isDigit() }) word
                else word.replaceFirstChar { it.uppercaseChar() }
            }
}
