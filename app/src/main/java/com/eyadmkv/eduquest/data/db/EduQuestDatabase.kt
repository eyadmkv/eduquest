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
        const val VERSION = 1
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

    val ALL: Array<Migration> = emptyArray()
}
