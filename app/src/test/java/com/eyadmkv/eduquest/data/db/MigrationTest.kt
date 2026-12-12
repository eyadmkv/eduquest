package com.eyadmkv.eduquest.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The upgrade a learner actually goes through, run against a database that holds real rows.
 *
 * The guard test only proved that a migration existed. This one opens version 1, writes a pack and
 * a lesson completion into it the way version 1 wrote them, upgrades to version 2, and reads them
 * back. That matters because 1.0.0 is the release where installed copies upgrade for the first
 * time: if MIGRATION_1_2 is wrong, every learner on v1 loses their content and their progress at
 * the moment they update, with no error and nothing to recover.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        EduQuestDatabase::class.java,
    )

    @Test
    fun versionOneRowsSurviveTheUpgradeToVersionTwo() {
        helper.createDatabase(TEST_DB, 1).use { v1 ->
            v1.execSQL(
                """
                INSERT INTO content_pack (
                    packId, packVersion, schemaVersion, region, curriculumId, academicYear, stageId,
                    gradeIds, publisher, license, reviewStatus, locales, isSample, installedAt,
                    itemCount, warningCount, warningSummary
                ) VALUES (
                    'eduquest.sample.prep1.core', '0.1.0', 1, 'EG', 'eduquest.sample.demo', '2026-2027',
                    'preparatory', 'prep-1', 'eyadmkv', 'UNCONFIRMED', 'draft', 'en,ar,arz', 1,
                    1700000000000, 36, 2, 'two notes'
                )
                """.trimIndent(),
            )
            v1.execSQL(
                """
                INSERT INTO lesson_completion (lessonId, firstCompletedAt, lastCompletedAt, completionCount)
                VALUES ('eduquest.sample.prep1.core:math.prep1.fractions.lesson-01', 1700000000000, 1700000000000, 1)
                """.trimIndent(),
            )
        }

        val v2 = helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            *EduQuestMigrations.ALL,
        )

        // The pack row is still there, and the column the migration adds exists with the only
        // value that is honest for a row written before content was keyed by pack and quiz.
        v2.query("SELECT packId, itemCount, layoutVersion FROM content_pack").use { cursor ->
            assertTrue("the pack row should survive the upgrade", cursor.moveToFirst())
            assertEquals("eduquest.sample.prep1.core", cursor.getString(0))
            assertEquals(36, cursor.getInt(1))
            assertEquals(
                "a pack written by version 1 has no content layout, which reads as needing re-import",
                0,
                cursor.getInt(2),
            )
            assertEquals("one pack, not duplicated", 1, cursor.count)
        }

        // The learner's progress is the part that cannot be re-downloaded.
        v2.query("SELECT lessonId, completionCount FROM lesson_completion").use { cursor ->
            assertTrue("the completed lesson should survive the upgrade", cursor.moveToFirst())
            assertEquals(
                "eduquest.sample.prep1.core:math.prep1.fractions.lesson-01",
                cursor.getString(0),
            )
            assertEquals(1, cursor.getInt(1))
        }
    }

    @Test
    fun theUpgradedDatabaseOpensAsVersionTwo() {
        helper.createDatabase(TEST_DB, 1).close()
        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, *EduQuestMigrations.ALL)
        db.query("PRAGMA user_version").use { cursor ->
            cursor.moveToFirst()
            assertEquals(2, cursor.getInt(0))
        }
    }

    /**
     * Version 3 adds the challenge attempt table. A database written by version 2 has no such
     * table, and the upgrade has to leave the learner's existing rows alone while making the new
     * table usable in the same pass.
     */
    @Test
    fun versionTwoRowsSurviveTheUpgradeToVersionThreeAndChallengesCanBeRecorded() {
        helper.createDatabase(TEST_DB, 2).use { v2 ->
            v2.execSQL(
                """
                INSERT INTO lesson_completion (lessonId, firstCompletedAt, lastCompletedAt, completionCount)
                VALUES ('eduquest.sample.prep1.core:math.prep1.fractions.lesson-01', 1700000000000, 1700000000000, 2)
                """.trimIndent(),
            )
        }

        val v3 = helper.runMigrationsAndValidate(TEST_DB, 3, true, *EduQuestMigrations.ALL)

        v3.query("SELECT lessonId, completionCount FROM lesson_completion").use { cursor ->
            assertTrue("the completed lesson should survive the upgrade", cursor.moveToFirst())
            assertEquals(2, cursor.getInt(1))
        }

        // The new table is there and takes a finished attempt: this is the write the challenge
        // result performs, and it has to work on an upgraded database and not only on a fresh one.
        v3.execSQL(
            """
            INSERT INTO challenge_attempt (
                id, unitId, subjectId, kind, startedAt, finishedAt, limitSeconds, elapsedSeconds,
                questionCount, correctCount, wrongCount, skippedCount, masteryMet
            ) VALUES (
                'attempt-1', 'unit:fractions', 'subject:math', 'MASTERY', 1700000000000, 1700000300000,
                450, 300, 10, 8, 1, 1, 1
            )
            """.trimIndent(),
        )
        v3.query("SELECT kind, correctCount, masteryMet FROM challenge_attempt").use { cursor ->
            assertTrue("the attempt should be readable after the upgrade", cursor.moveToFirst())
            assertEquals("MASTERY", cursor.getString(0))
            assertEquals(8, cursor.getInt(1))
            assertEquals(1, cursor.getInt(2))
            assertEquals("one attempt", 1, cursor.count)
        }
    }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
