package com.eyadmkv.eduquest.data.content

import com.eyadmkv.eduquest.domain.model.LocalizedText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire format for a content pack (CONTENT_SCHEMA.md, schema version 1).
 *
 * These types are the contract with content authors. They are deliberately separate from the
 * Room entities and the domain models: a schema change should not ripple into screens, and a
 * database change should not break existing packs.
 */

const val SUPPORTED_SCHEMA_VERSION = 1

@Serializable
data class PackManifest(
    val schemaVersion: Int = 0,
    val packId: String = "",
    val packVersion: String = "",
    val region: String = "",
    val curriculumId: String = "",
    val academicYear: String = "",
    val stageId: String = "",
    /** One pack may cover several grades of the same stage; each subject declares its grade. */
    val gradeIds: List<String> = emptyList(),
    val subjectIds: List<String> = emptyList(),
    val locales: List<String> = emptyList(),
    val minimumAppVersion: String? = null,
    val publisher: String = "",
    val license: String = "",
    val contentReviewStatus: String = "",
    /** True only for demonstration content authored for development. Never official curriculum. */
    val isSample: Boolean = false,
    val title: LocalizedText = LocalizedText(),
    val notes: String? = null,
)

@Serializable
data class SubjectDto(
    val id: String = "",
    val gradeId: String = "",
    val curriculumRef: String? = null,
    val sortOrder: Int = 0,
    val title: LocalizedText = LocalizedText(),
    /** Optional presentation key from docs/mascots/mascots.json. Never decides availability. */
    val mascotKey: String? = null,
)

@Serializable
data class UnitDto(
    val id: String = "",
    val subjectId: String = "",
    val gradeId: String = "",
    val sortOrder: Int = 0,
    val title: LocalizedText = LocalizedText(),
)

@Serializable
data class BlockDto(
    val id: String = "",
    val type: String = "",
    val body: LocalizedText = LocalizedText(),
    val alt: LocalizedText? = null,
    val tone: String? = null,
    val assetPath: String? = null,
)

@Serializable
data class ReviewDto(
    val status: String = "draft",
    val reviewerIds: List<String> = emptyList(),
    val reviewedAt: String? = null,
)

@Serializable
data class LessonDto(
    val id: String = "",
    val subjectId: String = "",
    val gradeId: String = "",
    val unitId: String = "",
    val sortOrder: Int = 0,
    val title: LocalizedText = LocalizedText(),
    val learningObjectives: Map<String, List<String>> = emptyMap(),
    val estimatedDurationSeconds: Int = 0,
    val blocks: List<BlockDto> = emptyList(),
    val quizIds: List<String> = emptyList(),
    val review: ReviewDto = ReviewDto(),
)

@Serializable
data class OptionDto(
    val id: String = "",
    val text: LocalizedText = LocalizedText(),
)

@Serializable
data class QuestionDto(
    val id: String = "",
    val type: String = "single_choice",
    val prompt: LocalizedText = LocalizedText(),
    val options: List<OptionDto> = emptyList(),
    val correctOptionIds: List<String> = emptyList(),
    val explanation: LocalizedText? = null,
)

@Serializable
data class QuizDto(
    val id: String = "",
    val lessonId: String = "",
    val title: LocalizedText = LocalizedText(),
    val questions: List<QuestionDto> = emptyList(),
)

/** The parsed pack, before validation. */
data class ParsedPack(
    val manifest: PackManifest,
    val subjects: List<SubjectDto>,
    val units: List<UnitDto>,
    val lessons: List<LessonDto>,
    val quizzes: List<QuizDto>,
)

/** Raw JSON blobs read from the pack directory, keyed by file name. */
data class PackSource(
    val files: Map<String, String>,
    val assetPaths: Set<String> = emptySet(),
    val totalBytes: Long = 0L,
    /** Image bytes by path ("assets/foo.png"). Empty for packs read from the app's own assets. */
    val binaries: Map<String, ByteArray> = emptyMap(),
) {
    companion object {
        const val MANIFEST = "manifest.json"
        const val SUBJECTS = "subjects.json"
        const val UNITS = "units.json"
        const val LESSONS = "lessons.json"
        const val QUIZZES = "quizzes.json"

        val REQUIRED_FILES = setOf(MANIFEST, SUBJECTS, UNITS, LESSONS, QUIZZES)
    }
}
