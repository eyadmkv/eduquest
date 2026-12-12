package com.eyadmkv.eduquest.domain.model

/**
 * Honest progress summary.
 *
 * Activity and accuracy are kept apart on purpose: the product rules forbid calling activity
 * "mastery". [topics] therefore reports practised questions and accuracy, and never a mastery
 * label, because the mastery definition is still an owner decision.
 */
data class ProgressSummary(
    val lessonsCompleted: Int,
    val lessonsStarted: Int,
    val questionsAnswered: Int,
    val correctAnswers: Int,
    val sessionsCompleted: Int,
    val activeDays: Int,
    val practiceDays: List<PracticeDay>,
    val topics: List<TopicProgress>,
    val reviewSuggestions: List<ReviewSuggestion>,
    /** Practices finished with every question right. Drives the perfect-quiz badge. */
    val perfectQuizzes: Int = 0,
    /** Consecutive days ending today on which a lesson was finished. Drives the streak badge. */
    val currentStreak: Int = 0,
) {
    val accuracyPercent: Int = if (questionsAnswered == 0) 0 else Math.round(correctAnswers * 100f / questionsAnswered)

    val hasActivity: Boolean = questionsAnswered > 0 || lessonsCompleted > 0
}

/** One calendar day of practice, for the activity strip. Dates are local ISO days. */
data class PracticeDay(
    val localDate: String,
    val attempts: Int,
    val correct: Int,
)

/**
 * Topic (unit) level progress.
 *
 * @param distinctQuestionsPractised how many different questions were answered, so a learner
 *   can see the difference between "answered the same question five times" and "practised
 *   five different questions".
 */
data class TopicProgress(
    val unitId: String,
    val subjectId: String,
    val title: LocalizedText,
    val subjectTitle: LocalizedText,
    val questionsAnswered: Int,
    val correctAnswers: Int,
    val distinctQuestionsPractised: Int,
    val questionsAvailable: Int,
    val lastAttemptAt: Long?,
) {
    val accuracyPercent: Int = if (questionsAnswered == 0) 0 else Math.round(correctAnswers * 100f / questionsAnswered)
    val hasEnoughEvidence: Boolean = questionsAnswered >= ReviewRuleDefaults.MIN_ATTEMPTS
}

/**
 * A review suggestion and the evidence behind it.
 *
 * The UI always renders [basis] with the suggestion. A suggestion a learner cannot explain is
 * a black box, and this product does not ship black boxes.
 */
data class ReviewSuggestion(
    val unitId: String,
    val subjectId: String,
    val title: LocalizedText,
    val subjectTitle: LocalizedText,
    val accuracyPercent: Int,
    val attempts: Int,
    val basis: ReviewBasis,
)

/**
 * Why a topic was suggested.
 *
 * @param attempts answers counted in the evidence window
 * @param correct answers correct in the same window
 * @param windowDays evidence window in days
 */
data class ReviewBasis(
    val attempts: Int,
    val correct: Int,
    val windowDays: Int,
)

/**
 * Thresholds used by review suggestions.
 *
 * These are implementation defaults chosen to be conservative, not approved product values.
 * They are recorded in DECISIONS.md as pending product review, and they only ever decide which
 * topic to *suggest* reviewing, never a score, a reward, or a level.
 */
object ReviewRuleDefaults {
    const val MIN_ATTEMPTS = 5
    const val ACCURACY_THRESHOLD_PERCENT = 70
    const val WINDOW_DAYS = 30
    const val MAX_SUGGESTIONS = 3
}
