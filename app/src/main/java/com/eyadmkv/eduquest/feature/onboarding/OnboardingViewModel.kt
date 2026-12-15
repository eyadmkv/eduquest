package com.eyadmkv.eduquest.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.core.localization.LocaleController
import com.eyadmkv.eduquest.domain.model.Grade
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import com.eyadmkv.eduquest.domain.model.Stage
import com.eyadmkv.eduquest.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val step: Int = 0,
    val language: AppLanguage = AppLanguage.current(),
    val stageId: String? = null,
    val gradeId: String? = null,
    val selectedSubjects: Set<String> = emptySet(),
    val availableSubjects: List<Subject> = emptyList(),
    val isSaving: Boolean = false,
    /** Set when Finish was pressed with no usable stage or grade, so the screen can say why. */
    val finishError: Boolean = false,
) {
    val stages: List<Stage> = GradeCatalogue.stages
    val grades: List<Grade> = GradeCatalogue.gradesFor(stageId)
    val contentLocale: String = language.contentLocale

    val canContinue: Boolean
        get() = when (step) {
            // Step one is the language choice, which always has a value; the welcome after it has
            // nothing to answer, so both are always continuable.
            0 -> true
            1 -> true
            2 -> stageId != null
            3 -> gradeId != null && GradeCatalogue.isValid(stageId, gradeId)
            4 -> true
            else -> GradeCatalogue.isValid(stageId, gradeId)
        }
}

class OnboardingViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val preferences = container.preferencesRepository.current()
            val language = AppLanguage.fromTag(preferences.localeTag) ?: AppLanguage.current()
            _state.update {
                it.copy(
                    step = preferences.onboardingStep.coerceIn(0, TOTAL_STEPS - 1),
                    language = language,
                    stageId = preferences.stageId,
                    gradeId = preferences.gradeId,
                    selectedSubjects = preferences.selectedSubjectIds,
                )
            }
            loadSubjects()
        }
    }

    fun goTo(step: Int) {
        val target = step.coerceIn(0, TOTAL_STEPS - 1)
        _state.update { it.copy(step = target, finishError = false) }
        // Changing an answer from the review step is still a move through onboarding: without
        // saving it, closing the app there reopens the review the learner was trying to leave.
        viewModelScope.launch { container.preferencesRepository.saveOnboardingProgress(step = target) }
    }

    fun next() {
        val current = _state.value
        if (!current.canContinue) return
        val nextStep = (current.step + 1).coerceAtMost(TOTAL_STEPS - 1)
        _state.update { it.copy(step = nextStep) }
        viewModelScope.launch {
            container.preferencesRepository.saveOnboardingProgress(
                step = nextStep,
                stageId = current.stageId,
                gradeId = current.gradeId,
                subjectIds = current.selectedSubjects,
            )
        }
    }

    fun back() {
        val previous = (_state.value.step - 1).coerceAtLeast(0)
        _state.update { it.copy(step = previous) }
        viewModelScope.launch { container.preferencesRepository.saveOnboardingProgress(step = previous) }
    }

    fun selectLanguage(language: AppLanguage) {
        // A change between a right-to-left and a left-to-right language recreates the activity, so
        // the next composition has to arrive rather than appear mirrored (see DirectionFlip).
        val wasRtl = AppLanguage.current() != AppLanguage.ENGLISH
        val becomesRtl = language != AppLanguage.ENGLISH
        if (wasRtl != becomesRtl) {
            com.eyadmkv.eduquest.core.localization.DirectionFlip.request()
        }
        LocaleController.apply(language)
        _state.update { it.copy(language = language) }
        viewModelScope.launch { container.preferencesRepository.setLocaleTag(language.tag) }
    }

    fun selectStage(stageId: String) {
        _state.update {
            it.copy(
                stageId = stageId,
                // Changing stage invalidates a grade from the old stage.
                gradeId = if (GradeCatalogue.isValid(stageId, it.gradeId)) it.gradeId else null,
                selectedSubjects = emptySet(),
                availableSubjects = emptyList(),
            )
        }
    }

    fun selectGrade(gradeId: String) {
        _state.update { it.copy(gradeId = gradeId, selectedSubjects = emptySet()) }
        loadSubjects()
    }

    fun toggleSubject(subjectId: String) {
        _state.update {
            val next = if (subjectId in it.selectedSubjects) it.selectedSubjects - subjectId else it.selectedSubjects + subjectId
            it.copy(selectedSubjects = next)
        }
    }

    /**
     * "Skip for now": moves past the subject step with nothing chosen.
     *
     * The empty choice is saved like any other answer, so an interrupted run does not reopen a
     * step the learner deliberately left, and nothing they ticked comes back later as if they had
     * chosen it.
     */
    fun skipSubjects() {
        val current = _state.value
        val nextStep = (current.step + 1).coerceAtMost(TOTAL_STEPS - 1)
        _state.update { it.copy(step = nextStep, selectedSubjects = emptySet()) }
        viewModelScope.launch {
            container.preferencesRepository.saveOnboardingProgress(
                step = nextStep,
                stageId = current.stageId,
                gradeId = current.gradeId,
                subjectIds = emptySet(),
            )
        }
    }

    private fun loadSubjects() {
        val gradeId = _state.value.gradeId ?: return
        viewModelScope.launch {
            val subjects = container.contentRepository.subjectsOnce(gradeId)
            _state.update { current ->
                current.copy(
                    availableSubjects = subjects,
                    selectedSubjects = current.selectedSubjects.filter { id -> subjects.any { it.id == id } }.toSet(),
                )
            }
        }
    }

    fun finish(onDone: () -> Unit) {
        val current = _state.value
        val stageId = current.stageId
        val gradeId = current.gradeId
        if (!GradeCatalogue.isValid(stageId, gradeId) || stageId == null || gradeId == null) {
            // A button that does nothing reads as a broken app: say what is missing instead.
            _state.update { it.copy(finishError = true) }
            return
        }
        _state.update { it.copy(isSaving = true, finishError = false) }
        viewModelScope.launch {
            container.preferencesRepository.completeOnboarding(stageId, gradeId, current.selectedSubjects)
            _state.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    companion object {
        const val TOTAL_STEPS = 6
    }
}
