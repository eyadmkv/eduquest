package com.eyadmkv.eduquest.domain

import com.eyadmkv.eduquest.data.content.ContentPackValidator
import com.eyadmkv.eduquest.data.content.ErrorCodes
import com.eyadmkv.eduquest.data.content.PackSource
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.QuestionOption
import com.eyadmkv.eduquest.domain.model.QuestionType
import com.eyadmkv.eduquest.domain.model.TopicProgress
import com.eyadmkv.eduquest.domain.rules.BadgeEvaluator
import com.eyadmkv.eduquest.domain.rules.CalendarStreakPolicy
import com.eyadmkv.eduquest.domain.rules.ProgressionRules
import com.eyadmkv.eduquest.domain.rules.ReviewSuggestionRules
import com.eyadmkv.eduquest.domain.rules.ScoringRules
import com.eyadmkv.eduquest.domain.rules.ThresholdLevelCurve
import com.eyadmkv.eduquest.domain.rules.XpAwarder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Scoring is deterministic and free of Android types, so it is tested directly. */
class ScoringRulesTest {

    private fun question(correct: Set<String>) = Question(
        id = "q1",
        position = 0,
        type = QuestionType.SINGLE_CHOICE,
        prompt = LocalizedText("p", "p", "p"),
        options = listOf(
            QuestionOption("a", LocalizedText("a", "a", "a")),
            QuestionOption("b", LocalizedText("b", "b", "b")),
        ),
        correctOptionIds = correct,
        explanation = null,
    )

    @Test
    fun correctOptionScores() {
        assertTrue(ScoringRules.isCorrect(question(setOf("a")), "a"))
        assertFalse(ScoringRules.isCorrect(question(setOf("a")), "b"))
    }

    @Test
    fun missingOrForeignSelectionIsRejected() {
        assertFalse(ScoringRules.isValidSelection(question(setOf("a")), null))
        assertFalse(ScoringRules.isValidSelection(question(setOf("a")), "z"))
        assertTrue(ScoringRules.isValidSelection(question(setOf("a")), "a"))
    }

