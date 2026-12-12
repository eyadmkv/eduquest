package com.eyadmkv.eduquest.domain.rules

import com.eyadmkv.eduquest.domain.model.LocalizedText
import java.time.LocalDate

/**
 * Progression rule surfaces.
 *
 * GAMIFICATION.md gates every numeric reward on an owner decision (OD-004). The architecture
 * is therefore built as explicit, testable interfaces with the approved-by-default
 * implementations answering "no value approved" — the app awards nothing rather than
 * inventing numbers. When the owner approves a policy, a new implementation of these
 * interfaces is registered in [ProgressionRules] and nothing in the UI has to change.
 */

enum class XpEventType {
    FIRST_CORRECT_ANSWER,
    CORRECT_AFTER_RETRY,
    LESSON_COMPLETION,
    QUIZ_COMPLETION,
    DAILY_GOAL,
}

/** Facts a rule may use. Deliberately narrow: no learner identity, no free text. */
data class XpContext(
    val questionId: String? = null,
    val lessonId: String? = null,
    val quizId: String? = null,
    val attemptIndex: Int = 1,
    val isFirstAttemptForQuestion: Boolean = true,
)

interface XpRuleSet {
    val version: String
    val isApproved: Boolean

    /** XP for one event, or null when no value has been approved for it. */
    fun xpFor(type: XpEventType, context: XpContext): Int?
}

/**
 * The shipped default. Every value is unapproved, so every event resolves to null and the XP
 * ledger stays empty. This is the honest state of the product, not a placeholder to be filled
 * with guesses.
 */
object UnapprovedXpRules : XpRuleSet {
    override val version: String = "draft-0-unapproved"
    override val isApproved: Boolean = false
    override fun xpFor(type: XpEventType, context: XpContext): Int? = null
}

interface LevelCurve {
    val version: String
    val isApproved: Boolean

    /** Level for a non-negative XP total, or null when no curve is approved. */
    fun levelFor(xp: Int): Int?

    /** XP accumulated inside the current level. */
    fun xpIntoLevel(xp: Int): Int?

    /** XP needed to finish the current level, or null when there is no next level. */
    fun xpForNextLevel(xp: Int): Int?
}

object UnapprovedLevelCurve : LevelCurve {
    override val version: String = "draft-0-unapproved"
    override val isApproved: Boolean = false
    override fun levelFor(xp: Int): Int? = null
    override fun xpIntoLevel(xp: Int): Int? = null
    override fun xpForNextLevel(xp: Int): Int? = null
}

/**
 * A cumulative-threshold curve.
 *
 * This implementation exists so the boundary behaviour can be tested and so an approved
 * table can be dropped in later. [thresholds] is cumulative: index 0 is the XP at which level
 * 1 starts, which must be 0. It is monotonic by construction (validated in the constructor).
 */
class ThresholdLevelCurve(
    private val thresholds: List<Int>,
    override val version: String,
    override val isApproved: Boolean = true,
) : LevelCurve {

    init {
        require(thresholds.isNotEmpty()) { "thresholds must not be empty" }
        require(thresholds.first() == 0) { "the first threshold must be 0" }
        require(thresholds.zipWithNext().all { (a, b) -> b > a }) { "thresholds must be strictly increasing" }
    }

    override fun levelFor(xp: Int): Int {
        require(xp >= 0) { "xp must not be negative" }
        var level = 1
        thresholds.forEachIndexed { index, threshold -> if (xp >= threshold) level = index + 1 }
        return level
    }

    override fun xpIntoLevel(xp: Int): Int {
        val level = levelFor(xp)
        return xp - thresholds[level - 1]
    }

    override fun xpForNextLevel(xp: Int): Int? {
        val level = levelFor(xp)
        val next = thresholds.getOrNull(level) ?: return null
        return next - xp
    }
}

/** Evidence a badge rule may inspect. Activity counts, never identity. */
data class BadgeEvidence(
    val lessonsCompleted: Int,
    val questionsAnswered: Int,
    val correctAnswers: Int,
    val distinctQuestionsPractised: Int,
    val activeDays: Int,
    val perfectQuizzes: Int = 0,
    val currentStreak: Int = 0,
)

sealed interface BadgeCriteria {
    data class LessonsCompleted(val atLeast: Int) : BadgeCriteria
    data class DistinctQuestionsPractised(val atLeast: Int) : BadgeCriteria
    data class ActiveDays(val atLeast: Int) : BadgeCriteria

    /** Accuracy badges require a minimum number of answers so a single lucky answer never qualifies. */
    data class Accuracy(val atLeastPercent: Int, val minimumAnswers: Int) : BadgeCriteria

