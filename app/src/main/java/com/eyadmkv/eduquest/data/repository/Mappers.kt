package com.eyadmkv.eduquest.data.repository

import com.eyadmkv.eduquest.data.db.AttemptEntity
import com.eyadmkv.eduquest.data.db.ContentPackEntity
import com.eyadmkv.eduquest.data.db.LessonBlockEntity
import com.eyadmkv.eduquest.data.db.LessonCompletionEntity
import com.eyadmkv.eduquest.data.db.LessonEntity
import com.eyadmkv.eduquest.data.db.PracticeSessionEntity
import com.eyadmkv.eduquest.data.db.QuestionEntity
import com.eyadmkv.eduquest.data.db.QuestionOptionEntity
import com.eyadmkv.eduquest.data.db.QuizEntity
import com.eyadmkv.eduquest.data.db.SubjectEntity
import com.eyadmkv.eduquest.data.db.UnitEntity
import com.eyadmkv.eduquest.domain.model.Attempt
import com.eyadmkv.eduquest.domain.model.BlockType
import com.eyadmkv.eduquest.domain.model.CalloutTone
import com.eyadmkv.eduquest.domain.model.ContentPack
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LessonBlock
import com.eyadmkv.eduquest.domain.model.LessonCompletion
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.PracticeSession
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.QuestionOption
import com.eyadmkv.eduquest.domain.model.QuestionType
import com.eyadmkv.eduquest.domain.model.Quiz
import com.eyadmkv.eduquest.domain.model.ReviewStatus
import com.eyadmkv.eduquest.domain.model.SessionStatus
import com.eyadmkv.eduquest.domain.model.Subject
import com.eyadmkv.eduquest.domain.model.Unit
import kotlinx.serialization.json.Json

private val objectivesCodec = Json { ignoreUnknownKeys = true }

fun SubjectEntity.toDomain() = Subject(
    id = id,
    packId = packId,
    gradeId = gradeId,
    title = LocalizedText(titleEn, titleAr, titleArz),
    sortOrder = sortOrder,
    mascotKey = mascotKey,
    reviewStatus = ReviewStatus.parse(reviewStatus),
)

fun UnitEntity.toDomain() = Unit(
    id = id,
    subjectId = subjectId,
    title = LocalizedText(titleEn, titleAr, titleArz),
    sortOrder = sortOrder,
)

fun LessonEntity.toDomain(blocks: List<LessonBlockEntity> = emptyList(), quizId: String? = null): Lesson {
    val objectives: List<LocalizedText> = runCatching {
        val map: Map<String, List<String>> = objectivesCodec.decodeFromString<Map<String, List<String>>>(objectivesJson)
        val longest = map.values.maxOfOrNull { it.size } ?: 0
        (0 until longest).map { index ->
            LocalizedText(
                en = map["en"]?.getOrNull(index).orEmpty(),
                ar = map["ar"]?.getOrNull(index).orEmpty(),
                arz = map["arz"]?.getOrNull(index).orEmpty(),
            )
        }
    }.getOrDefault(emptyList())

    return Lesson(
        id = id,
        unitId = unitId,
        subjectId = subjectId,
        gradeId = gradeId,
        title = LocalizedText(titleEn, titleAr, titleArz),
        objectives = objectives,
        estimatedDurationSeconds = estimatedDurationSeconds,
        sortOrder = sortOrder,
        reviewStatus = ReviewStatus.parse(reviewStatus),
        contentVersion = contentVersion,
        blocks = blocks.map { it.toDomain() },
        quizId = quizId,
    )
}

fun LessonBlockEntity.toDomain() = LessonBlock(
    id = id,
    position = position,
    type = when (type) {
        "image" -> BlockType.IMAGE
        "callout" -> BlockType.CALLOUT
        else -> BlockType.TEXT
    },
    body = LocalizedText(bodyEn, bodyAr, bodyArz),
    alt = if (altEn == null && altAr == null && altArz == null) null else LocalizedText(altEn.orEmpty(), altAr.orEmpty(), altArz.orEmpty()),
    tone = tone?.let {
        when (it) {
            "warning" -> CalloutTone.WARNING
            "note" -> CalloutTone.NOTE
            else -> CalloutTone.TIP
        }
    },
    assetPath = assetPath,
)

fun QuestionEntity.toDomain(options: List<QuestionOptionEntity>): Question = Question(
    id = id,
    position = position,
    type = QuestionType.SINGLE_CHOICE,
    prompt = LocalizedText(promptEn, promptAr, promptArz),
    options = options.map { it.toDomain() },
    correctOptionIds = correctOptionIds.split(',').filter { it.isNotBlank() }.toSet(),
    explanation = if (explanationEn.isNullOrBlank() && explanationAr.isNullOrBlank() && explanationArz.isNullOrBlank()) {
        null
    } else {
        LocalizedText(explanationEn.orEmpty(), explanationAr.orEmpty(), explanationArz.orEmpty())
    },
)

fun QuestionOptionEntity.toDomain() = QuestionOption(id = id, text = LocalizedText(textEn, textAr, textArz))

fun QuizEntity.toDomain(questions: List<Question>): Quiz = Quiz(
    id = id,
    lessonId = lessonId,
    title = LocalizedText(titleEn, titleAr, titleArz),
    questions = questions,
)

fun AttemptEntity.toDomain() = Attempt(
    id = id,
    sessionId = sessionId,
    questionId = questionId,
    subjectId = subjectId,
    unitId = unitId,
    lessonId = lessonId,
    selectedOptionId = selectedOptionId,
    isCorrect = isCorrect,
    answeredAt = answeredAt,
    contentVersion = contentVersion,
)

fun PracticeSessionEntity.toDomain() = PracticeSession(
    id = id,
    quizId = quizId,
    lessonId = lessonId,
    subjectId = subjectId,
    startedAt = startedAt,
    completedAt = completedAt,
    questionCount = questionCount,
    correctCount = correctCount,
    status = runCatching { SessionStatus.valueOf(status) }.getOrDefault(SessionStatus.IN_PROGRESS),
)

fun LessonCompletionEntity.toDomain() = LessonCompletion(
    lessonId = lessonId,
    firstCompletedAt = firstCompletedAt,
    lastCompletedAt = lastCompletedAt,
    completionCount = completionCount,
)

fun ContentPackEntity.toDomain() = ContentPack(
    packId = packId,
    packVersion = packVersion,
    schemaVersion = schemaVersion,
    region = region,
    curriculumId = curriculumId,
    academicYear = academicYear,
    publisher = publisher,
    license = license,
    reviewStatus = ReviewStatus.parse(reviewStatus),
    locales = locales.split(',').filter { it.isNotBlank() },
    isSample = isSample,
    installedAt = installedAt,
    itemCount = itemCount,
    warningCount = warningCount,
    gradeIds = gradeIds.split(',').map { it.trim() }.filter { it.isNotBlank() },
    layoutVersion = layoutVersion,
)
