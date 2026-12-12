package com.eyadmkv.eduquest.domain.model

/**
 * Curriculum hierarchy: Curriculum → Stage → Grade → Subject → Unit → Topic → Lesson → Activity.
 *
 * Stages and grades are app configuration because no curriculum authority has been approved
 * yet (DECISIONS.md OD-001/OD-002). They are defined as data so a real Egyptian catalogue can
 * replace this list without touching screens. Subjects, units, lessons and questions come
 * only from installed content packs, never from this file.
 */
data class Stage(
    val id: String,
    val title: LocalizedText,
    val shortTitle: LocalizedText,
    val gradeIds: List<String>,
)

data class Grade(
    val id: String,
    val stageId: String,
    val title: LocalizedText,
    val shortTitle: LocalizedText,
    val sortOrder: Int,
)

/**
 * The provisional school-stage catalogue.
 *
 * This describes the Egyptian school structure (primary 1-6, preparatory 1-3, secondary 1-3)
 * because that is the audience the product targets. It is configuration, not a curriculum
 * claim: no subject list, syllabus, or Ministry alignment is asserted here.
 */
object GradeCatalogue {
    const val CONFIG_ID = "eduquest.stage-catalogue.v1"

    val stages: List<Stage> = listOf(
        Stage(
            id = "primary",
            title = LocalizedText("Primary school", "المرحلة الابتدائية", "المرحلة الابتدائية"),
            shortTitle = LocalizedText("Primary", "ابتدائي", "ابتدائي"),
            gradeIds = (1..6).map { "primary-$it" },
        ),
        Stage(
            id = "preparatory",
            title = LocalizedText("Preparatory school", "المرحلة الإعدادية", "المرحلة الإعدادية"),
            shortTitle = LocalizedText("Preparatory", "إعدادي", "إعدادي"),
            gradeIds = (1..3).map { "prep-$it" },
        ),
        Stage(
            id = "secondary",
            title = LocalizedText("Secondary school", "المرحلة الثانوية", "المرحلة الثانوية"),
            shortTitle = LocalizedText("Secondary", "ثانوي", "ثانوي"),
            gradeIds = (1..3).map { "secondary-$it" },
        ),
    )

    private val arabicOrdinals = listOf(
        "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس",
    )

    val grades: List<Grade> = stages.flatMap { stage ->
        stage.gradeIds.mapIndexed { index, gradeId ->
            val number = index + 1
            val arabic = arabicOrdinals[index]
            val stageArabic = when (stage.id) {
                "primary" -> "الابتدائي"
                "preparatory" -> "الإعدادي"
                else -> "الثانوي"
            }
            Grade(
                id = gradeId,
                stageId = stage.id,
                title = LocalizedText(
                    en = "${stage.shortTitle.en} grade $number",
                    ar = "الصف $arabic $stageArabic",
                    arz = "الصف $arabic $stageArabic",
                ),
                shortTitle = LocalizedText(
                    en = "Grade $number",
                    ar = "الصف $arabic",
                    arz = "الصف $arabic",
                ),
                sortOrder = number,
            )
        }
    }

    fun stage(stageId: String?): Stage? = stages.firstOrNull { it.id == stageId }

    fun grade(gradeId: String?): Grade? = grades.firstOrNull { it.id == gradeId }

    fun gradesFor(stageId: String?): List<Grade> =
        grades.filter { it.stageId == stageId }.sortedBy { it.sortOrder }

    /** A stage/grade pair is valid only when the grade belongs to that stage. */
    fun isValid(stageId: String?, gradeId: String?): Boolean {
        val grade = grade(gradeId) ?: return false
        return grade.stageId == stageId
    }
}

/** One subject as installed for the learner's grade. */
data class Subject(
    val id: String,
    val packId: String,
    val gradeId: String,
    val title: LocalizedText,
    val sortOrder: Int,
    val mascotKey: String?,
    val reviewStatus: ReviewStatus,
)

data class Unit(
    val id: String,
    val subjectId: String,
    val title: LocalizedText,
    val sortOrder: Int,
)

enum class BlockType { TEXT, IMAGE, CALLOUT }

enum class CalloutTone { TIP, WARNING, NOTE }

data class LessonBlock(
    val id: String,
    val position: Int,
    val type: BlockType,
    val body: LocalizedText,
    val alt: LocalizedText? = null,
    val tone: CalloutTone? = null,
    val assetPath: String? = null,
)

data class Lesson(
    val id: String,
    val unitId: String,
    val subjectId: String,
    val gradeId: String,
    val title: LocalizedText,
    val objectives: List<LocalizedText>,
    val estimatedDurationSeconds: Int,
    val sortOrder: Int,
    val reviewStatus: ReviewStatus,
    val contentVersion: String,
    val blocks: List<LessonBlock> = emptyList(),
    val quizId: String? = null,
)

data class QuestionOption(
    val id: String,
    val text: LocalizedText,
)

data class Question(
    val id: String,
    val position: Int,
    val type: QuestionType,
    val prompt: LocalizedText,
    val options: List<QuestionOption>,
    val correctOptionIds: Set<String>,
    val explanation: LocalizedText?,
)

enum class QuestionType { SINGLE_CHOICE }

data class Quiz(
    val id: String,
    val lessonId: String,
    val title: LocalizedText,
    val questions: List<Question>,
)

/** Metadata for an installed content pack, shown in Settings so provenance is never hidden. */
data class ContentPack(
    val packId: String,
    val packVersion: String,
    val schemaVersion: Int,
    val region: String,
    val curriculumId: String,
    val academicYear: String,
    val publisher: String,
    val license: String,
    val reviewStatus: ReviewStatus,
    val locales: List<String>,
    val isSample: Boolean,
    val installedAt: Long,
    val itemCount: Int,
    val warningCount: Int,
    /** Grades the pack covers, e.g. `secondary-1`. Empty when the pack did not say. */
    val gradeIds: List<String> = emptyList(),
    /** The content layout this pack's rows were written with; older means it needs re-importing. */
    val layoutVersion: Int = 0,
)
