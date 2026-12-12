package com.eyadmkv.eduquest.domain

import com.eyadmkv.eduquest.domain.rules.OptionOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OptionOrderTest {

    private val options = listOf("a", "b", "c", "d")

    @Test
    fun theSameQuestionInTheSameSessionKeepsItsOrder() {
        val first = OptionOrder.apply("session-1", "q1", options)
        repeat(20) { assertEquals(first, OptionOrder.apply("session-1", "q1", options)) }
    }

    @Test
    fun shufflingNeverLosesOrDuplicatesAnOption() {
        val ordered = OptionOrder.apply("session-1", "q1", options)
        assertEquals(options.toSet(), ordered.toSet())
        assertEquals(options.size, ordered.size)
    }

    @Test
    fun aDifferentSessionUsuallyGetsADifferentOrder() {
        val different = (1..50).count { i ->
            OptionOrder.apply("session-$i", "q1", options) != options
        }
        assertTrue("a new session should not repeat the pack order, got $different/50", different >= 40)
    }

    /**
     * The point of the shuffle: the correct answer stops living in one position. Over 800
     * questions the authored order puts it second 64.8% of the time; shuffled, every position
     * should land near a quarter and none should dominate.
     */
    @Test
    fun theCorrectAnswerLandsInEveryPositionAcrossManyQuestions() {
        val counts = IntArray(4)
        repeat(800) { i ->
            val correct = "b" // the authored second position, the biased one
            val ordered = OptionOrder.apply("session-x", "q$i", options)
            counts[ordered.indexOf(correct)]++
        }
        val share = counts.map { it / 800.0 }
        share.forEach { assertTrue("position share $it should stay near a quarter", it in 0.18..0.32) }
    }

    @Test
    fun aSingleOptionQuestionIsUntouched() {
        assertEquals(listOf("a"), OptionOrder.apply("s", "q", listOf("a")))
    }
}
