package com.eyadmkv.eduquest.domain.rules

import com.eyadmkv.eduquest.domain.model.LessonCompletion
import com.eyadmkv.eduquest.domain.model.Score

/**
 * One XP ledger entry proposed by the domain, before it reaches the database.
 *
 * [eventId] is derived from the event type, its source and the rules version, so the same
 * learning event delivered twice (a repeated tap, a process restart, a recomposition) maps to
 * the same primary key and the unique index makes the second write a no-op. Idempotency lives
 * in the identifier, not in a check-then-write race.
 */
data class XpAward(
    val eventId: String,
    val type: XpEventType,
    val sourceId: String,
    val xpDelta: Int,
    val rulesVersion: String,
)

/**
 * Converts learning events into ledger entries using the active [XpRuleSet].
 *
 * With the shipped unapproved rule set every call returns null and nothing is written. The
 * domain still runs the code path, so approving values later changes behaviour without
 * touching the learning flow.
 */
class XpAwarder(private val rules: XpRuleSet = ProgressionRules.xpRules) {

    fun forCorrectAnswer(
        questionId: String,
        lessonId: String?,
        quizId: String?,
        isFirstAttemptForQuestion: Boolean,
        attemptIndex: Int,
    ): XpAward? {
        val type = if (isFirstAttemptForQuestion) XpEventType.FIRST_CORRECT_ANSWER else XpEventType.CORRECT_AFTER_RETRY
        val context = XpContext(
            questionId = questionId,
            lessonId = lessonId,
            quizId = quizId,
            attemptIndex = attemptIndex,
            isFirstAttemptForQuestion = isFirstAttemptForQuestion,
        )
        // The key is the question, not the event type: a question pays once in its life. Without
        // that, the second correct answer on the same question in a later session would arrive as
        // CORRECT_AFTER_RETRY, get a different key, and pay again.
        return award(type, context, sourceId = questionId, keyType = "ANSWER")
    }

    fun forLessonCompletion(lessonId: String): XpAward? =
        award(XpEventType.LESSON_COMPLETION, XpContext(lessonId = lessonId), sourceId = lessonId)

    fun forQuizCompletion(quizId: String, score: Score): XpAward? =
        award(XpEventType.QUIZ_COMPLETION, XpContext(quizId = quizId), sourceId = quizId)

    private fun award(
        type: XpEventType,
        context: XpContext,
        sourceId: String,
        keyType: String = type.name,
    ): XpAward? {
        if (!rules.isApproved) return null
        val value = rules.xpFor(type, context) ?: return null
        if (value == 0) return null
        return XpAward(
            eventId = "${rules.version}:$keyType:$sourceId",
            type = type,
            sourceId = sourceId,
            xpDelta = value,
            rulesVersion = rules.version,
        )
    }

    /** Badge eligibility is derived, never stored as "progress toward a badge". */
    fun badgeEvidence(
        lessonsCompleted: Int,
        questionsAnswered: Int,
        correctAnswers: Int,
        distinctQuestions: Int,
        activeDays: Int,
    ) = BadgeEvidence(
        lessonsCompleted = lessonsCompleted,
        questionsAnswered = questionsAnswered,
        correctAnswers = correctAnswers,
        distinctQuestionsPractised = distinctQuestions,
        activeDays = activeDays,
    )

    companion object {
        /** Guards against double-counting a lesson that is already recorded as completed. */
        fun isNewCompletion(existing: LessonCompletion?): Boolean = existing == null
    }
}
