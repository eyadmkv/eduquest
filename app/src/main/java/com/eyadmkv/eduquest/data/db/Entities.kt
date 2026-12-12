package com.eyadmkv.eduquest.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room schema, version 1.
 *
 * Two rules shaped this schema:
 *
 * 1. Content tables are disposable; learner tables are not. Installed content can be replaced
 *    by a newer pack, so content rows cascade with their pack. Attempts and progress events
 *    deliberately have no foreign key into content, so replacing or retiring a question can
 *    never delete a learner's history.
 * 2. Nothing here stores a name, birth date, school, address, contact or device identifier.
 *    The local profile is a language, a stage, a grade and optional subject choices.
 */

const val SINGLETON_PROFILE_ID = 1

@Entity(tableName = "learner_profile")
data class LearnerProfileEntity(
    @PrimaryKey val id: Int = SINGLETON_PROFILE_ID,
    /** Interface language tag: "en", "ar", "arz", or null to follow the system. */
    val localeTag: String? = null,
    val stageId: String? = null,
    val gradeId: String? = null,
    val onboardingCompleted: Boolean = false,
    /** Persisted onboarding position so an interrupted first run resumes where it stopped. */
    val onboardingStep: Int = 0,
    val updatedAt: Long = 0L,
)

@Entity(tableName = "learner_subject_preference")
data class SubjectPreferenceEntity(
    @PrimaryKey val subjectId: String,
    val selected: Boolean,
    val updatedAt: Long,
)

@Entity(tableName = "content_pack")
data class ContentPackEntity(
    @PrimaryKey val packId: String,
    val packVersion: String,
    val schemaVersion: Int,
    val region: String,
    val curriculumId: String,
    val academicYear: String,
    val stageId: String,
    val gradeIds: String,
    val publisher: String,
    val license: String,
    val reviewStatus: String,
    val locales: String,
    val isSample: Boolean,
    val installedAt: Long,
    val itemCount: Int,
    val warningCount: Int,
    /**
     * The content-layout version this pack's rows were written with. When the app changes how
     * content is keyed, an older value means the rows are wrong in a way no migration can repair
     * and the pack has to be imported again.
     */
    val layoutVersion: Int = 0,
    val warningSummary: String,
)

@Entity(
    tableName = "subject",
    foreignKeys = [
        ForeignKey(
            entity = ContentPackEntity::class,
            parentColumns = ["packId"],
            childColumns = ["packId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("packId"), Index("gradeId"), Index(value = ["gradeId", "sortOrder"])],
)
data class SubjectEntity(
    @PrimaryKey val id: String,
    val packId: String,
    val gradeId: String,
    val sortOrder: Int,
    val titleEn: String,
    val titleAr: String,
    val titleArz: String,
    val mascotKey: String?,
    val reviewStatus: String,
)

@Entity(
    tableName = "unit",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("subjectId"), Index(value = ["subjectId", "sortOrder"])],
)
data class UnitEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val gradeId: String,
    val sortOrder: Int,
    val titleEn: String,
    val titleAr: String,
    val titleArz: String,
)

@Entity(
    tableName = "lesson",
    foreignKeys = [
        ForeignKey(
            entity = UnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("unitId"), Index("subjectId"), Index(value = ["unitId", "sortOrder"])],
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val subjectId: String,
    val gradeId: String,
    val sortOrder: Int,
    val titleEn: String,
    val titleAr: String,
    val titleArz: String,
    /** Newline-separated objectives per locale, stored as JSON arrays. */
    val objectivesJson: String,
    val estimatedDurationSeconds: Int,
    val reviewStatus: String,
    val contentVersion: String,
)

@Entity(
    tableName = "lesson_block",
    primaryKeys = ["lessonId", "id"],
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("lessonId")],
)
data class LessonBlockEntity(
    val lessonId: String,
    val id: String,
    val position: Int,
    val type: String,
    val bodyEn: String,
    val bodyAr: String,
    val bodyArz: String,
    val altEn: String?,
    val altAr: String?,
    val altArz: String?,
    val tone: String?,
    val assetPath: String?,
)

@Entity(
    tableName = "quiz",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("lessonId")],
)
data class QuizEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val titleEn: String,
    val titleAr: String,
    val titleArz: String,
)

