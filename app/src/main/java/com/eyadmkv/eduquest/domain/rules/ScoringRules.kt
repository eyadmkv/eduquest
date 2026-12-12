package com.eyadmkv.eduquest.domain.rules

import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.Score

/**
 * Scoring for practice activities.
 *
 * Deterministic and free of Android types so it can be unit tested directly. One correct
 * option is expected for `single_choice`; a question whose key contains more than one option
 * is rejected by content validation rather than silently treated as multi-answer.
 */
object ScoringRules {

    fun isCorrect(question: Question, selectedOptionId: String?): Boolean {
        if (selectedOptionId == null) return false
        return selectedOptionId in question.correctOptionIds
    }

    fun score(correct: Int, total: Int): Score {
        require(total >= 0) { "total must not be negative" }
        require(correct in 0..total) { "correct must be between 0 and total" }
        return Score(correct = correct, total = total)
    }

    /**
     * A selection is submittable only when it names an option that belongs to the question.
     * This is what stops a stale or tampered selection from being recorded as an attempt.
     */
    fun isValidSelection(question: Question, selectedOptionId: String?): Boolean {
        if (selectedOptionId == null) return false
        return question.options.any { it.id == selectedOptionId }
    }
}
