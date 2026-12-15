package com.eyadmkv.eduquest

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every bundled font family must carry its licence.
 *
 * Inter, Fraunces and IBM Plex Sans Arabic are all SIL Open Font License 1.1, and the licence has
 * to travel with the font. A font added later without its licence is a licensing defect that is
 * invisible in the app, so it is checked here rather than trusted to a reviewer noticing.
 */
class FontLicenceTest {

    /**
     * Unit tests run with the app module as the working directory, so repository files are one
     * level up. Resolved by walking up rather than by hardcoding "..", so the test does not break
     * if the working directory changes.
     */
    private fun repoFile(path: String): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            val candidate = File(dir, path)
            if (candidate.exists()) return candidate
            dir = dir.parentFile
        }
        return File(path)
    }

    private val licences: File get() = repoFile("licenses")

    @Test
    fun everyBundledFontFamilyHasItsLicenceFile() {
        listOf("inter", "fraunces", "plex").forEach { family ->
            val file = File(licences, "OFL-$family.txt")
            assertTrue("no licence for the $family font family at ${file.path}", file.exists())
            val text = file.readText()
            assertTrue("$family licence is not the OFL text", text.contains("SIL OPEN FONT LICENSE"))
            assertTrue("$family licence is not version 1.1", text.contains("Version 1.1"))
        }
    }

    @Test
    fun theNoticesFileNamesEveryFontItShips() {
        // The root documentation moved into DOCS, and the notices moved with it. Both places are
        // checked so the test survives the file being moved again rather than failing on a path.
        val notices = repoFile("DOCS/NOTICES.md").takeIf { it.exists() } ?: repoFile("NOTICES.md")
        assertTrue("NOTICES.md is missing", notices.exists())
        val text = notices.readText()
        listOf("Inter", "Fraunces", "IBM Plex Sans Arabic").forEach { family ->
            assertTrue("NOTICES.md does not name $family", text.contains(family))
        }
    }
}