@Entity(
    tableName = "question",
    primaryKeys = ["quizId", "id"],
    foreignKeys = [
        ForeignKey(
            entity = QuizEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("quizId")],
)
data class QuestionEntity(
    val quizId: String,
    val id: String,
    val position: Int,
    val type: String,
    val promptEn: String,
    val promptAr: String,
    val promptArz: String,
    val explanationEn: String?,
    val explanationAr: String?,
    val explanationArz: String?,
    val correctOptionIds: String,
)

@Entity(
    tableName = "question_option",
    primaryKeys = ["quizId", "questionId", "id"],
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["quizId", "id"],
            childColumns = ["quizId", "questionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["quizId", "questionId"])],
)
data class QuestionOptionEntity(
    val quizId: String,
    val questionId: String,
    val id: String,
    val position: Int,
    val textEn: String,
    val textAr: String,
    val textArz: String,
)

/**
 * A practice run. No foreign key to content: a retired quiz must not delete the record that a
 * learner practised it.
 */
@Entity(
    tableName = "practice_session",
    indices = [Index("quizId"), Index("lessonId"), Index("startedAt")],
)
data class PracticeSessionEntity(
    @PrimaryKey val id: String,
    val quizId: String,
    val lessonId: String,
    val subjectId: String,
    val startedAt: Long,
    val completedAt: Long?,
    val questionCount: Int,
    val correctCount: Int,
    val status: String,
)

/**
 * One answer. The unique index on (sessionId, questionId) is the duplicate-submit guard: a
 * repeated tap, a replayed callback or a recomposition cannot record a second answer for the
 * same question in the same session.
 */
@Entity(
    tableName = "attempt",
    indices = [
        Index(value = ["sessionId", "questionId"], unique = true),
        Index("questionId"),
        Index("unitId"),
        Index("answeredAt"),
        Index("localDate"),
    ],
)
data class AttemptEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val questionId: String,
    val quizId: String,
    val lessonId: String,
    val subjectId: String,
    val unitId: String?,
    val selectedOptionId: String,
    val isCorrect: Boolean,
    val answeredAt: Long,
    /** Local calendar day at the moment of answering, so day grouping survives timezone changes. */
    val localDate: String,
    val contentVersion: String,
    val attemptIndex: Int,
)

/**
 * A finished challenge attempt.
 *
 * Only finished attempts are written (D-023): an attempt whose process died is discarded rather
 * than resumed, so there is deliberately no "in progress" row to find and pick up. What is stored
 * is the result, because mastery and progress have to survive the app being closed.
 *
 * The counts are stored rather than derived from the questions, so a later content update that
 * changes a question cannot rewrite what the learner already scored.
 */
@Entity(tableName = "challenge_attempt")
data class ChallengeAttemptEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val subjectId: String,
    /** [ChallengeKind] name: TIMED or MASTERY. */
    val kind: String,
    val startedAt: Long,
    val finishedAt: Long,
    val limitSeconds: Int,
    val elapsedSeconds: Int,
    val questionCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    /** Whether this attempt met the mastery threshold, false for timed challenges. */
    val masteryMet: Boolean,
)

@Entity(tableName = "lesson_completion")
data class LessonCompletionEntity(
    @PrimaryKey val lessonId: String,
    val firstCompletedAt: Long,
    val lastCompletedAt: Long,
    val completionCount: Int,
)

/**
 * Append-only XP ledger. Entries are never updated; corrections would be explicit reversal
 * entries. With unapproved reward rules nothing is written here, and the table exists so the
 * approved policy can be switched on without a migration.
 */
@Entity(tableName = "progress_event", indices = [Index("occurredAt"), Index("type")])
data class ProgressEventEntity(
    @PrimaryKey val eventId: String,
    val type: String,
    val sourceId: String,
    val xpDelta: Int,
    val rulesVersion: String,
    val occurredAt: Long,
    val localDate: String,
)

@Entity(tableName = "badge_award")
data class BadgeAwardEntity(
    @PrimaryKey val badgeId: String,
    val rulesVersion: String,
    val awardedAt: Long,
    val qualifyingEventId: String?,
)

/** Small key/value store for app-level flags that are not learner preferences. */
@Entity(tableName = "app_setting")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)
