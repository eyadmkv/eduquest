package com.eyadmkv.eduquest.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LearnerDao {

    @Query("SELECT * FROM learner_profile WHERE id = $SINGLETON_PROFILE_ID")
    fun profile(): Flow<LearnerProfileEntity?>

    @Query("SELECT * FROM learner_profile WHERE id = $SINGLETON_PROFILE_ID")
    suspend fun profileOnce(): LearnerProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: LearnerProfileEntity)

    @Query("SELECT * FROM learner_subject_preference WHERE selected = 1")
    fun selectedSubjects(): Flow<List<SubjectPreferenceEntity>>

    @Query("SELECT subjectId FROM learner_subject_preference WHERE selected = 1")
    suspend fun selectedSubjectIdsOnce(): List<String>

    @Query("SELECT * FROM learner_subject_preference")
    suspend fun allPreferencesOnce(): List<SubjectPreferenceEntity>

    @Upsert
    suspend fun upsertPreference(preference: SubjectPreferenceEntity)

    @Query("DELETE FROM learner_subject_preference WHERE subjectId = :subjectId")
    suspend fun deletePreference(subjectId: String)

    @Query("DELETE FROM learner_subject_preference")
    suspend fun clearPreferences()

    @Query("SELECT * FROM app_setting WHERE key = :key")
    suspend fun setting(key: String): AppSettingEntity?

    @Upsert
    suspend fun putSetting(setting: AppSettingEntity)
}

@Dao
interface ContentDao {

    @Query("SELECT * FROM content_pack ORDER BY installedAt DESC")
    fun packs(): Flow<List<ContentPackEntity>>

    @Query("SELECT * FROM content_pack ORDER BY installedAt DESC")
    suspend fun packsOnce(): List<ContentPackEntity>

    @Query("SELECT * FROM content_pack WHERE packId = :packId")
    suspend fun pack(packId: String): ContentPackEntity?

    @Upsert
    suspend fun upsertPack(pack: ContentPackEntity)

    /** Removing a pack cascades to its subjects, units, lessons, blocks, quizzes and options. */
    @Query("DELETE FROM content_pack WHERE packId = :packId")
    suspend fun deletePack(packId: String)

