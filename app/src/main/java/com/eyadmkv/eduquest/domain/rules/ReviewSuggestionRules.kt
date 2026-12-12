package com.eyadmkv.eduquest.domain.rules

import com.eyadmkv.eduquest.domain.model.ReviewBasis
import com.eyadmkv.eduquest.domain.model.ReviewRuleDefaults
import com.eyadmkv.eduquest.domain.model.ReviewSuggestion
import com.eyadmkv.eduquest.domain.model.TopicProgress

/**
 * Transparent, local review suggestions (PRD FR-042/FR-043).
 *
 * A topic is suggested when the learner has answered at least
 * [ReviewRuleDefaults.MIN_ATTEMPTS] questions in it and accuracy is below
 * [ReviewRuleDefaults.ACCURACY_THRESHOLD_PERCENT]. Both numbers are shipped with the
 * suggestion so the learner can see the evidence, and the UI always renders it.
 *
 * This rule decides nothing about rewards, levels or mastery. It only answers "what is worth
 * practising next", and it says why.
 */
object ReviewSuggestionRules {

    fun suggestions(topics: List<TopicProgress>): List<ReviewSuggestion> =
        topics.asSequence()
            .filter { it.questionsAnswered >= ReviewRuleDefaults.MIN_ATTEMPTS }
            .filter { it.accuracyPercent < ReviewRuleDefaults.ACCURACY_THRESHOLD_PERCENT }
            .sortedWith(compareBy({ it.accuracyPercent }, { -it.questionsAnswered }))
            .take(ReviewRuleDefaults.MAX_SUGGESTIONS)
            .map { topic ->
                ReviewSuggestion(
                    unitId = topic.unitId,
                    subjectId = topic.subjectId,
                    title = topic.title,
                    subjectTitle = topic.subjectTitle,
                    accuracyPercent = topic.accuracyPercent,
                    attempts = topic.questionsAnswered,
                    basis = ReviewBasis(
                        attempts = topic.questionsAnswered,
                        correct = topic.correctAnswers,
                        windowDays = ReviewRuleDefaults.WINDOW_DAYS,
                    ),
                )
            }
            .toList()
}
