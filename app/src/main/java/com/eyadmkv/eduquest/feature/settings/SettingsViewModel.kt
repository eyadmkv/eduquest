package com.eyadmkv.eduquest.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.core.localization.LocaleController
import com.eyadmkv.eduquest.domain.model.ContentPack
import com.eyadmkv.eduquest.domain.model.Grade
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import com.eyadmkv.eduquest.domain.model.ReviewStatus
import com.eyadmkv.eduquest.domain.model.Stage
import com.eyadmkv.eduquest.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.current(),
    val stageId: String? = null,
    val gradeId: String? = null,
    val selectedSubjects: Set<String> = emptySet(),
    val availableSubjects: List<Subject> = emptyList(),
    val packs: List<ContentPack> = emptyList(),
    val contentLocale: String = "en",
    val versionName: String = "",
    val hasError: Boolean = false,
) {
    val stages: List<Stage> = GradeCatalogue.stages
    val grades: List<Grade> = GradeCatalogue.gradesFor(stageId)
    val hasSampleContent: Boolean = packs.any { it.isSample }
    val hasUnreviewedContent: Boolean = packs.any { it.reviewStatus != ReviewStatus.APPROVED }
}

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private var job: kotlinx.coroutines.Job? = null

    init { start() }

    fun retry() {
        _state.value = SettingsState()
        start()
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            container.preferencesRepository.preferences.collect { preferences ->
                val subjects = preferences.gradeId?.let { container.contentRepository.subjectsOnce(it) }.orEmpty()
                _state.update {
                    it.copy(
                        isLoading = false,
                        language = AppLanguage.fromTag(preferences.localeTag) ?: AppLanguage.current(),
                        stageId = preferences.stageId,
                        gradeId = preferences.gradeId,
                        selectedSubjects = preferences.selectedSubjectIds,
                        availableSubjects = subjects,
                        contentLocale = AppLanguage.current().contentLocale,
                        versionName = com.eyadmkv.eduquest.BuildConfig.VERSION_NAME,
                    )
                }
            }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = SettingsState(isLoading = false, hasError = true)
            }
        }
        viewModelScope.launch {
            container.contentRepository.packs().collect { packs ->
                _state.update { it.copy(packs = packs) }
            }
        }
    }

    fun setLanguage(language: AppLanguage?) {
        LocaleController.apply(language)
        viewModelScope.launch {
            container.preferencesRepository.setLocaleTag(language?.tag)
            _state.update { it.copy(language = language ?: AppLanguage.current()) }
        }
    }

    fun setStage(stageId: String) {
        val gradeId = _state.value.gradeId?.takeIf { GradeCatalogue.isValid(stageId, it) }
            ?: GradeCatalogue.gradesFor(stageId).firstOrNull()?.id
            ?: return
        setStageAndGrade(stageId, gradeId)
    }

    fun setStageAndGrade(stageId: String, gradeId: String) {
        viewModelScope.launch {
            container.preferencesRepository.updateStageAndGrade(stageId, gradeId)
        }
    }

    fun toggleSubject(subjectId: String, selected: Boolean) {
        viewModelScope.launch { container.preferencesRepository.toggleSubject(subjectId, selected) }
    }

    fun resetLearningData() {
        viewModelScope.launch { container.preferencesRepository.resetLearningData() }
    }
}

data class PacksState(
    val isLoading: Boolean = true,
    val packs: List<ContentPack> = emptyList(),
    /** What each pack teaches, already resolved to the learner's language, keyed by pack id. */
    val subjectsByPack: Map<String, List<String>> = emptyMap(),
    val contentLocale: String = "en",
    val busy: Boolean = false,
    val lastResult: String? = null,
)

class ContentPacksViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(PacksState())
    val state: StateFlow<PacksState> = _state.asStateFlow()

    init {
        val contentLocale = AppLanguage.current().contentLocale
        viewModelScope.launch {
            // A pack is named for the subject it teaches, so the two lists are read together.
            combine(
                container.contentRepository.packs(),
                container.contentRepository.subjectsByPack(),
            ) { packs, byPack ->
                packs to byPack
            }.collect { (packs, byPack) ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        packs = packs,
                        contentLocale = contentLocale,
                        subjectsByPack = byPack.mapValues { (_, subjects) ->
                            subjects.map { subject -> subject.title.resolve(contentLocale) }
                        },
                    )
                }
            }
        }
    }

    /**
     * Installs a pack read from a user-chosen directory. The whole pack is validated first; a
     * rejected pack writes nothing and reports every problem it found.
     */

    fun removePack(packId: String) {
        viewModelScope.launch {
            container.database.contentDao().deletePack(packId)
        }
    }
}
