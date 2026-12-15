package com.eyadmkv.eduquest.feature

import com.eyadmkv.eduquest.ui.navigation.Routes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Where the practice result's "Back to subject" button goes.
 *
 * It used to pop to Home, which threw the learner out of the subject they had just practised in.
 * The target is the subject's own route, built from the lesson the attempt belongs to.
 */
class ResultBackTargetTest {

    @Test
    fun theResultGoesBackToTheSubjectOfTheLessonItCameFrom() {
        assertEquals("subject/subject-maths", Routes.resultBackTarget("subject-maths"))
    }

    @Test
    fun aResultWithNoKnownSubjectFallsBackToHome() {
        assertNull(Routes.resultBackTarget(null))
    }
}