    @Test
    fun scorePercentRoundsAndHandlesEmpty() {
        assertEquals(50, ScoringRules.score(1, 2).percent)
        assertEquals(0, ScoringRules.score(0, 0).percent)
        assertEquals(100, ScoringRules.score(4, 4).percent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun scoreRejectsImpossibleCounts() {
        ScoringRules.score(3, 2)
    }
}

/** Level boundaries are tested against a fixture curve, because no production curve is approved. */
class LevelCurveTest {

    private val curve = ThresholdLevelCurve(listOf(0, 100, 250, 500), version = "fixture")

    @Test
    fun levelBoundariesAreExact() {
        assertEquals(1, curve.levelFor(0))
        assertEquals(1, curve.levelFor(99))
        assertEquals(2, curve.levelFor(100))
        assertEquals(2, curve.levelFor(249))
        assertEquals(3, curve.levelFor(250))
        assertEquals(4, curve.levelFor(500))
        assertEquals(4, curve.levelFor(9_999))
    }

    @Test
    fun remainingXpToNextLevel() {
        assertEquals(100, curve.xpForNextLevel(0))
        assertEquals(1, curve.xpForNextLevel(99))
        assertEquals(150, curve.xpForNextLevel(100))
        assertNull(curve.xpForNextLevel(500))
    }

    @Test(expected = IllegalArgumentException::class)
    fun thresholdsMustStartAtZero() {
        ThresholdLevelCurve(listOf(10, 20), version = "bad")
    }

    @Test(expected = IllegalArgumentException::class)
    fun thresholdsMustIncrease() {
        ThresholdLevelCurve(listOf(0, 100, 100), version = "bad")
    }
}

/**
 * The shipped rule set is the owner-approved one. This test used to assert the opposite, that the
 * shipped rules were unapproved and awarded nothing, which was true before the values were agreed
 * and wrong the moment they were: it is the test that stopped an invented reward from shipping,
 * and it now stops an unapproved one from shipping instead.
 */
class ProgressionGateTest {

    @Test
    fun shippedRulesAreTheApprovedOnes() {
        assertTrue(ProgressionRules.xpRules.isApproved)
        val awarder = XpAwarder(ProgressionRules.xpRules)
        val answer = awarder.forCorrectAnswer(
            "q1", "l1", "z1", isFirstAttemptForQuestion = true, attemptIndex = 1,
        )
        assertNotNull("an approved rule set must award for a first correct answer", answer)
        assertNotNull("an approved rule set must award for a completed lesson", awarder.forLessonCompletion("l1"))
        assertTrue(ProgressionRules.levelCurve.isApproved)
        assertNotNull(ProgressionRules.levelCurve.levelFor(1000))
        assertTrue(ProgressionRules.badgeCatalogue.isApproved)
        assertTrue(
            "the approved catalogue defines badges",
            ProgressionRules.badgeCatalogue.badges.isNotEmpty(),
        )
        assertNotNull(ProgressionRules.streakPolicy.currentRun(listOf(LocalDate.now()), LocalDate.now()))
    }

    @Test
    fun streakFixtureEndsTheRunOnAMissedDay() {
        val policy = CalendarStreakPolicy(graceDays = 0)
        val today = LocalDate.of(2026, 12, 12)
        val days = listOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertEquals(3, policy.currentRun(days, today))
        assertEquals(0, policy.currentRun(emptyList(), today))
    }
}

class ReviewSuggestionRulesTest {

    private fun topic(id: String, attempts: Int, correct: Int) = TopicProgress(
        unitId = id,
        subjectId = "math",
        title = LocalizedText(id, id, id),
        subjectTitle = LocalizedText("Math", "Math", "Math"),
        questionsAnswered = attempts,
        correctAnswers = correct,
        distinctQuestionsPractised = attempts,
        questionsAvailable = 10,
        lastAttemptAt = 0L,
    )

    @Test
    fun needsEnoughEvidenceBeforeSuggesting() {
        val suggestions = ReviewSuggestionRules.suggestions(listOf(topic("u1", attempts = 4, correct = 0)))
        assertTrue(suggestions.isEmpty())
    }

    @Test
    fun suggestsLowAccuracyWithItsEvidence() {
        val suggestions = ReviewSuggestionRules.suggestions(
            listOf(topic("u1", attempts = 10, correct = 3), topic("u2", attempts = 10, correct = 9)),
        )
        assertEquals(1, suggestions.size)
        assertEquals("u1", suggestions.first().unitId)
        assertEquals(10, suggestions.first().basis.attempts)
        assertEquals(3, suggestions.first().basis.correct)
    }
}

/**
 * Content validation is tested against the bundled pack (must pass as a draft) and against
 * targeted corruptions (must be rejected, with the whole pack refused).
 */
class ContentPackValidatorTest {

    private val validator = ContentPackValidator()

    private fun bundledFiles(): MutableMap<String, String> {
        val root = File("src/main/assets/sample-pack")
        assertTrue("bundled pack must exist at ${root.absolutePath}", root.isDirectory)
        return PackSource.REQUIRED_FILES.associateWith { name ->
            File(root, name).readText()
        }.toMutableMap()
    }

    private fun source(files: Map<String, String>) = PackSource(
        files = files,
        assetPaths = setOf("assets/math-fraction-quarter.png"),
        totalBytes = files.values.sumOf { it.toByteArray().size.toLong() },
    )

    @Test
    fun bundledPackIsValidButNotPublishable() {
        val report = validator.validate(source(bundledFiles()))
        assertTrue(report.errors.joinToString("\n"), report.isValid)
        assertTrue(report.canInstall)
        assertFalse("sample content must never be publishable", report.isPublishable)
    }

    @Test
    fun unsupportedSchemaVersionIsRejected() {
        val files = bundledFiles()
        files[PackSource.MANIFEST] = files.getValue(PackSource.MANIFEST).replace("\"schemaVersion\": 1", "\"schemaVersion\": 7")
        val report = validator.validate(source(files))
        assertFalse(report.isValid)
        assertTrue(report.errors.any { it.code == ErrorCodes.UNSUPPORTED_SCHEMA })
    }

    @Test
    fun missingLocaleTextIsRejected() {
        val files = bundledFiles()
        files[PackSource.SUBJECTS] = files.getValue(PackSource.SUBJECTS).replace("\"arz\": \"الرياضيات\"", "\"arz\": \"  \"")
        val report = validator.validate(source(files))
        assertFalse(report.isValid)
        assertTrue(report.errors.any { it.code == ErrorCodes.INCOMPLETE_LOCALE })
    }

    @Test
    fun danglingReferenceIsRejected() {
        val files = bundledFiles()
        files[PackSource.LESSONS] = files.getValue(PackSource.LESSONS).replace("\"unitId\": \"math.prep1.fractions\"", "\"unitId\": \"math.missing\"")
        val report = validator.validate(source(files))
        assertFalse(report.isValid)
        assertTrue(report.errors.any { it.code == ErrorCodes.UNKNOWN_UNIT })
    }

    @Test
    fun twoCorrectOptionsInSingleChoiceIsRejected() {
        val files = bundledFiles()
        val quizzes = files.getValue(PackSource.QUIZZES)
        // Corrupt the first answer key to hold two options, whatever the JSON formatting is.
        val corrupted = quizzes.replaceFirst(Regex("\"correctOptionIds\":\\s*\\[\\s*\"a\"\\s*]"), "\"correctOptionIds\": [\"a\", \"b\"]")
        assertTrue("the corruption must change the file", corrupted != quizzes)
        files[PackSource.QUIZZES] = corrupted
        val report = validator.validate(source(files))
        assertFalse(report.isValid)
        assertTrue(report.errors.any { it.code == ErrorCodes.BAD_ANSWER_KEY })
    }

    @Test
    fun approvedPackWithUnresolvedRightsIsRejected() {
        val files = bundledFiles()
        files[PackSource.MANIFEST] = files.getValue(PackSource.MANIFEST).replace("\"contentReviewStatus\": \"draft\"", "\"contentReviewStatus\": \"approved\"")
        val report = validator.validate(source(files))
        assertFalse(report.isValid)
        assertTrue(report.errors.any { it.code == ErrorCodes.UNRESOLVED_PUBLISHED })
    }
    /**
     * Every pack bundled under assets/course is checked by the app's own validator.
     *
     * This is the test that matters for authored content: a Python re-implementation of the rules
     * can agree with itself and still disagree with what the app will accept.
     */
    @Test
    fun everyBundledCoursePackPassesTheRealValidator() {
        val root = File("src/main/assets/course")
        val packs = root.listFiles().orEmpty()
            .filter { it.isDirectory && File(it, PackSource.MANIFEST).isFile }
            .sortedBy { it.name }
        org.junit.Assume.assumeTrue("no course packs are bundled in this checkout", packs.isNotEmpty())

        val failures = packs.mapNotNull { dir ->
            val report = validator.validate(courseSource(dir))
            when {
                !report.isValid -> "${dir.name}: " + report.errors.joinToString("; ")
                !report.canInstall -> "${dir.name}: valid but not installable"
                else -> null
            }
        }
        assertTrue("bundled course packs failed validation:\n" + failures.joinToString("\n"), failures.isEmpty())

        // The counts, printed rather than asserted: a submission document that claims a number
        // has to be comparable against what the app actually installs, and a printed line is the
        // only way that comparison can be made by someone reading the run.
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        var totalUnits = 0
        var totalLessons = 0
        var totalQuestions = 0
        val lines = packs.map { dir ->
            val units = json.parseToJsonElement(File(dir, PackSource.UNITS).readText())
                .jsonArray.size
            val lessons = json.parseToJsonElement(File(dir, PackSource.LESSONS).readText())
                .jsonArray.size
            val questions = json.parseToJsonElement(File(dir, PackSource.QUIZZES).readText())
                .jsonArray.sumOf { quiz ->
                    quiz.jsonObject["questions"]?.jsonArray?.size ?: 0
                }
            totalUnits += units
            totalLessons += lessons
            totalQuestions += questions
            "${dir.name}: $units units, $lessons lessons, $questions questions"
        }
        println("BUNDLED PACKS: ${packs.size} packs, $totalUnits units, $totalLessons lessons, $totalQuestions questions")
        lines.forEach { println("  $it") }
    }

    /** Reads a course pack directory the way the app reads it from assets. */
    private fun courseSource(dir: File): PackSource {
        val files = PackSource.REQUIRED_FILES.associateWith { File(dir, it).readText() }.toMutableMap()
        val assetPaths = dir.walkTopDown()
            .filter { it.isFile }
            .map { it.relativeTo(dir).invariantSeparatorsPath }
            .filter { it.startsWith("assets/") }
            .toSet()
        return PackSource(
            files = files,
            assetPaths = assetPaths,
            totalBytes = files.values.sumOf { it.toByteArray().size.toLong() },
        )
    }
}

class LocalizedTextTest {

    @Test
    fun egyptianDoesNotFallBackToMsaSilently() {
        val text = LocalizedText(en = "Hello", ar = "مرحبا", arz = "")
        assertEquals("مرحبا", text.resolve("arz"))
        assertFalse(text.has("arz"))
    }

    @Test
    fun englishIsUsedForUnknownLocales() {
        assertEquals("Hello", LocalizedText("Hello", "مرحبا", "أهلا").resolve("fr"))
    }


}
