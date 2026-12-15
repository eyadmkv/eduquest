package com.eyadmkv.eduquest.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.domain.model.Grade
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LessonProgress
import com.eyadmkv.eduquest.domain.model.LessonStatus
import com.eyadmkv.eduquest.domain.model.ProgressSummary
import com.eyadmkv.eduquest.domain.model.ReviewSuggestion
import com.eyadmkv.eduquest.domain.model.Subject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class HomeSubjectCard(
    val subject: Subject,
    val lessonCount: Int,
    val completedLessons: Int,
)

data class HomeState(
    val isLoading: Boolean = true,
    val grade: Grade? = null,
    val subjects: List<HomeSubjectCard> = emptyList(),
    val continueLesson: Lesson? = null,
    val continueSubject: Subject? = null,
    val suggestedLesson: Lesson? = null,
    val suggestedSubject: Subject? = null,
    val summary: ProgressSummary? = null,
    /** Total XP from the approved rules, never a made-up figure. */
    val totalXp: Int = 0,
    /** The last lesson this learner finished, for the Today list's ticked row. */
    val lastFinishedLesson: Lesson? = null,
    /** The unit the next lesson belongs to, so the mastery row can quote its real gate. */
    val nextUnitId: String? = null,
    /** Distinct questions already reviewed in that unit, against the unlock rule. */
    val reviewedInUnit: Int = 0,
    /** How many questions the next lesson's own practice asks, never a stand-in number. */
    val nextLessonQuestionCount: Int = 0,
    val reviewSuggestion: ReviewSuggestion? = null,
    /** The lesson to practise when the learner takes the review card's own action. */
    val reviewPracticeLessonId: String? = null,
    val greeting: GreetingSlot = GreetingSlot.MORNING,
    val hasError: Boolean = false,
)

enum class GreetingSlot { MORNING, AFTERNOON, EVENING, NIGHT }

/**
 * Home is built from three honest sources: the learner's own preferences, the installed
 * content for their grade, and their recorded activity. Nothing on this screen is a placeholder
 * number, and a grade with no content gets an empty state rather than sample lessons.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val refreshTrigger = MutableStateFlow(0)

    private var job: kotlinx.coroutines.Job? = null

    init { start() }

    fun retry() {
        _state.value = HomeState(isLoading = true, greeting = greetingSlot())
        start()
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            container.preferencesRepository.preferences.collect { preferences ->
                val gradeId = preferences.gradeId
                val grade = GradeCatalogue.grade(gradeId)
                if (gradeId == null || grade == null) {
                    _state.value = HomeState(isLoading = false, greeting = greetingSlot())
                    return@collect
                }
                combine(
                    container.contentRepository.subjects(gradeId),
                    container.contentRepository.unitsForGrade(gradeId),
                    container.progressRepository.lessonProgress(),
                    container.progressRepository.summary(gradeId),
                    container.contentRepository.lessonsForGrade(gradeId),
                ) { subjects, units, lessonProgress, summary, lessons ->
                    HomeData(grade, subjects, units.map { it.id }.toSet(), lessonProgress, summary, lessons, preferences.selectedSubjectIds)
                }.collect { data ->
                    _state.value = buildState(data)
                }
            }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = HomeState(isLoading = false, greeting = greetingSlot(), hasError = true)
            }
        }
    }

    private suspend fun buildState(data: HomeData): HomeState {
        val ordered = data.subjects.sortedWith(
            compareByDescending<Subject> { it.id in data.selectedSubjectIds }
                .thenBy { it.sortOrder },
        )
        val cards = ordered.map { subject ->
            val lessons = data.lessons.filter { it.subjectId == subject.id }
            HomeSubjectCard(
                subject = subject,
                lessonCount = lessons.size,
                completedLessons = lessons.count { data.lessonProgress[it.id]?.status == LessonStatus.COMPLETED },
            )
        }
        val inProgress = data.lessons.firstOrNull { data.lessonProgress[it.id]?.status == LessonStatus.IN_PROGRESS }
        val nextUnstarted = data.lessons.firstOrNull {
            (data.lessonProgress[it.id]?.status ?: LessonStatus.NOT_STARTED) == LessonStatus.NOT_STARTED
        }
        val totalXp = container.progressRepository.totalXp().first()
        val nextLesson = inProgress ?: nextUnstarted
        val nextLessonQuestionCount = nextLesson?.let { lesson ->
            container.contentRepository.lessonDetail(lesson.id).first()?.quiz?.questions?.size ?: 0
        } ?: 0
        val suggestion = data.summary.reviewSuggestions.firstOrNull()
        val reviewLessonId = suggestion?.let { s ->
            container.contentRepository.lessonsForUnit(s.unitId).first().firstOrNull()?.id
        }
        return HomeState(
            isLoading = false,
            grade = data.grade,
            subjects = cards,
            continueLesson = inProgress,
            continueSubject = inProgress?.let { lesson -> data.subjects.firstOrNull { it.id == lesson.subjectId } },
            suggestedLesson = if (inProgress == null) nextUnstarted else null,
            suggestedSubject = if (inProgress == null) nextUnstarted?.let { l -> data.subjects.firstOrNull { it.id == l.subjectId } } else null,
            summary = data.summary,
            totalXp = totalXp,
            lastFinishedLesson = data.lessons.lastOrNull {
                data.lessonProgress[it.id]?.status == LessonStatus.COMPLETED
            },
            nextUnitId = nextLesson?.unitId,
            nextLessonQuestionCount = nextLessonQuestionCount,
            reviewedInUnit = (inProgress ?: nextUnstarted)?.let { lesson ->
                data.summary.topics.firstOrNull { it.unitId == lesson.unitId }?.distinctQuestionsPractised ?: 0
            } ?: 0,
            reviewSuggestion = suggestion,
            reviewPracticeLessonId = reviewLessonId,
            greeting = greetingSlot(),
        )
    }

    private fun greetingSlot(): GreetingSlot {
        val hour = java.time.Instant.ofEpochMilli(container.clock.nowMillis())
            .atZone(container.clock.zone()).hour
        return when {
            hour in 5..11 -> GreetingSlot.MORNING
            hour in 12..16 -> GreetingSlot.AFTERNOON
            hour in 17..21 -> GreetingSlot.EVENING
            else -> GreetingSlot.NIGHT
        }
    }

    private data class HomeData(
        val grade: Grade,
        val subjects: List<Subject>,
        val unitIds: Set<String>,
        val lessonProgress: Map<String, LessonProgress>,
        val summary: ProgressSummary,
        val lessons: List<Lesson>,
        val selectedSubjectIds: Set<String>,
    )
}
