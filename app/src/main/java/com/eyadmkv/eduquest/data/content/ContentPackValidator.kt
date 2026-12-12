package com.eyadmkv.eduquest.data.content

import com.eyadmkv.eduquest.domain.model.ContentLocales
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import com.eyadmkv.eduquest.domain.model.LocalizedText
import kotlinx.serialization.json.Json

data class ValidationIssue(
    val code: String,
    val entityId: String,
    val field: String,
    val message: String,
) {
    override fun toString(): String = "[$code] $entityId.$field: $message"
}

data class ValidationReport(
    val parsed: ParsedPack? = null,
    val errors: List<ValidationIssue> = emptyList(),
    val warnings: List<ValidationIssue> = emptyList(),
    val itemCount: Int = 0,
) {
    val isValid: Boolean get() = parsed != null && errors.isEmpty()
    val canInstall: Boolean get() = isValid
    val isPublishable: Boolean get() = isValid && warnings.none { it.code == Warnings.UNREVIEWED_PUBLISHED }
}

object Warnings {
    const val UNREVIEWED_PUBLISHED = "unreviewed_published"
    const val LOCALE_FALLBACK = "locale_fallback"
    const val SAMPLE_CONTENT = "sample_content"
    const val UNRESOLVED_RIGHTS = "unresolved_rights"
}

object ErrorCodes {
    const val PARSE = "parse_error"
    const val MISSING_FILE = "missing_file"
    const val UNSUPPORTED_SCHEMA = "unsupported_schema"
    const val PACK_TOO_LARGE = "pack_too_large"
    const val MISSING_FIELD = "missing_field"
    const val INVALID_ID = "invalid_id"
    const val DUPLICATE_ID = "duplicate_id"
    const val UNKNOWN_STAGE = "unknown_stage"
    const val UNKNOWN_GRADE = "unknown_grade"
    const val GRADE_MISMATCH = "grade_mismatch"
    const val UNKNOWN_SUBJECT = "unknown_subject"
    const val UNKNOWN_UNIT = "unknown_unit"
    const val UNKNOWN_LESSON = "unknown_lesson"
    const val UNKNOWN_QUIZ = "unknown_quiz"
    const val BAD_REFERENCE = "bad_reference"
    const val UNSUPPORTED_TYPE = "unsupported_type"
    const val TOO_FEW_OPTIONS = "too_few_options"
    const val TOO_MANY_OPTIONS = "too_many_options"
    const val BAD_ANSWER_KEY = "bad_answer_key"
    const val NEGATIVE_VALUE = "negative_value"
    const val INCOMPLETE_LOCALE = "incomplete_locale"
    const val MISSING_LOCALE = "missing_locale"
    const val BAD_ASSET_PATH = "bad_asset_path"
    const val MISSING_ASSET = "missing_asset"
    const val UNRESOLVED_PUBLISHED = "unresolved_published"
    const val TOO_MANY_ITEMS = "too_many_items"
    const val UNSUPPORTED_LOCALE = "unsupported_locale"
    const val MISSING_ALT_TEXT = "missing_alt_text"
}

/**
 * Validates a content pack completely before anything is written to the database.
 *
 * The rule is all-or-nothing: a pack either installs in full or is rejected with every problem
 * listed, so a half-installed curriculum can never appear in the learner's app. Errors block
 * installation; warnings are recorded and surfaced in Settings but do not.
 */
