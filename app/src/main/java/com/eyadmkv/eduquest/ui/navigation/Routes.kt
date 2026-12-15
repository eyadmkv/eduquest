package com.eyadmkv.eduquest.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LEARN = "learn"
    const val QUESTS = "quests"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val PACKS = "packs"
    const val ABOUT = "about"

    const val ARG_SUBJECT_ID = "subjectId"
    const val ARG_LESSON_ID = "lessonId"
    const val ARG_SESSION_ID = "sessionId"
    const val ARG_UNIT_ID = "unitId"
    const val ARG_KIND = "kind"

    const val SUBJECT = "subject/{$ARG_SUBJECT_ID}"
    const val LESSON = "lesson/{$ARG_LESSON_ID}"
    const val QUIZ = "quiz/{$ARG_LESSON_ID}"
    const val RESULT = "result/{$ARG_SESSION_ID}"
    const val CHALLENGE = "challenge/{$ARG_UNIT_ID}/{$ARG_KIND}"

    fun subject(subjectId: String) = "subject/$subjectId"
    fun lesson(lessonId: String) = "lesson/$lessonId"
    fun quiz(lessonId: String) = "quiz/$lessonId"
    fun result(sessionId: String) = "result/$sessionId"

    /**
     * Where "Back to subject" goes from a practice result.
     *
     * The result knows the lesson it came from and, through it, the subject: the subject's own
     * route when that is known, and null when it is not, which the caller answers with Home.
     */
    fun resultBackTarget(subjectId: String?): String? = subjectId?.let { subject(it) }
    fun challenge(unitId: String, kind: String) = "challenge/$unitId/$kind"
}

/**
 * Single factory for every screen ViewModel. Each one receives the container, so tests can
 * build a ViewModel over an in-memory database and a fixed clock.
 */
class EduQuestViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(RootViewModel::class.java) -> RootViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.onboarding.OnboardingViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.onboarding.OnboardingViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.home.HomeViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.home.HomeViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.learn.LearnViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.learn.LearnViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.learn.SubjectDetailViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.learn.SubjectDetailViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.lesson.LessonViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.lesson.LessonViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.quiz.QuizViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.quiz.QuizViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.progress.ProgressViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.progress.ProgressViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.quests.QuestsViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.quests.QuestsViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.settings.SettingsViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.settings.SettingsViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.settings.ContentPacksViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.settings.ContentPacksViewModel(container) as T
        modelClass.isAssignableFrom(com.eyadmkv.eduquest.feature.challenge.ChallengeViewModel::class.java) ->
            com.eyadmkv.eduquest.feature.challenge.ChallengeViewModel(container) as T
        else -> error("No ViewModel registered for ${modelClass.name}")
    }
}

data class RootState(
    val isLoading: Boolean = true,
    val onboardingCompleted: Boolean = false,
)

/** Decides between onboarding and the main app, and re-reads preferences after edits. */
class RootViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(RootState())
    val state: StateFlow<RootState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val preferences = container.preferencesRepository.preferences.first()
            _state.value = RootState(isLoading = false, onboardingCompleted = preferences.onboardingCompleted)
        }
    }
}
