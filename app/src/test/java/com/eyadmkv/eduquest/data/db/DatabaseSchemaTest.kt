package com.eyadmkv.eduquest.data.db

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the database version against the exported schema.
 *
 * The brief forbids destructive migrations, which means a version bump without a migration is a
 * release blocker rather than a warning. This test fails when the code version moves ahead of the
 * exported schema, so the migration has to be written at the same time as the bump.
 */
class DatabaseSchemaTest {

    private val schemaDir = File("schemas/com.eyadmkv.eduquest.data.db.EduQuestDatabase")

    @Test
    fun exportedSchemaMatchesTheCodeVersion() {
        val current = File(schemaDir, "${EduQuestDatabase.VERSION}.json")
        assertTrue("no exported schema for version ${EduQuestDatabase.VERSION}: run the build once", current.exists())
        // Read with a regex: org.json is stubbed in JVM unit tests.
        val exported = Regex("\"database\"\\s*:\\s*\\{\\s*\"version\"\\s*:\\s*(\\d+)")
            .find(current.readText())
            ?.groupValues?.get(1)?.toInt()
            ?: error("schema file has no database version")
        assertEquals(EduQuestDatabase.VERSION, exported)
    }

    @Test
    fun everyVersionFromOneToTheCurrentOneHasASchema() {
        (1..EduQuestDatabase.VERSION).forEach { version ->
            assertTrue("version $version has no exported schema", File(schemaDir, "$version.json").exists())
        }
    }

    @Test
    fun everyVersionAboveTheFirstHasAMigration() {
        // v1 has nothing to migrate from. Any later version must arrive with its migration in
        // EduQuestMigrations.ALL, because a destructive fallback is not allowed.
        val steps = EduQuestMigrations.ALL.size
        assertEquals(
            "expected one migration for each step after version 1",
            (EduQuestDatabase.VERSION - 1).coerceAtLeast(0),
            steps,
        )
    }
}
