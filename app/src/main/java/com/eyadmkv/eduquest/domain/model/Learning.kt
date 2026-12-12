package com.eyadmkv.eduquest.domain.model

/** One learner's answer to one question, persisted with the content version it was answered against. */
data class Attempt(
    val id: String,
    val sessionId: String,
    val questionId: String,
    val subjectId: String,
    val unitId: String?,
    val lessonId: String?,
    val selectedOptionId: String,
    val isCorrect: Boolean,
    val answeredAt: Long,
    val contentVersion: String,
)

enum class SessionStatus { IN_PROGRESS, COMPLETED, ABANDONED }

data class PracticeSession(
    val id: String,
    val quizId: String,
    val lessonId: String,
    val subjectId: String,
    val startedAt: Long,
    val completedAt: Long?,
    val questionCount: Int,
    val correctCount: Int,
    val status: SessionStatus,
)

/**
 * Result of one question submission. Immutable, produced by the domain, rendered by the UI.
 *
 * `explanation` is null when the content has no explanation. The UI must not manufacture one:
 * showing a generic "well done" in the explanation slot would misrepresent authored content.
 */
data class AnswerFeedback(
    val questionId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
    val correctOptionIds: Set<String>,
    val explanation: LocalizedText?,
)

/** Deterministic score for one practice session. */
data class Score(
    val correct: Int,
    val total: Int,
) {
    val percent: Int = if (total <= 0) 0 else Math.round(correct * 100f / total)

    /** Accuracy is reported separately from completion: one correct answer is not mastery. */
    val isComplete: Boolean = total > 0 && correct >= 0
}

/** Per-lesson completion record. Revisiting a lesson does not erase the first completion. */
data class LessonCompletion(
    val lessonId: String,
    val firstCompletedAt: Long,
    val lastCompletedAt: Long,
    val completionCount: Int,
)

/** How far a learner has got in one lesson, as shown on subject lists. */
enum class LessonStatus { NOT_STARTED, IN_PROGRESS, COMPLETED }

data class LessonProgress(
    val lessonId: String,
    val status: LessonStatus,
    val attempts: Int,
    val correct: Int,
    val lastAttemptAt: Long?,
)
