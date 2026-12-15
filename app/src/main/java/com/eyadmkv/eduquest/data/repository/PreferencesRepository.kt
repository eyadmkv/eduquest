package com.eyadmkv.eduquest.data.repository

import com.eyadmkv.eduquest.core.time.AppClock
import com.eyadmkv.eduquest.data.db.LearnerDao
import com.eyadmkv.eduquest.data.db.LearnerProfileEntity
import com.eyadmkv.eduquest.data.db.ProgressDao
import com.eyadmkv.eduquest.data.db.SINGLETON_PROFILE_ID
import com.eyadmkv.eduquest.data.db.SubjectPreferenceEntity
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Everything EDUQUEST knows about the learner, which is deliberately little: a language, a
 * stage, a grade, and optional subject choices.
 */
data class LearnerPreferences(
    val localeTag: String?,
    val stageId: String?,
    val gradeId: String?,
    val onboardingCompleted: Boolean,
    val onboardingStep: Int,
    val selectedSubjectIds: Set<String>,
) {
    val gradeTitle: com.eyadmkv.eduquest.domain.model.Grade? get() = GradeCatalogue.grade(gradeId)
}

class PreferencesRepository(
    private val learnerDao: LearnerDao,
    private val progressDao: ProgressDao,
    private val clock: AppClock,
) {

    val preferences: Flow<LearnerPreferences> =
        combine(learnerDao.profile(), learnerDao.selectedSubjects()) { profile, subjects ->
            val p = profile ?: LearnerProfileEntity()
            LearnerPreferences(
                localeTag = p.localeTag,
                stageId = p.stageId,
                gradeId = p.gradeId,
                onboardingCompleted = p.onboardingCompleted,
                onboardingStep = p.onboardingStep,
                selectedSubjectIds = subjects.map { it.subjectId }.toSet(),
            )
        }

    suspend fun current(): LearnerPreferences {
        val profile = learnerDao.profileOnce() ?: LearnerProfileEntity()
        return LearnerPreferences(
            localeTag = profile.localeTag,
            stageId = profile.stageId,
            gradeId = profile.gradeId,
            onboardingCompleted = profile.onboardingCompleted,
            onboardingStep = profile.onboardingStep,
            selectedSubjectIds = learnerDao.selectedSubjectIdsOnce().toSet(),
        )
    }

    suspend fun setLocaleTag(tag: String?) {
        val profile = learnerDao.profileOnce() ?: LearnerProfileEntity()
        learnerDao.upsertProfile(profile.copy(localeTag = tag, updatedAt = clock.nowMillis()))
    }

    /**
     * Persists onboarding position so an interrupted first run resumes at the same step.
     *
     * [subjectIds] is written the same way the rest is: an empty set is a real answer, meaning the
     * learner has chosen none so far, and null means "leave the choices alone".
     */
    suspend fun saveOnboardingProgress(
        step: Int,
        stageId: String? = null,
        gradeId: String? = null,
        subjectIds: Set<String>? = null,
    ) {
        val profile = learnerDao.profileOnce() ?: LearnerProfileEntity()
        learnerDao.upsertProfile(
            profile.copy(
                onboardingStep = step,
                stageId = stageId ?: profile.stageId,
                gradeId = gradeId ?: profile.gradeId,
                updatedAt = clock.nowMillis(),
            ),
        )
        if (subjectIds != null) setSelectedSubjects(subjectIds)
    }

    suspend fun completeOnboarding(stageId: String, gradeId: String, subjectIds: Set<String>) {
        require(GradeCatalogue.isValid(stageId, gradeId)) { "Grade $gradeId does not belong to stage $stageId" }
        val profile = learnerDao.profileOnce() ?: LearnerProfileEntity()
        learnerDao.upsertProfile(
            profile.copy(
                stageId = stageId,
                gradeId = gradeId,
                onboardingCompleted = true,
                onboardingStep = 0,
                updatedAt = clock.nowMillis(),
            ),
        )
        setSelectedSubjects(subjectIds)
    }

    suspend fun setSelectedSubjects(subjectIds: Set<String>) {
        val now = clock.nowMillis()
        learnerDao.clearPreferences()
        subjectIds.forEach { id ->
            learnerDao.upsertPreference(SubjectPreferenceEntity(subjectId = id, selected = true, updatedAt = now))
        }
    }

    suspend fun toggleSubject(subjectId: String, selected: Boolean) {
        if (selected) {
            learnerDao.upsertPreference(SubjectPreferenceEntity(subjectId, true, clock.nowMillis()))
        } else {
            learnerDao.deletePreference(subjectId)
        }
    }

    /** Changing grade invalidates subject choices that belong to the old grade. */
    suspend fun updateStageAndGrade(stageId: String, gradeId: String) {
        require(GradeCatalogue.isValid(stageId, gradeId)) { "Grade $gradeId does not belong to stage $stageId" }
        val profile = learnerDao.profileOnce() ?: LearnerProfileEntity()
        learnerDao.upsertProfile(profile.copy(stageId = stageId, gradeId = gradeId, updatedAt = clock.nowMillis()))
        learnerDao.clearPreferences()
    }

    /** Clears learning records. Installed content and preferences survive. */
    suspend fun resetLearningData() {
        progressDao.clearLearnerData()
    }

    fun selectedSubjectIds(): Flow<Set<String>> =
        learnerDao.selectedSubjects().map { list -> list.map { it.subjectId }.toSet() }

    companion object {
        const val PROFILE_ROW = SINGLETON_PROFILE_ID
    }
}
