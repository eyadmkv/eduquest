package com.eyadmkv.eduquest.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.domain.model.Grade
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LessonProgress
import com.eyadmkv.eduquest.domain.model.LessonStatus
import com.eyadmkv.eduquest.domain.model.Subject
import com.eyadmkv.eduquest.domain.model.Unit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class LearnSubject(
    val subject: Subject,
    val lessonCount: Int,
    val completed: Int,
)

data class LearnState(
    val isLoading: Boolean = true,
    val grade: Grade? = null,
    val subjects: List<LearnSubject> = emptyList(),
    val contentLocale: String = "en",
    val hasError: Boolean = false,
    /** What each pack's content owes the learner, keyed by pack id. */
    val markings: Map<String, com.eyadmkv.eduquest.domain.model.PackMarking> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(LearnState())
    val state: StateFlow<LearnState> = _state.asStateFlow()

    private var job: kotlinx.coroutines.Job? = null

    init { start() }

    fun retry() {
        _state.value = LearnState(isLoading = true)
        start()
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            container.preferencesRepository.preferences
                .map { it.gradeId }
                .flatMapLatest { gradeId ->
                    val grade = GradeCatalogue.grade(gradeId)
                    if (gradeId == null || grade == null) {
                        flowOf(LearnState(isLoading = false, contentLocale = AppLanguage.current().contentLocale))
                    } else {
                        combine(
                            container.contentRepository.subjects(gradeId),
                            container.contentRepository.lessonsForGrade(gradeId),
                            container.progressRepository.lessonProgress(),
                            container.contentRepository.packMarkings(),
                        ) { subjects, lessons, progress, markings ->
                            LearnState(
                                isLoading = false,
                                grade = grade,
                                subjects = subjects.map { subject ->
                                    val subjectLessons = lessons.filter { it.subjectId == subject.id }
                                    LearnSubject(
                                        subject = subject,
                                        lessonCount = subjectLessons.size,
                                        completed = subjectLessons.count {
                                            progress[it.id]?.status == LessonStatus.COMPLETED
                                        },
                                    )
                                },
                                contentLocale = AppLanguage.current().contentLocale,
                                markings = markings,
                            )
                        }
                    }
                }
                .collect { _state.value = it }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = LearnState(isLoading = false, hasError = true)
            }
        }
    }
}

data class UnitWithLessons(
    val unit: Unit,
    val lessons: List<Lesson>,
)

data class SubjectDetailState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val units: List<UnitWithLessons> = emptyList(),
    val progress: Map<String, LessonProgress> = emptyMap(),
    val contentLocale: String = "en",
    val hasError: Boolean = false,
    val marking: com.eyadmkv.eduquest.domain.model.PackMarking? = null,
) {
    val firstLesson: Lesson? = units.flatMap { it.lessons }.firstOrNull()
    val completed: Int = units.flatMap { it.lessons }.count { progress[it.id]?.status == LessonStatus.COMPLETED }
    val total: Int = units.sumOf { it.lessons.size }
}

class SubjectDetailViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(SubjectDetailState())
    val state: StateFlow<SubjectDetailState> = _state.asStateFlow()

    private var loadedSubjectId: String? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    fun load(subjectId: String) {
        if (loadedSubjectId == subjectId) return
        loadedSubjectId = subjectId
        start(subjectId)
    }

    fun retry() {
        val id = loadedSubjectId ?: return
        _state.value = SubjectDetailState(isLoading = true)
        start(id)
    }

    private var job: kotlinx.coroutines.Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun start(subjectId: String) {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            combine(
                container.contentRepository.subject(subjectId),
                container.contentRepository.units(subjectId),
                container.contentRepository.lessonsForSubject(subjectId),
                container.progressRepository.lessonProgress(),
                container.contentRepository.packMarkings(),
            ) { subject, units, lessons, progress, markings ->
                SubjectDetailState(
                    isLoading = false,
                    subject = subject,
                    units = units.map { unit ->
                        UnitWithLessons(unit, lessons.filter { it.unitId == unit.id }.sortedBy { it.sortOrder })
                    },
                    progress = progress,
                    contentLocale = AppLanguage.current().contentLocale,
                    marking = subject?.let { markings[it.packId] },
                )
            }.collect { _state.value = it }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = SubjectDetailState(isLoading = false, hasError = true)
            }
        }
    }
}
