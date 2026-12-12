package com.eyadmkv.eduquest

import com.eyadmkv.eduquest.core.localization.BidiText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fractions in right-to-left text. The bug this guards: a slash between two Arabic-Indic numbers is
 * neutral, so the paragraph's direction ordered them and ١/٣ drew as ٣/١.
 */
class BidiTextTest {

    private val lri = "\u2066"
    private val pdi = "\u2069"

    @Test
    fun anArabicFractionIsIsolated() {
        assertEquals("${lri}١/٣$pdi", BidiText.isolateFractions("١/٣"))
    }

    @Test
    fun aLatinFractionIsIsolatedToo() {
        assertEquals("${lri}1/3$pdi", BidiText.isolateFractions("1/3"))
    }

    @Test
    fun theFractionKeepsItsPlaceInTheSentence() {
        assertEquals("أي كسر يكافئ ${lri}٣/٤$pdi؟", BidiText.isolateFractions("أي كسر يكافئ ٣/٤؟"))
    }

    @Test
    fun textWithoutAFractionIsUntouched() {
        assertEquals("الإعدادات", BidiText.isolateFractions("الإعدادات"))
        assertEquals("12 questions", BidiText.isolateFractions("12 questions"))
    }

    @Test
    fun everyFractionInALineIsIsolated() {
        val out = BidiText.isolateFractions("١/٢ و ٣/٤")
        assertTrue(out.contains("${lri}١/٢$pdi"))
        assertTrue(out.contains("${lri}٣/٤$pdi"))
    }
}