    /** Practices finished with every question right. */
    data class PerfectQuizzes(val atLeast: Int) : BadgeCriteria

    /** Consecutive days ending today on which a lesson was finished. */
    data class StreakDays(val atLeast: Int) : BadgeCriteria
}

data class BadgeDefinition(
    val id: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val criteria: BadgeCriteria,
)

interface BadgeCatalogue {
    val version: String
    val isApproved: Boolean
    val badges: List<BadgeDefinition>
}

/**
 * The shipped catalogue is intentionally empty: the initial badge list and thresholds are an
 * owner decision (GAMIFICATION.md). No badge can be awarded, and the UI says so instead of
 * showing locked badges that imply a rule exists.
 */
object UnapprovedBadgeCatalogue : BadgeCatalogue {
    override val version: String = "draft-0-unapproved"
    override val isApproved: Boolean = false
    override val badges: List<BadgeDefinition> = emptyList()
}

class BadgeEvaluator(private val catalogue: BadgeCatalogue = ProgressionRules.badgeCatalogue) {

    fun evaluate(evidence: BadgeEvidence): List<BadgeDefinition> {
        if (!catalogue.isApproved) return emptyList()
        return catalogue.badges.filter { it.criteria.isMetBy(evidence) }
    }

    private fun BadgeCriteria.isMetBy(evidence: BadgeEvidence): Boolean = when (this) {
        is BadgeCriteria.LessonsCompleted -> evidence.lessonsCompleted >= atLeast
        is BadgeCriteria.DistinctQuestionsPractised -> evidence.distinctQuestionsPractised >= atLeast
        is BadgeCriteria.ActiveDays -> evidence.activeDays >= atLeast
        is BadgeCriteria.PerfectQuizzes -> evidence.perfectQuizzes >= atLeast
        is BadgeCriteria.StreakDays -> evidence.currentStreak >= atLeast
        is BadgeCriteria.Accuracy ->
            evidence.questionsAnswered >= minimumAnswers &&
                (if (evidence.questionsAnswered == 0) 0 else evidence.correctAnswers * 100 / evidence.questionsAnswered) >= atLeastPercent
    }
}

interface StreakPolicy {
    val version: String
    val isApproved: Boolean

    /**
     * Length of the current run of qualifying days ending at [today], or null when no policy
     * has been approved. A missed day never subtracts anything; it only ends the run.
     */
    fun currentRun(qualifyingDays: List<LocalDate>, today: LocalDate): Int?
}

object UnapprovedStreakPolicy : StreakPolicy {
    override val version: String = "draft-0-unapproved"
    override val isApproved: Boolean = false
    override fun currentRun(qualifyingDays: List<LocalDate>, today: LocalDate): Int? = null
}

/**
 * A calendar-day run, parameterised so the approved policy can be expressed without new code.
 * [graceDays] > 0 models a documented grace mechanism; the default of 0 means a missed day ends
 * the run, which is the least surprising reading of "streak" and the one the product rules
 * describe. This class is a test fixture until a policy is approved.
 */
class CalendarStreakPolicy(
    private val graceDays: Int = 0,
    override val version: String = "fixture",
    override val isApproved: Boolean = false,
) : StreakPolicy {

    override fun currentRun(qualifyingDays: List<LocalDate>, today: LocalDate): Int {
        val days = qualifyingDays.toSortedSet()
        if (days.isEmpty()) return 0
        var run = 0
        var cursor = if (days.contains(today)) today else today.minusDays(1)
        var missed = 0
        while (true) {
            if (days.contains(cursor)) {
                run++
                missed = 0
                cursor = cursor.minusDays(1)
            } else {
                missed++
                if (missed > graceDays) break
                cursor = cursor.minusDays(1)
            }
            if (cursor.isBefore(days.first())) break
        }
        return run
    }
}

/**
 * The single place the app reads progression policy from.
 *
 * XP values and the level curve are the owner's approved policy (2026-12-12). Badges are still
 * the unapproved catalogue until their evidence is wired, and the UI renders that state from
 * [isApproved].
 */
object ProgressionRules {
    val xpRules: XpRuleSet = ApprovedXpRules
    val levelCurve: LevelCurve = FlatLevelCurve()
    val badgeCatalogue: BadgeCatalogue = ApprovedBadgeCatalogue
    val streakPolicy: StreakPolicy = ApprovedStreakPolicy

    val anyRuleUnapproved: Boolean
        get() = !xpRules.isApproved || !levelCurve.isApproved || !badgeCatalogue.isApproved || !streakPolicy.isApproved
}

/**
 * The owner's approved XP policy, agreed on 2026-12-12:
 * 10 XP for each correct answer, 20 XP for completing a lesson, and nothing for a lesson that
 * was already completed. A replay pays nothing because the ledger key is the question or the
 * lesson, so a second correct answer on the same question and a second completion of the same
 * lesson both hit an existing row and write nothing.
 */