    /** Every subject on the device, grouped by pack by the caller: a pack is named for its subject. */
    @Query("SELECT * FROM subject ORDER BY packId, sortOrder, id")
    fun allSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subject WHERE gradeId = :gradeId ORDER BY sortOrder, id")
    fun subjectsForGrade(gradeId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subject WHERE gradeId = :gradeId ORDER BY sortOrder, id")
    suspend fun subjectsForGradeOnce(gradeId: String): List<SubjectEntity>

    @Query("SELECT * FROM subject WHERE id = :subjectId")
    fun subject(subjectId: String): Flow<SubjectEntity?>

    @Query("SELECT * FROM unit WHERE subjectId = :subjectId ORDER BY sortOrder, id")
    fun unitsForSubject(subjectId: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM unit WHERE subjectId = :subjectId ORDER BY sortOrder, id")
    suspend fun unitsForSubjectOnce(subjectId: String): List<UnitEntity>

    @Query("SELECT * FROM unit WHERE gradeId = :gradeId ORDER BY subjectId, sortOrder, id")
    fun unitsForGrade(gradeId: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM unit WHERE id = :unitId")
    fun unit(unitId: String): Flow<UnitEntity?>

    @Query("SELECT * FROM lesson WHERE unitId = :unitId ORDER BY sortOrder, id")
    fun lessonsForUnit(unitId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lesson WHERE subjectId = :subjectId ORDER BY sortOrder, id")
    fun lessonsForSubject(subjectId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lesson WHERE subjectId = :subjectId ORDER BY sortOrder, id")
    suspend fun lessonsForSubjectOnce(subjectId: String): List<LessonEntity>

    @Query("SELECT * FROM lesson WHERE gradeId = :gradeId ORDER BY subjectId, sortOrder, id")
    fun lessonsForGrade(gradeId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lesson WHERE id = :lessonId")
    fun lesson(lessonId: String): Flow<LessonEntity?>

    @Query("SELECT * FROM lesson WHERE id = :lessonId")
    suspend fun lessonOnce(lessonId: String): LessonEntity?

    @Query("SELECT * FROM lesson_block WHERE lessonId = :lessonId ORDER BY position")
    fun blocks(lessonId: String): Flow<List<LessonBlockEntity>>

    @Query("SELECT * FROM lesson_block WHERE lessonId = :lessonId ORDER BY position")
    suspend fun blocksOnce(lessonId: String): List<LessonBlockEntity>

    @Query("SELECT * FROM quiz WHERE lessonId = :lessonId ORDER BY id LIMIT 1")
    fun quizForLesson(lessonId: String): Flow<QuizEntity?>

    @Query("SELECT * FROM quiz WHERE lessonId = :lessonId ORDER BY id LIMIT 1")
    suspend fun quizForLessonOnce(lessonId: String): QuizEntity?

    @Query("SELECT * FROM quiz WHERE id = :quizId")
    suspend fun quizOnce(quizId: String): QuizEntity?

    @Query("SELECT * FROM question WHERE quizId = :quizId ORDER BY position, id")
    fun questions(quizId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM question WHERE quizId = :quizId ORDER BY position, id")
    suspend fun questionsOnce(quizId: String): List<QuestionEntity>

    @Query("SELECT * FROM question_option WHERE quizId = :quizId ORDER BY questionId, position")
    fun options(quizId: String): Flow<List<QuestionOptionEntity>>

    @Query("SELECT * FROM question_option WHERE quizId = :quizId ORDER BY questionId, position")
    suspend fun optionsOnce(quizId: String): List<QuestionOptionEntity>

    @Query(
        """
        SELECT COUNT(*) FROM question
        WHERE quizId IN (SELECT id FROM quiz WHERE lessonId = :lessonId)
        """,
    )
    suspend fun questionCountForLesson(lessonId: String): Int

    @Query("SELECT COUNT(*) FROM lesson WHERE subjectId = :subjectId")
    suspend fun lessonCountForSubject(subjectId: String): Int

    @Query("SELECT COUNT(*) FROM lesson WHERE unitId = :unitId")
    suspend fun lessonCountForUnit(unitId: String): Int

    @Query("SELECT COUNT(*) FROM subject")
    suspend fun subjectCount(): Int

    @Query(
        """
        SELECT lesson.unitId AS unitId, COUNT(*) AS count FROM question
        INNER JOIN quiz ON quiz.id = question.quizId
        INNER JOIN lesson ON lesson.id = quiz.lessonId
        GROUP BY lesson.unitId
        """,
    )
    suspend fun questionCountsByUnit(): List<UnitQuestionCount>

    @Query("SELECT unitId AS unitId, COUNT(*) AS count FROM lesson GROUP BY unitId")
    suspend fun lessonCountsByUnit(): List<UnitQuestionCount>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlocks(blocks: List<LessonBlockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(quizzes: List<QuizEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<QuestionOptionEntity>)

    /**
     * Replaces one pack's content in a single transaction: the old rows go first (cascading to
     * children), then the new ones land. Attempts are untouched because they carry no foreign
     * key into content.
     */
    @Transaction
    suspend fun replacePackContent(
        pack: ContentPackEntity,
        subjects: List<SubjectEntity>,
        units: List<UnitEntity>,
        lessons: List<LessonEntity>,
        blocks: List<LessonBlockEntity>,
        quizzes: List<QuizEntity>,
        questions: List<QuestionEntity>,
        options: List<QuestionOptionEntity>,
    ) {
        deletePack(pack.packId)
        upsertPack(pack)
        insertSubjects(subjects)
        insertUnits(units)
        insertLessons(lessons)
        insertBlocks(blocks)
        insertQuizzes(quizzes)
        insertQuestions(questions)
        insertOptions(options)
    }
}

/** Row shapes for progress aggregates. */
data class UnitAttemptStats(
    val unitId: String?,
    val subjectId: String,
    val attempts: Int,
    val correct: Int,
    val distinctQuestions: Int,
    val lastAttemptAt: Long?,
)

data class DailyAttemptStats(
    val localDate: String,
    val attempts: Int,
    val correct: Int,
)

data class LessonAttemptStats(
    val lessonId: String,
    val attempts: Int,
    val correct: Int,
    val lastAttemptAt: Long?,
)

data class UnitQuestionCount(
    val unitId: String,
    val count: Int,
)

@Dao
interface ProgressDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttempt(attempt: AttemptEntity): Long

    @Query("SELECT COUNT(*) FROM attempt WHERE sessionId = :sessionId AND questionId = :questionId")
    suspend fun attemptCount(sessionId: String, questionId: String): Int

    @Query("SELECT COUNT(*) FROM attempt WHERE questionId = :questionId")
    suspend fun totalAttemptsForQuestion(questionId: String): Int

    @Query("SELECT * FROM attempt WHERE sessionId = :sessionId ORDER BY answeredAt")
    fun attemptsForSession(sessionId: String): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempt WHERE sessionId = :sessionId ORDER BY answeredAt")
    suspend fun attemptsForSessionOnce(sessionId: String): List<AttemptEntity>

    @Query("SELECT * FROM attempt ORDER BY answeredAt DESC LIMIT :limit")
    fun recentAttempts(limit: Int): Flow<List<AttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChallengeAttempt(attempt: ChallengeAttemptEntity): Long

    @Query("SELECT * FROM challenge_attempt WHERE unitId = :unitId ORDER BY finishedAt DESC")
    fun challengeAttemptsForTopic(unitId: String): Flow<List<ChallengeAttemptEntity>>

    /** True once the topic has ever been mastered; mastery is kept even if a later run is worse. */
    @Query("SELECT COUNT(*) FROM challenge_attempt WHERE unitId = :unitId AND kind = 'MASTERY' AND masteryMet = 1")
    fun masteryCountForTopic(unitId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM challenge_attempt WHERE unitId = :unitId AND kind = 'TIMED'")
    fun timedAttemptCountForTopic(unitId: String): Flow<Int>

    @Upsert
    suspend fun upsertSession(session: PracticeSessionEntity)

    @Query("SELECT * FROM practice_session WHERE id = :sessionId")
    suspend fun session(sessionId: String): PracticeSessionEntity?

    @Query("SELECT * FROM practice_session WHERE id = :sessionId")
    fun sessionFlow(sessionId: String): Flow<PracticeSessionEntity?>

    @Query("SELECT * FROM practice_session WHERE status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    suspend fun latestUnfinishedSession(): PracticeSessionEntity?

    @Query(
        "SELECT COUNT(*) FROM practice_session WHERE status = 'COMPLETED' " +
            "AND questionCount > 0 AND correctCount = questionCount",
    )
    fun perfectSessionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM practice_session WHERE status = 'COMPLETED'")
    fun completedSessionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM attempt")
    fun totalAttempts(): Flow<Int>

    @Query("SELECT COUNT(*) FROM attempt WHERE isCorrect = 1")
    fun totalCorrect(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT questionId) FROM attempt")
    fun distinctQuestionsAttempted(): Flow<Int>

    /**
     * Questions the learner has actually answered in one topic, which is what "reviewed" means
     * for the challenge gates (D-020): a question counts once the learner has met it, not once it
     * merely exists in the pack.
     */
    @Query("SELECT COUNT(DISTINCT questionId) FROM attempt WHERE unitId = :unitId")
    fun reviewedQuestionCountInTopic(unitId: String): Flow<Int>

    /** The ids a timed challenge draws from, ordered so the draw is deterministic. */
    @Query("SELECT DISTINCT questionId FROM attempt WHERE unitId = :unitId ORDER BY questionId")
    fun reviewedQuestionIdsInTopic(unitId: String): Flow<List<String>>

    @Query("SELECT COUNT(DISTINCT localDate) FROM attempt")
    fun activeDayCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT localDate) FROM attempt WHERE answeredAt >= :since")
    fun activeDayCountSince(since: Long): Flow<Int>

    @Query(
        """
        SELECT localDate AS localDate, COUNT(*) AS attempts, SUM(isCorrect) AS correct
        FROM attempt
        WHERE answeredAt >= :since
        GROUP BY localDate
        ORDER BY localDate
        """,
    )
    fun dailyAttemptsSince(since: Long): Flow<List<DailyAttemptStats>>

    @Query(
        """
        SELECT unitId AS unitId, subjectId AS subjectId, COUNT(*) AS attempts, SUM(isCorrect) AS correct,
               COUNT(DISTINCT questionId) AS distinctQuestions, MAX(answeredAt) AS lastAttemptAt
        FROM attempt
        WHERE unitId IS NOT NULL AND answeredAt >= :since
        GROUP BY unitId, subjectId
        """,
    )
    fun unitAttemptsSince(since: Long): Flow<List<UnitAttemptStats>>

    @Query(
        """
        SELECT lessonId AS lessonId, COUNT(*) AS attempts, SUM(isCorrect) AS correct, MAX(answeredAt) AS lastAttemptAt
        FROM attempt
        GROUP BY lessonId
        """,
    )
    fun lessonAttempts(): Flow<List<LessonAttemptStats>>

    @Query("SELECT * FROM lesson_completion")
    fun completions(): Flow<List<LessonCompletionEntity>>

    /**
     * Lessons in one topic that the learner has finished, which is the mastery gate (D-021).
     * The join is on the lesson table rather than a stored count, so a completion for a lesson
     * that is no longer installed cannot count toward the gate.
     */
    @Query(
        "SELECT COUNT(*) FROM lesson_completion " +
            "INNER JOIN lesson ON lesson.id = lesson_completion.lessonId " +
            "WHERE lesson.unitId = :unitId",
    )
    fun completedLessonCountInUnit(unitId: String): Flow<Int>

    /** The topic's lesson rows in their own order, so the locked screen can list them by locale. */
    @Query("SELECT * FROM lesson WHERE unitId = :unitId ORDER BY sortOrder")
    fun lessonsInUnit(unitId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lesson_completion WHERE lessonId = :lessonId")
    suspend fun completion(lessonId: String): LessonCompletionEntity?

    @Upsert
    suspend fun upsertCompletion(completion: LessonCompletionEntity)

    @Query("DELETE FROM lesson_completion WHERE lessonId = :lessonId")
    suspend fun deleteCompletion(lessonId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressEvent(event: ProgressEventEntity): Long


    /**
     * Records an attempt and the XP it earned in one transaction.
     *
     * Two separate writes would leave a window where the attempt is stored but its XP is not:
     * a process death in that window loses the XP for good, because the stored attempt makes
     * every later submit an AlreadyAnswered. The row id is returned so the caller can tell a
     * lost race (-1) from a recorded answer, and the award is skipped in that case.
     */
    @Transaction
    suspend fun recordAttemptAndAward(attempt: AttemptEntity, event: ProgressEventEntity?): Long {
        val rowId = insertAttempt(attempt)
        if (rowId == -1L) return -1L
        if (event != null) insertProgressEvent(event)
        return rowId
    }

    /** The same guarantee for a lesson completion and the XP it earned. */
    @Transaction
    suspend fun recordCompletionAndAward(completion: LessonCompletionEntity, event: ProgressEventEntity?) {
        upsertCompletion(completion)
        if (event != null) insertProgressEvent(event)
    }

    /** XP written inside one session's window: what that practice actually earned. */
    @Query("SELECT COALESCE(SUM(xpDelta), 0) FROM progress_event WHERE occurredAt >= :from AND occurredAt <= :to")
    suspend fun xpBetween(from: Long, to: Long): Int

    @Query("SELECT COALESCE(SUM(xpDelta), 0) FROM progress_event")
    fun totalXp(): Flow<Int>

    @Query("SELECT * FROM progress_event ORDER BY occurredAt DESC LIMIT :limit")
    fun recentEvents(limit: Int): Flow<List<ProgressEventEntity>>

    @Query("SELECT * FROM progress_event WHERE type = :type ORDER BY occurredAt DESC LIMIT :limit")
    fun eventsOfType(type: String, limit: Int): Flow<List<ProgressEventEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadgeAward(award: BadgeAwardEntity): Long

    @Query("SELECT * FROM badge_award")
    fun badgeAwards(): Flow<List<BadgeAwardEntity>>

    @Query("DELETE FROM attempt")
    suspend fun clearAttempts()

    @Query("DELETE FROM practice_session")
    suspend fun clearSessions()

    @Query("DELETE FROM lesson_completion")
    suspend fun clearCompletions()

    @Query("DELETE FROM progress_event")
    suspend fun clearEvents()

    @Query("DELETE FROM badge_award")
    suspend fun clearBadges()

    /** Learner-data reset. Content stays installed; only personal learning records go. */
    @Transaction
    suspend fun clearLearnerData() {
        clearAttempts()
        clearSessions()
        clearCompletions()
        clearEvents()
        clearBadges()
    }
}