class ContentPackValidator(
    private val knownGradeIds: Set<String> = GradeCatalogue.grades.map { it.id }.toSet(),
    private val knownStageIds: Set<String> = GradeCatalogue.stages.map { it.id }.toSet(),
) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        explicitNulls = false
    }

    private val idPattern = Regex("^[a-z0-9][a-z0-9._-]{0,127}$")
    private val supportedBlockTypes = setOf("text", "image", "callout")
    private val supportedTones = setOf("tip", "warning", "note")

    fun validate(source: PackSource): ValidationReport {
        val errors = mutableListOf<ValidationIssue>()
        val warnings = mutableListOf<ValidationIssue>()

        val missing = PackSource.REQUIRED_FILES - source.files.keys
        missing.forEach {
            errors += ValidationIssue(ErrorCodes.MISSING_FILE, it, "file", "Required pack file is missing.")
        }
        if (errors.isNotEmpty()) return ValidationReport(errors = errors)

        if (source.totalBytes > MAX_PACK_BYTES) {
            return ValidationReport(
                errors = listOf(
                    ValidationIssue(
                        ErrorCodes.PACK_TOO_LARGE,
                        "pack",
                        "size",
                        "Pack is ${source.totalBytes} bytes; the limit is $MAX_PACK_BYTES.",
                    ),
                ),
            )
        }

        val manifest = parse<PackManifest>(source.files.getValue(PackSource.MANIFEST), "manifest", errors) ?: return ValidationReport(errors = errors)
        val subjects = parse<List<SubjectDto>>(source.files.getValue(PackSource.SUBJECTS), "subjects", errors) ?: return ValidationReport(errors = errors)
        val units = parse<List<UnitDto>>(source.files.getValue(PackSource.UNITS), "units", errors) ?: return ValidationReport(errors = errors)
        val lessons = parse<List<LessonDto>>(source.files.getValue(PackSource.LESSONS), "lessons", errors) ?: return ValidationReport(errors = errors)
        val quizzes = parse<List<QuizDto>>(source.files.getValue(PackSource.QUIZZES), "quizzes", errors) ?: return ValidationReport(errors = errors)

        val parsed = ParsedPack(manifest, subjects, units, lessons, quizzes)
        validateParsed(parsed, source, errors, warnings)
        return ValidationReport(
            parsed = parsed,
            errors = errors,
            warnings = warnings,
            itemCount = subjects.size + units.size + lessons.size + quizzes.sumOf { it.questions.size },
        )
    }

    private inline fun <reified T> parse(raw: String, label: String, errors: MutableList<ValidationIssue>): T? =
        try {
            json.decodeFromString<T>(raw)
        } catch (e: Exception) {
            errors += ValidationIssue(
                ErrorCodes.PARSE,
                label,
                "json",
                "Could not parse $label.json: ${e.message?.lineSequence()?.firstOrNull() ?: "invalid JSON"}",
            )
            null
        }

    private fun validateParsed(
        pack: ParsedPack,
        source: PackSource,
        errors: MutableList<ValidationIssue>,
        warnings: MutableList<ValidationIssue>,
    ) {
        val manifest = pack.manifest

        if (manifest.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            errors += ValidationIssue(
                ErrorCodes.UNSUPPORTED_SCHEMA,
                manifest.packId.ifBlank { "pack" },
                "schemaVersion",
                "Schema version ${manifest.schemaVersion} is not supported; this app reads version $SUPPORTED_SCHEMA_VERSION.",
            )
            return
        }

        requireText(errors, manifest.packId, "packId", manifest.packId)
        requireText(errors, manifest.packId, "packVersion", manifest.packVersion)
        requireText(errors, manifest.packId, "region", manifest.region)
        requireText(errors, manifest.packId, "publisher", manifest.publisher)
        requireText(errors, manifest.packId, "stageId", manifest.stageId)

        if (manifest.stageId.isNotBlank() && manifest.stageId !in knownStageIds) {
            errors += ValidationIssue(ErrorCodes.UNKNOWN_STAGE, manifest.packId, "stageId", "Unknown school stage '${manifest.stageId}'.")
        }
        if (manifest.gradeIds.isEmpty()) {
            errors += ValidationIssue(ErrorCodes.MISSING_FIELD, manifest.packId, "gradeIds", "A pack must declare at least one grade.")
        }
        manifest.gradeIds.filter { it !in knownGradeIds }.forEach {
            errors += ValidationIssue(ErrorCodes.UNKNOWN_GRADE, manifest.packId, "gradeIds", "Unknown grade '$it'.")
        }
        manifest.gradeIds.forEach { gradeId ->
            val grade = GradeCatalogue.grade(gradeId)
            if (grade != null && manifest.stageId.isNotBlank() && grade.stageId != manifest.stageId) {
                errors += ValidationIssue(
                    ErrorCodes.GRADE_MISMATCH,
                    manifest.packId,
                    "gradeIds",
                    "Grade '$gradeId' belongs to stage '${grade.stageId}', not '${manifest.stageId}'.",
                )
            }
        }

        val locales = manifest.locales.distinct()
        if (locales.isEmpty()) {
            errors += ValidationIssue(ErrorCodes.MISSING_FIELD, manifest.packId, "locales", "A pack must declare its locales.")
        }
        locales.filter { it !in ContentLocales.ALL }.forEach {
            errors += ValidationIssue(ErrorCodes.UNSUPPORTED_LOCALE, manifest.packId, "locales", "Unsupported content locale '$it'.")
        }

        val reviewStatus = manifest.contentReviewStatus.lowercase()
        if (reviewStatus !in setOf("draft", "in_review", "approved")) {
            errors += ValidationIssue(ErrorCodes.MISSING_FIELD, manifest.packId, "contentReviewStatus", "Unknown review status '${manifest.contentReviewStatus}'.")
        }

        // A published pack must resolve its curriculum mapping and rights. Drafts may not.
        if (reviewStatus == "approved") {
            listOf(
                "curriculumId" to manifest.curriculumId,
                "academicYear" to manifest.academicYear,
                "license" to manifest.license,
            ).forEach { (field, value) ->
                if (value.isBlank() || value.equals("REQUIRES_APPROVAL", true) || value.equals("UNCONFIRMED", true)) {
                    errors += ValidationIssue(
                        ErrorCodes.UNRESOLVED_PUBLISHED,
                        manifest.packId,
                        field,
                        "An approved pack cannot ship with an unresolved $field.",
                    )
                }
            }
        } else {
            if (manifest.license.equals("UNCONFIRMED", true)) {
                warnings += ValidationIssue(Warnings.UNRESOLVED_RIGHTS, manifest.packId, "license", "Content rights are not confirmed; this pack cannot be published.")
            }
        }
        if (manifest.isSample) {
            warnings += ValidationIssue(Warnings.SAMPLE_CONTENT, manifest.packId, "isSample", "Demonstration content, not official curriculum.")
        }
        if (reviewStatus != "approved") {
            warnings += ValidationIssue(
                Warnings.UNREVIEWED_PUBLISHED,
                manifest.packId,
                "contentReviewStatus",
                "Content review status is '${manifest.contentReviewStatus}'; it must not be presented as reviewed curriculum.",
            )
        }

        // ---- subjects ----
        val subjectIds = mutableSetOf<String>()
        pack.subjects.forEach { subject ->
            checkId(errors, subject.id, "subject", subject.id)
            if (!subjectIds.add(subject.id)) {
                errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, subject.id, "id", "Duplicate subject id.")
            }
            requireText(errors, subject.id, "gradeId", subject.gradeId)
            if (subject.gradeId.isNotBlank() && subject.gradeId !in manifest.gradeIds) {
                errors += ValidationIssue(ErrorCodes.GRADE_MISMATCH, subject.id, "gradeId", "Subject grade '${subject.gradeId}' is not declared by the manifest.")
            }
            checkLocales(errors, warnings, subject.title, locales, subject.id, "title")
            if (subject.sortOrder < 0) {
                errors += ValidationIssue(ErrorCodes.NEGATIVE_VALUE, subject.id, "sortOrder", "sortOrder must not be negative.")
            }
        }
        manifest.subjectIds.filter { it !in subjectIds }.forEach {
            errors += ValidationIssue(ErrorCodes.UNKNOWN_SUBJECT, manifest.packId, "subjectIds", "Manifest lists subject '$it' but subjects.json does not define it.")
        }

        // ---- units ----
        val unitIds = mutableSetOf<String>()
        pack.units.forEach { unit ->
            checkId(errors, unit.id, "unit", unit.id)
            if (!unitIds.add(unit.id)) {
                errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, unit.id, "id", "Duplicate unit id.")
            }
            if (unit.subjectId !in subjectIds) {
                errors += ValidationIssue(ErrorCodes.UNKNOWN_SUBJECT, unit.id, "subjectId", "Unit references unknown subject '${unit.subjectId}'.")
            } else {
                val subject = pack.subjects.first { it.id == unit.subjectId }
                if (unit.gradeId.isNotBlank() && subject.gradeId.isNotBlank() && unit.gradeId != subject.gradeId) {
                    errors += ValidationIssue(ErrorCodes.GRADE_MISMATCH, unit.id, "gradeId", "Unit grade '${unit.gradeId}' does not match its subject grade '${subject.gradeId}'.")
                }
            }
            checkLocales(errors, warnings, unit.title, locales, unit.id, "title")
            if (unit.sortOrder < 0) {
                errors += ValidationIssue(ErrorCodes.NEGATIVE_VALUE, unit.id, "sortOrder", "sortOrder must not be negative.")
            }
        }

        // ---- lessons ----
        val lessonIds = mutableSetOf<String>()
        pack.lessons.forEach { lesson ->
            checkId(errors, lesson.id, "lesson", lesson.id)
            if (!lessonIds.add(lesson.id)) {
                errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, lesson.id, "id", "Duplicate lesson id.")
            }
            val subject = pack.subjects.firstOrNull { it.id == lesson.subjectId }
            if (subject == null) {
                errors += ValidationIssue(ErrorCodes.UNKNOWN_SUBJECT, lesson.id, "subjectId", "Lesson references unknown subject '${lesson.subjectId}'.")
            }
            val unit = pack.units.firstOrNull { it.id == lesson.unitId }
            if (unit == null) {
                errors += ValidationIssue(ErrorCodes.UNKNOWN_UNIT, lesson.id, "unitId", "Lesson references unknown unit '${lesson.unitId}'.")
            } else if (unit.subjectId != lesson.subjectId) {
                errors += ValidationIssue(ErrorCodes.BAD_REFERENCE, lesson.id, "unitId", "Unit '${unit.id}' belongs to subject '${unit.subjectId}', not '${lesson.subjectId}'.")
            }
            if (lesson.gradeId.isNotBlank() && lesson.gradeId !in manifest.gradeIds) {
                errors += ValidationIssue(ErrorCodes.GRADE_MISMATCH, lesson.id, "gradeId", "Lesson grade '${lesson.gradeId}' is not declared by the manifest.")
            }
            if (subject != null && lesson.gradeId.isNotBlank() && subject.gradeId.isNotBlank() && lesson.gradeId != subject.gradeId) {
                errors += ValidationIssue(ErrorCodes.GRADE_MISMATCH, lesson.id, "gradeId", "Lesson grade '${lesson.gradeId}' does not match its subject grade '${subject.gradeId}'.")
            }
            checkLocales(errors, warnings, lesson.title, locales, lesson.id, "title")
            if (lesson.estimatedDurationSeconds < 0) {
                errors += ValidationIssue(ErrorCodes.NEGATIVE_VALUE, lesson.id, "estimatedDurationSeconds", "Duration must not be negative.")
            }
            if (lesson.blocks.isEmpty()) {
                errors += ValidationIssue(ErrorCodes.MISSING_FIELD, lesson.id, "blocks", "A lesson needs at least one content block.")
            }
            if (lesson.blocks.size > MAX_BLOCKS_PER_LESSON) {
                errors += ValidationIssue(ErrorCodes.TOO_MANY_ITEMS, lesson.id, "blocks", "A lesson may have at most $MAX_BLOCKS_PER_LESSON blocks.")
            }
            val blockIds = mutableSetOf<String>()
            lesson.blocks.forEach { block ->
                checkId(errors, block.id, "block", block.id)
                if (!blockIds.add(block.id)) {
                    errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, "${lesson.id}#${block.id}", "blocks.id", "Duplicate block id inside the lesson.")
                }
                if (block.type !in supportedBlockTypes) {
                    errors += ValidationIssue(ErrorCodes.UNSUPPORTED_TYPE, "${lesson.id}#${block.id}", "type", "Unsupported block type '${block.type}'.")
                }
                checkLocales(errors, warnings, block.body, locales, "${lesson.id}#${block.id}", "body")
                if (block.type == "callout" && block.tone != null && block.tone !in supportedTones) {
                    errors += ValidationIssue(ErrorCodes.UNSUPPORTED_TYPE, "${lesson.id}#${block.id}", "tone", "Unsupported callout tone '${block.tone}'.")
                }
                if (block.type == "image") {
                    val path = block.assetPath
                    if (path.isNullOrBlank()) {
                        errors += ValidationIssue(ErrorCodes.MISSING_FIELD, "${lesson.id}#${block.id}", "assetPath", "An image block needs an assetPath.")
                    } else {
                        if (!isSafeRelativePath(path)) {
                            errors += ValidationIssue(ErrorCodes.BAD_ASSET_PATH, "${lesson.id}#${block.id}", "assetPath", "Asset path must be relative and stay inside the pack.")
                        } else if (path !in source.assetPaths) {
                            errors += ValidationIssue(ErrorCodes.MISSING_ASSET, "${lesson.id}#${block.id}", "assetPath", "Asset '$path' is not present in the pack.")
                        }
                    }
                    val alt = block.alt
                    if (alt == null || !alt.isComplete()) {
                        errors += ValidationIssue(ErrorCodes.MISSING_ALT_TEXT, "${lesson.id}#${block.id}", "alt", "An image block needs alternative text in every locale.")
                    }
                }
            }
            lesson.learningObjectives.keys.filter { it !in locales }.forEach { key ->
                errors += ValidationIssue(ErrorCodes.MISSING_LOCALE, lesson.id, "learningObjectives.$key", "Objective locale '$key' is not declared by the manifest.")
            }
            locales.filter { locale -> lesson.learningObjectives[locale].isNullOrEmpty() }.forEach { locale ->
                errors += ValidationIssue(ErrorCodes.INCOMPLETE_LOCALE, lesson.id, "learningObjectives.$locale", "Missing learning objectives for '$locale'.")
            }
        }

        // ---- quizzes and questions ----
        val quizIds = mutableSetOf<String>()
        pack.quizzes.forEach { quiz ->
            checkId(errors, quiz.id, "quiz", quiz.id)
            if (!quizIds.add(quiz.id)) {
                errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, quiz.id, "id", "Duplicate quiz id.")
            }
            if (quiz.lessonId !in lessonIds) {
                errors += ValidationIssue(ErrorCodes.UNKNOWN_LESSON, quiz.id, "lessonId", "Quiz references unknown lesson '${quiz.lessonId}'.")
            }
            if (quiz.questions.isEmpty()) {
                errors += ValidationIssue(ErrorCodes.MISSING_FIELD, quiz.id, "questions", "A quiz needs at least one question.")
            }
            if (quiz.questions.size > MAX_QUESTIONS_PER_QUIZ) {
                errors += ValidationIssue(ErrorCodes.TOO_MANY_ITEMS, quiz.id, "questions", "A quiz may have at most $MAX_QUESTIONS_PER_QUIZ questions.")
            }
            val questionIds = mutableSetOf<String>()
            quiz.questions.forEach { question ->
                val entity = "${quiz.id}#${question.id}"
                checkId(errors, question.id, "question", entity)
                if (!questionIds.add(question.id)) {
                    errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, entity, "id", "Duplicate question id inside the quiz.")
                }
                if (question.type != "single_choice") {
                    errors += ValidationIssue(ErrorCodes.UNSUPPORTED_TYPE, entity, "type", "Question type '${question.type}' is not supported in schema version 1.")
                }
                checkLocales(errors, warnings, question.prompt, locales, entity, "prompt")
                if (question.options.size < 2) {
                    errors += ValidationIssue(ErrorCodes.TOO_FEW_OPTIONS, entity, "options", "A question needs at least two options.")
                }
                if (question.options.size > MAX_OPTIONS_PER_QUESTION) {
                    errors += ValidationIssue(ErrorCodes.TOO_MANY_OPTIONS, entity, "options", "A question may have at most $MAX_OPTIONS_PER_QUESTION options.")
                }
                val optionIds = mutableSetOf<String>()
                question.options.forEach { option ->
                    checkId(errors, option.id, "option", "$entity#${option.id}")
                    if (!optionIds.add(option.id)) {
                        errors += ValidationIssue(ErrorCodes.DUPLICATE_ID, "$entity#${option.id}", "options.id", "Duplicate option id inside the question.")
                    }
                    checkLocales(errors, warnings, option.text, locales, "$entity#${option.id}", "text")
                }
                val key = question.correctOptionIds.distinct()
                if (key.isEmpty()) {
                    errors += ValidationIssue(ErrorCodes.BAD_ANSWER_KEY, entity, "correctOptionIds", "A question needs exactly one correct option.")
                }
                if (question.type == "single_choice" && key.size > 1) {
                    errors += ValidationIssue(ErrorCodes.BAD_ANSWER_KEY, entity, "correctOptionIds", "A single-choice question may have exactly one correct option, found ${key.size}.")
                }
                key.filter { it !in optionIds }.forEach {
                    errors += ValidationIssue(ErrorCodes.BAD_ANSWER_KEY, entity, "correctOptionIds", "Correct option '$it' is not one of the question's options.")
                }
                question.explanation?.let { explanation ->
                    if (explanation.en.isNotBlank() || explanation.ar.isNotBlank() || explanation.arz.isNotBlank()) {
                        checkLocales(errors, warnings, explanation, locales, entity, "explanation")
                    }
                }
            }
        }

        pack.lessons.forEach { lesson ->
            lesson.quizIds.filter { it !in quizIds }.forEach {
                errors += ValidationIssue(ErrorCodes.UNKNOWN_QUIZ, lesson.id, "quizIds", "Lesson references unknown quiz '$it'.")
            }
        }

        if (pack.subjects.size + pack.units.size + pack.lessons.size + pack.quizzes.size > MAX_PACK_ITEMS) {
            errors += ValidationIssue(ErrorCodes.TOO_MANY_ITEMS, manifest.packId, "items", "Pack exceeds $MAX_PACK_ITEMS items.")
        }
    }

    private fun requireText(errors: MutableList<ValidationIssue>, entityId: String, field: String, value: String) {
        if (value.isBlank()) {
            errors += ValidationIssue(ErrorCodes.MISSING_FIELD, entityId.ifBlank { "pack" }, field, "$field must not be blank.")
        }
    }

    private fun checkId(errors: MutableList<ValidationIssue>, id: String, kind: String, entityId: String) {
        if (id.isBlank()) {
            errors += ValidationIssue(ErrorCodes.MISSING_FIELD, entityId.ifBlank { kind }, "id", "A $kind id is required.")
        } else if (!idPattern.matches(id)) {
            errors += ValidationIssue(
                ErrorCodes.INVALID_ID,
                entityId,
                "id",
                "Id '$id' must be lowercase ASCII letters, digits, dots, dashes or underscores.",
            )
        }
    }

    /**
     * Every declared locale must carry real text. A blank string is an error, not a fallback,
     * because silently substituting MSA for Egyptian Arabic (or the reverse) would ship
     * content the reviewer never approved.
     */
    private fun checkLocales(
        errors: MutableList<ValidationIssue>,
        warnings: MutableList<ValidationIssue>,
        text: LocalizedText,
        locales: List<String>,
        entityId: String,
        field: String,
    ) {
        locales.forEach { locale ->
            if (!text.has(locale)) {
                errors += ValidationIssue(
                    ErrorCodes.INCOMPLETE_LOCALE,
                    entityId,
                    "$field.$locale",
                    "Missing '$locale' text; content locales must not fall back to another language.",
                )
            }
        }
        if (locales.contains(ContentLocales.ARZ) && text.arz.isNotBlank() && text.arz == text.ar) {
            warnings += ValidationIssue(
                Warnings.LOCALE_FALLBACK,
                entityId,
                "$field.arz",
                "Egyptian Arabic text is identical to Modern Standard Arabic; confirm this is intentional.",
            )
        }
    }

    private fun isSafeRelativePath(path: String): Boolean {
        if (path.startsWith("/") || path.startsWith("\\")) return false
        if (path.contains("..")) return false
        if (path.contains("://")) return false
        return true
    }

    companion object {
        const val MAX_PACK_ITEMS = 5000
        const val MAX_QUESTIONS_PER_QUIZ = 100
        const val MAX_OPTIONS_PER_QUESTION = 8
        const val MAX_BLOCKS_PER_LESSON = 100
        const val MAX_PACK_BYTES = 32L * 1024 * 1024
    }
}
