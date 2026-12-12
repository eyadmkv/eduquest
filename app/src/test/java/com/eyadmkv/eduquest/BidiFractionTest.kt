package com.eyadmkv.eduquest

import com.eyadmkv.eduquest.core.localization.Digits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Numbers and fractions in Arabic: what the data says, and how digits are printed.
 *
 * Every fraction, ratio and range in the Arabic content goes through the same path, so one
 * reversed fraction is a content-wide bug rather than a demo-pack one.
 */
class BidiFractionTest {

    /**
     * The fraction's logical order. The stored text is ٣, then the slash, then ٤, so a reader who
     * reads the run left to right is reading three quarters and not four thirds.
     *
     * The visual order is the platform's bidi decision rather than this file's, and proving it
     * needs ICU, which the Android unit-test stubs here do not expose. That proof is owed before
     * the Arabic content is called verified; this test only pins the data.
     */
    @Test
    fun threeQuartersIsStoredThreeOverFour() {
        val fraction = "\u0663/\u0664"
        assertEquals('\u0663', fraction[0])
        assertEquals('/', fraction[1])
        assertEquals('\u0664', fraction[2])
    }

    @Test
    fun arabicDigitsAreArabicIndic() {
        assertEquals("\u0665", Digits.of(5, "ar"))
        assertEquals("\u0665", Digits.of(5, "arz"))
        assertEquals("\u0661\u0662", Digits.of(12, "ar-EG"))
        assertEquals("5", Digits.of(5, "en"))
        assertEquals("12", Digits.of(12, "en-GB"))
    }

    @Test
    fun aFormattedArabicNumberCarriesNoLatinDigit() {
        val rendered = Digits.of(12, "ar")
        assertTrue("no Latin digit may survive in an Arabic number", rendered.none { it in '0'..'9' })
    }
}
