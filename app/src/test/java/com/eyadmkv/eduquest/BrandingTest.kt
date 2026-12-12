package com.eyadmkv.eduquest

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The product is called "Eduquest" wherever a learner can read it.
 *
 * The competition requires that exact spelling, and the launcher label is the one place a reviewer
 * sees it before opening anything. The repository name, the application id and the package
 * namespace stay as they are: they are identifiers, not branding, and renaming them would break
 * every install and every deep link for a capital letter.
 */
class BrandingTest {

    private fun repoFile(path: String): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            val candidate = File(dir, path)
            if (candidate.exists()) return candidate
            dir = dir.parentFile
        }
        return File(path)
    }

    private fun stringResources(locale: String): String {
        val path = if (locale == "en") "app/src/main/res/values/strings.xml"
        else "app/src/main/res/values-$locale/strings.xml"
        return repoFile(path).readText()
    }

    @Test
    fun theLauncherLabelIsTheOfficialSpelling() {
        val strings = stringResources("en")
        val appName = Regex("<string name=\"app_name\"[^>]*>([^<]*)</string>")
            .find(strings)?.groupValues?.get(1)
        assertEquals("the launcher label must read exactly Eduquest", "Eduquest", appName)
    }

    @Test
    fun noUserFacingStringUsesTheOldSpelling() {
        listOf("en", "ar", "b+arz").forEach { locale ->
            val text = stringResources(locale)
            assertTrue(
                "$locale strings still contain EDUQUEST",
                !text.contains("EDUQUEST"),
            )
            assertTrue(
                "$locale strings still contain the mixed-case EduQuest",
                !text.contains("EduQuest"),
            )
        }
    }
}
