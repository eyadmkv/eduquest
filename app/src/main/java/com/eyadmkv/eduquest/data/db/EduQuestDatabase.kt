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
    ],
    version = EduQuestDatabase.VERSION,
    exportSchema = true,
)
abstract class EduQuestDatabase : RoomDatabase() {

    abstract fun learnerDao(): LearnerDao

    abstract fun contentDao(): ContentDao

    abstract fun progressDao(): ProgressDao

    companion object {
        const val VERSION = 2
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

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
