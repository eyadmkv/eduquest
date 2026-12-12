package com.eyadmkv.eduquest

import android.icu.text.Bidi
import android.icu.text.PluralRules
import android.icu.util.ULocale
import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.core.localization.Digits
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Two questions the eye cannot settle, answered by the platform instead.
 *
 * 1. A fraction of Arabic-Indic digits: does the run display with its first digit on the left?
 * 2. Egyptian Arabic and the number five: does ICU resolve a quantity at all, or fall back to the
 *    root rules that only know one and other?
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class ArabicNumeralsTest {

    private fun visualOrder(text: String): String {
        val bidi = Bidi(text, Bidi.DIRECTION_RIGHT_TO_LEFT)
        val levels = bidi.getLevels()
        val order = Array<Any>(text.length) { it }
        Bidi.reorderVisually(levels, 0, order, 0, text.length)
        return order.joinToString("") { text[it as Int].toString() }
    }

    @Test
    fun arabicFractionDisplaysWithItsFirstDigitOnTheLeft() {
        val fraction = "\u0663/\u0664"
        assertEquals(
            "UAX#9 puts Arabic-Indic digits at an even level inside RTL, so the run reads ٣/٤",
            fraction,
            visualOrder(fraction),
        )
    }

    @Test
    fun egyptianArabicHasNoFewQuantity() {
        val rules = PluralRules.forLocale(ULocale("arz"))
        // What ICU says for 5 in arz, and for comparison in MSA.
        println("arz/5 = " + rules.select(5.0) + " | ar/5 = " + PluralRules.forLocale(ULocale("ar")).select(5.0))
        assertEquals(
            "arz has no CLDR plural rules of its own, so five resolves to other",
            PluralRules.KEYWORD_OTHER,
            rules.select(5.0),
        )
    }

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
    fun egyptianMinutesUseTheEgyptianPluralWordForFive() {
        val arz = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val text = com.eyadmkv.eduquest.core.localization.MinuteText.of(5, "arz", arz.resources)
        println("arz five minutes = $text")
        // Egyptian is دقايق, with a ي and no hamza. The MSA word inside an Egyptian sentence is
        // exactly the kind of mistake that hides, so it is asserted rather than eyeballed.
        assertEquals("\u0665 دقايق", text)
    }

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
    fun egyptianResourcesReturnTheOtherFormForFive() {
        val arz = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val five = Digits.of(5, "arz")
        val viaArz = arz.resources.getQuantityString(
            com.eyadmkv.eduquest.R.plurals.plurals_minutes,
            5,
            five,
        )
        println("arz quantity for 5 = $viaArz")
        assertEquals("٥ دقيقة", viaArz)
    }
}
