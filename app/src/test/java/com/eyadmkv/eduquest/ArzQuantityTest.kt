package com.eyadmkv.eduquest

import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.core.localization.ArzQuantity
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Every counted noun in Egyptian Arabic must change shape with the count.
 *
 * ICU has no plural rules for arz, so before this the plural resource answered "other" for every
 * count and a learner saw the singular noun after 3, 5 and 7 alike. The assertion is deliberately
 * about shape rather than wording: five must not read the same as one, and must not read the same
 * as eleven, for every resource the app shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
class ArzQuantityTest {

    private val resources get() =
        ApplicationProvider.getApplicationContext<android.content.Context>().resources

    private val pluralResources = listOf(
        "noun_lessons_completed" to com.eyadmkv.eduquest.R.plurals.noun_lessons_completed,
        "noun_questions_answered" to com.eyadmkv.eduquest.R.plurals.noun_questions_answered,
        "noun_days_active" to com.eyadmkv.eduquest.R.plurals.noun_days_active,
        "plurals_days" to com.eyadmkv.eduquest.R.plurals.plurals_days,
        "plurals_lessons" to com.eyadmkv.eduquest.R.plurals.plurals_lessons,
        "plurals_answers" to com.eyadmkv.eduquest.R.plurals.plurals_answers,
        "plurals_questions" to com.eyadmkv.eduquest.R.plurals.plurals_questions,
        "plurals_sessions" to com.eyadmkv.eduquest.R.plurals.plurals_sessions,
    )

    @Test
    fun everyCountedNounChangesWithTheCount() {
        for ((name, res) in pluralResources) {
            val one = ArzQuantity.text(res, 1, resources)
            val five = ArzQuantity.text(res, 5, resources)
            val eleven = ArzQuantity.text(res, 11, resources)
            println("$name: 1=$one 5=$five 11=$eleven")
            assertNotEquals("$name should not use the singular for five", one, five)
            assertNotEquals("$name should not use the plural for eleven", five, eleven)
        }
    }

    @Test
    fun theCategoriesAreTheArabicOnes() {
        assertEquals(ArzQuantity.Category.ONE, ArzQuantity.category(1))
        assertEquals(ArzQuantity.Category.TWO, ArzQuantity.category(2))
        assertEquals(ArzQuantity.Category.FEW, ArzQuantity.category(5))
        assertEquals(ArzQuantity.Category.FEW, ArzQuantity.category(10))
        assertEquals(ArzQuantity.Category.OTHER, ArzQuantity.category(11))
        assertEquals(ArzQuantity.Category.OTHER, ArzQuantity.category(100))
    }
}
