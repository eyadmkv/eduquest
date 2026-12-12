package com.eyadmkv.eduquest.domain.rules

import kotlin.random.Random

/**
 * The order a question's options are shown in.
 *
 * The authored packs put the single correct option in the second position 64.8% of the time
 * across 800 questions, so a learner who always taps the second row scores two thirds without
 * reading. The order is therefore shuffled per session: stable while the learner is reading a
 * question, different the next time they practise it. Options carry their own ids and every
 * answer is recorded by id, so shuffling changes only what is on screen.
 */
object OptionOrder {

    /** Stable seed for one question in one session. Same inputs always give the same order. */
    fun seed(sessionId: String?, questionId: String): Long =
        ("${sessionId.orEmpty()}:$questionId").hashCode().toLong()

    fun <T> apply(sessionId: String?, questionId: String, options: List<T>): List<T> {
        if (options.size < 2) return options
        return options.shuffled(Random(seed(sessionId, questionId)))
    }
}
