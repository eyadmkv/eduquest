package com.eyadmkv.eduquest.data

import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.data.content.PackSource
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import com.eyadmkv.eduquest.data.repository.InstallResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Two packs may define the same subject id.
 *
 * A subject id only means something inside its pack, so installing two packs that both call a
 * subject "math" has to leave two subjects, each with its own lessons and its own progress. This
 * is the test that keeps the namespacing honest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MultiPackInstallTest {

    private val container
        get() = ApplicationProvider.getApplicationContext<EduQuestApplication>().container

    /** The bundled sample pack, relabelled so it looks like a second pack by another author. */
    private fun twinOf(original: PackSource, packId: String): PackSource {
        val files = original.files.toMutableMap()
        val manifest = files.getValue(PackSource.MANIFEST)
            .replace("\"packId\": \"eduquest.sample.prep1.core\"", "\"packId\": \"$packId\"")
        assertTrue("test fixture must actually change the pack id", manifest.contains(packId))
        files[PackSource.MANIFEST] = manifest
        return PackSource(files = files, assetPaths = original.assetPaths, totalBytes = original.totalBytes)
    }

    @Test
    fun twoPacksDefiningTheSameSubjectIdBothSurviveWithSeparateProgress() = runBlocking {
        val reader = AssetPackReader(
            ApplicationProvider.getApplicationContext<EduQuestApplication>().assets,
        )
        val original = reader.read("sample-pack")
        assertTrue(container.contentRepository.install(original) is InstallResult.Installed)
        assertTrue(container.contentRepository.install(twinOf(original, "eduquest.test.twin")) is InstallResult.Installed)

        val subjects = container.contentRepository.subjectsOnce("prep-1")
        val mathSubjects = subjects.filter { it.id.endsWith(":math") }
        assertEquals("both packs must keep their own mathematics subject: " + subjects.map { it.id }, 2, mathSubjects.size)

        // Progress is keyed by the namespaced lesson id, so completing a lesson in one pack must
        // leave the other pack's copy untouched.
        val lessons = container.contentRepository.lessonsForGrade("prep-1").first()
        val firstPackLesson = lessons.first { it.id.startsWith("eduquest.sample.prep1.core:") }
        val twinLesson = lessons.first { it.id.startsWith("eduquest.test.twin:") }
        container.progressRepository.markLessonCompleted(firstPackLesson.id)

        val progress = container.progressRepository.lessonProgress().first()
        assertTrue("the completed lesson is recorded", progress.containsKey(firstPackLesson.id))
        assertTrue("the other pack's copy stays untouched", !progress.containsKey(twinLesson.id))
    }
}
