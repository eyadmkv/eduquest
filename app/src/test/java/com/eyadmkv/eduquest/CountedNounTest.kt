package com.eyadmkv.eduquest

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The counted nouns on the Quests and Progress tiles, at the counts that change their shape.
 *
 * A number and a fixed label say "١ دروس مكتملة": the noun has to follow the count, so a count of
 * one takes the singular, two takes the dual, three to ten take the plural, and eleven takes the
 * form Arabic uses for many. Each language is asserted exactly, at 0, 1, 2, 3 and 11, because those
 * are the five counts that produce five different answers.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CountedNounTest {

    private val resources get() =
        ApplicationProvider.getApplicationContext<android.content.Context>().resources

    // Egyptian Arabic has no ICU plural rules, so the app picks its form itself; the test goes
    // through the same selector the screens use rather than the resource the platform would pick.
    private fun text(id: Int, count: Int): String =
        if (com.eyadmkv.eduquest.core.localization.ArzQuantity.applies(localeTag)) {
            com.eyadmkv.eduquest.core.localization.ArzQuantity.text(id, count, resources)
        } else {
            resources.getQuantityString(id, count, count)
        }

    private var localeTag: String = "en"

    private fun useLocale(tag: String) = apply { localeTag = tag }

    private fun assertAll(language: String, expected: Map<Int, List<String>>) {
        val ids = listOf(
            R.plurals.noun_lessons_completed,
            R.plurals.noun_questions_answered,
            R.plurals.noun_days_active,
        )
        for ((index, id) in ids.withIndex()) {
            for ((count, answers) in expected) {
                assertEquals(
                    "$language, count $count, plural #$index",
                    answers[index],
                    text(id, count),
                )
            }
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun englishFollowsTheCount() = useLocale("en").assertAll(
        "en",
        mapOf(
            0 to listOf("lessons completed", "questions answered", "active days"),
            1 to listOf("lesson completed", "question answered", "active day"),
            2 to listOf("lessons completed", "questions answered", "active days"),
            3 to listOf("lessons completed", "questions answered", "active days"),
            11 to listOf("lessons completed", "questions answered", "active days"),
        ),
    )

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun arabicFollowsTheCount() = useLocale("ar").assertAll(
        "ar",
        mapOf(
            0 to listOf("لا دروس مكتملة", "لا أسئلة تمت الإجابة عنها", "لا أيام نشاط"),
            1 to listOf("درس واحد مكتمل", "سؤال واحد تمت الإجابة عنه", "يوم واحد نشاط"),
            2 to listOf("درسان مكتملان", "سؤالان تمت الإجابة عنهما", "يوما نشاط"),
            3 to listOf("دروس مكتملة", "أسئلة تمت الإجابة عنها", "أيام نشاط"),
            11 to listOf("درسًا مكتملًا", "سؤالًا تمت الإجابة عنه", "يومًا من النشاط"),
        ),
    )

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
    fun egyptianFollowsTheCount() = useLocale("arz").assertAll(
        "arz",
        mapOf(
            0 to listOf("مفيش دروس خلصت", "مفيش أسئلة اتجاوبت", "مفيش أيام نشاط"),
            1 to listOf("درس واحد خلص", "سؤال واحد اتجاوب", "يوم واحد نشاط"),
            2 to listOf("درسين خلصوا", "سؤالين اتجاوبوا", "يومين نشاط"),
            3 to listOf("دروس خلصت", "أسئلة اتجاوبت", "أيام نشاط"),
            11 to listOf("درس خلص", "سؤال اتجاوب", "يوم نشاط"),
        ),
    )
}
