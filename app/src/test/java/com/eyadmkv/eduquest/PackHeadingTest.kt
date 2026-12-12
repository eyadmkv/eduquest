package com.eyadmkv.eduquest

import com.eyadmkv.eduquest.domain.model.PackHeadings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The installed-content card must never put a raw id in front of a learner. */
class PackHeadingTest {

    @Test
    fun readsTheCurriculumOutOfItsId() {
        val heading = PackHeadings.of(
            curriculumId = "eduquest.eg.baccalaureate-2026-2027.draft",
            region = "EG",
            academicYear = "2026-2027",
        )
        assertEquals("EG", heading.region)
        assertNull(heading.stage)
        assertEquals("Baccalaureate", heading.curriculum)
        assertEquals("2026/2027", heading.year)
    }

    @Test
    fun namesTheGradeThePackCovers() {
        val heading = PackHeadings.of(
            curriculumId = "eduquest.eg.baccalaureate-2026-2027.draft",
            region = "EG",
            academicYear = "2026-2027",
            gradeIds = listOf("secondary-1"),
        )
        assertEquals("Secondary 1", heading.stage)
        assertEquals("Baccalaureate", heading.curriculum)
        assertEquals("2026/2027", heading.year)
    }

    @Test
    fun severalGradesReadAsARange() {
        val heading = PackHeadings.of(
            "eduquest.eg.baccalaureate-2026-2027.draft",
            "EG",
            "2026-2027",
            listOf("secondary-1", "secondary-2", "secondary-3"),
        )
        assertEquals("Secondary 1–3", heading.stage)
    }

    @Test
    fun keepsAGradeInTheNameWhenTheIdCarriesIt() {
        val heading = PackHeadings.of("eduquest.eg.secondary-1-2026-2027", "EG", "2026-2027")
        assertEquals("Secondary 1", heading.curriculum)
        assertEquals("2026/2027", heading.year)
    }

    @Test
    fun aSamplePackHasNoCurriculumToName() {
        val heading = PackHeadings.of("eduquest.sample.demo", "EG", "")
        assertNull(heading.curriculum)
        assertNull(heading.year)
    }

    @Test
    fun fallsBackToTheStoredYearWhenTheIdHasNone() {
        val heading = PackHeadings.of("some-other-curriculum", "", "2025-2026")
        assertEquals("Some Other Curriculum", heading.curriculum)
        assertEquals("2025/2026", heading.year)
    }
}
