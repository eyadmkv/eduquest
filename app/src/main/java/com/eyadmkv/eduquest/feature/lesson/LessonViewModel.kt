package com.eyadmkv.eduquest.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LessonStatus
import com.eyadmkv.eduquest.domain.model.Quiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class LessonState(
    val isLoading: Boolean = true,
    val lesson: Lesson? = null,
    val quiz: Quiz? = null,
    val subjectTitle: String = "",
    val completed: Boolean = false,
    val contentLocale: String = "en",
    val notFound: Boolean = false,
    val hasError: Boolean = false,
    /** What the lesson's pack owes the learner: demonstration, unreviewed, or nothing to say. */
    val marking: com.eyadmkv.eduquest.domain.model.PackMarking? = null,
)

class LessonViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(LessonState())
    val state: StateFlow<LessonState> = _state.asStateFlow()

    private var loadedLessonId: String? = null

    fun load(lessonId: String) {
        if (loadedLessonId == lessonId) return
        loadedLessonId = lessonId
        start(lessonId)
    }

    fun retry() {
        val id = loadedLessonId ?: return
        _state.value = LessonState(isLoading = true)
        start(id)
    }

    private var job: kotlinx.coroutines.Job? = null

    private fun start(lessonId: String) {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            container.contentRepository.lessonDetail(lessonId).collect { detail ->
                if (detail == null) {
                    _state.value = LessonState(isLoading = false, notFound = true)
                } else {
                    val subject = container.contentRepository.subjectsOnce(detail.lesson.gradeId)
                        .firstOrNull { it.id == detail.lesson.subjectId }
                    val marking = container.contentRepository.packMarkings().first()[
                        detail.lesson.id.substringBefore(':'),
                    ]
                    // A lesson finished on an earlier visit is finished now: without this the
                    // screen offers "Mark as read" again and pressing it records the same
                    // completion a second time.
                    val completed = container.progressRepository.lessonProgress().first()[detail.lesson.id]
                        ?.status == com.eyadmkv.eduquest.domain.model.LessonStatus.COMPLETED
                    _state.value = LessonState(
                        isLoading = false,
                        lesson = detail.lesson,
                        quiz = detail.quiz,
                        subjectTitle = subject?.title?.resolve(AppLanguage.current().contentLocale).orEmpty(),
                        contentLocale = AppLanguage.current().contentLocale,
                        marking = marking,
                        completed = completed,
                    )
                }
            }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = LessonState(isLoading = false, hasError = true)
            }
        }
    }

    fun markRead() {
        val lessonId = _state.value.lesson?.id ?: return
        viewModelScope.launch {
            container.progressRepository.markLessonCompleted(lessonId)
            _state.value = _state.value.copy(completed = true)
        }
    }

    fun statusOf(progress: Map<String, com.eyadmkv.eduquest.domain.model.LessonProgress>): LessonStatus =
        progress[_state.value.lesson?.id]?.status ?: LessonStatus.NOT_STARTED
}
