package com.eyadmkv.eduquest.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

/**
 * The single local source of truth for installed content and learner progress.
 *
 * Schema export is enabled (`app/schemas`) so every schema change is reviewable in the pull
 * request that makes it. Destructive migration is never enabled: a learner's attempt history
 * is the one thing in this app that cannot be regenerated.
 */
@Database(
    entities = [
        LearnerProfileEntity::class,
        SubjectPreferenceEntity::class,
        ContentPackEntity::class,
        SubjectEntity::class,
        UnitEntity::class,
        LessonEntity::class,
        LessonBlockEntity::class,
        QuizEntity::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        PracticeSessionEntity::class,
        AttemptEntity::class,
        LessonCompletionEntity::class,
        ProgressEventEntity::class,
        BadgeAwardEntity::class,
        AppSettingEntity::class,
        ChallengeAttemptEntity::class,
    ],
    version = EduQuestDatabase.VERSION,
    exportSchema = true,
)
abstract class EduQuestDatabase : RoomDatabase() {

    abstract fun learnerDao(): LearnerDao

    abstract fun contentDao(): ContentDao

    abstract fun progressDao(): ProgressDao

    companion object {
        const val VERSION = 3
        const val NAME = "eduquest.db"

        fun create(context: Context, name: String = NAME): EduQuestDatabase =
            Room.databaseBuilder(context.applicationContext, EduQuestDatabase::class.java, name)
                .addMigrations(*EduQuestMigrations.ALL)
                .build()

        fun createInMemory(context: Context): EduQuestDatabase =
            Room.inMemoryDatabaseBuilder(context.applicationContext, EduQuestDatabase::class.java)
                .allowMainThreadQueries()
                .build()
    }
}

/**
 * Migration registry.
 *
 * Version 1 is the first shipped schema, so there is nothing to migrate yet. Every future
 * schema change adds a [Migration] here, a migration test in `app/src/androidTest`, and a line
 * in DECISIONS.md. `MIGRATION_POLICY` is the rule new migrations are written against.
 */
object EduQuestMigrations {

    const val MIGRATION_POLICY: String =
        "Migrations must preserve attempts, sessions, lesson completions and progress events. " +
            "A migration that would drop learner rows must instead copy them into the new shape. " +
            "Destructive migration and destructive fallbacks are forbidden in release builds."

    /**
     * Version 2 adds `content_pack.layoutVersion`.
     *
     * The column records how a pack's rows were keyed. Question ids used to be scoped by pack
     * alone, so every quiz's "q1" shared one identity; version 2 scopes them by quiz. Existing
     * rows cannot be repaired in place, so they are marked stale here and re-imported from the
     * pack JSON, which is the source of truth. No learner row is touched.
     */
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE content_pack ADD COLUMN layoutVersion INTEGER NOT NULL DEFAULT 0")
        }
    }

    /**
     * Version 3 adds `challenge_attempt`, which records finished timed challenges and mastery
     * checks. It is a new table and nothing existing is rewritten, so no learner row moves. An
     * attempt is written only when it finishes, because an interrupted attempt is discarded
     * rather than resumed (D-023), which is why there is no status column to leave mid-run.
     */
    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `challenge_attempt` (" +
                    "`id` TEXT NOT NULL, `unitId` TEXT NOT NULL, `subjectId` TEXT NOT NULL, " +
                    "`kind` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `finishedAt` INTEGER NOT NULL, " +
                    "`limitSeconds` INTEGER NOT NULL, `elapsedSeconds` INTEGER NOT NULL, " +
                    "`questionCount` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, " +
                    "`wrongCount` INTEGER NOT NULL, `skippedCount` INTEGER NOT NULL, " +
                    "`masteryMet` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