object ApprovedXpRules : XpRuleSet {
    override val version: String = "v1-owner-2026-12-12"

    override val isApproved: Boolean = true

    override fun xpFor(type: XpEventType, context: XpContext): Int? = when (type) {
        XpEventType.FIRST_CORRECT_ANSWER -> XP_PER_CORRECT_ANSWER
        XpEventType.CORRECT_AFTER_RETRY -> XP_PER_CORRECT_ANSWER
        XpEventType.LESSON_COMPLETION -> XP_PER_LESSON
        XpEventType.QUIZ_COMPLETION -> null
        XpEventType.DAILY_GOAL -> null
    }

    const val XP_PER_CORRECT_ANSWER: Int = 10
    const val XP_PER_LESSON: Int = 20
}

/**
 * One level every [xpPerLevel] XP, flat, with no curve. Level 1 starts at 0 XP, so a learner
 * with 0 XP is level 1 with 100 to go, and 100 XP is level 2.
 */
class FlatLevelCurve(private val xpPerLevel: Int = 100) : LevelCurve {

    init {
        require(xpPerLevel > 0) { "xpPerLevel must be positive" }
    }

    override val version: String = "v1-owner-2026-12-12-flat-$xpPerLevel"
    override val isApproved: Boolean = true

    override fun levelFor(xp: Int): Int {
        require(xp >= 0) { "xp must not be negative" }
        return xp / xpPerLevel + 1
    }

    override fun xpIntoLevel(xp: Int): Int {
        require(xp >= 0) { "xp must not be negative" }
        return xp % xpPerLevel
    }

    override fun xpForNextLevel(xp: Int): Int {
        require(xp >= 0) { "xp must not be negative" }
        return xpPerLevel - xp % xpPerLevel
    }
}

/** The owner's streak rule: a qualifying day is a day on which a lesson was finished. */
object ApprovedStreakPolicy : StreakPolicy {
    override val version: String = "v1-owner-2026-12-12"
    override val isApproved: Boolean = true
    override fun currentRun(qualifyingDays: List<LocalDate>, today: LocalDate): Int =
        CalendarStreakPolicy(graceDays = 0, version = version, isApproved = true)
            .currentRun(qualifyingDays, today)
}

/**
 * The four badges the owner named on 2026-12-12: the first lesson, ten lessons, a perfect quiz,
 * and a seven-day streak. Every badge states its own criterion in the UI, so a learner can always
 * see why one is locked.
 */
object ApprovedBadgeCatalogue : BadgeCatalogue {
    override val version: String = "v1-owner-2026-12-12"
    override val isApproved: Boolean = true

    val firstLesson = BadgeDefinition(
        id = "badge.first-lesson",
        title = LocalizedText("First lesson", "أول درس", "أول درس"),
        description = LocalizedText(
            "Finish your first lesson.",
            "أكمل درسك الأول.",
            "خلّص أول درس ليك.",
        ),
        criteria = BadgeCriteria.LessonsCompleted(atLeast = 1),
    )

    val tenLessons = BadgeDefinition(
        id = "badge.ten-lessons",
        title = LocalizedText("Ten lessons", "عشرة دروس", "عشر دروس"),
        description = LocalizedText(
            "Finish ten lessons.",
            "أكمل عشرة دروس.",
            "خلّص عشر دروس.",
        ),
        criteria = BadgeCriteria.LessonsCompleted(atLeast = 10),
    )

    val perfectQuiz = BadgeDefinition(
        id = "badge.perfect-quiz",
        title = LocalizedText("Perfect practice", "تدريب كامل", "تدريب كامل"),
        description = LocalizedText(
            "Answer every question in one practice correctly.",
            "أجب إجابةً صحيحة عن كل أسئلة تدريب واحد.",
            "جاوب على كل أسئلة تدريب واحد صح.",
        ),
        criteria = BadgeCriteria.PerfectQuizzes(atLeast = 1),
    )

    val sevenDayStreak = BadgeDefinition(
        id = "badge.seven-day-streak",
        title = LocalizedText("Seven-day streak", "سبعة أيام متتابعة", "سبع أيام ورا بعض"),
        description = LocalizedText(
            "Finish a lesson on seven days in a row.",
            "أكمل درسًا في سبعة أيام متتالية.",
            "خلّص درس في سبع أيام ورا بعض.",
        ),
        criteria = BadgeCriteria.StreakDays(atLeast = 7),
    )

    override val badges: List<BadgeDefinition> = listOf(firstLesson, tenLessons, perfectQuiz, sevenDayStreak)
}
