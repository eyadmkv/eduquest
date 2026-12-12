package com.eyadmkv.eduquest.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.scaleIn
import com.eyadmkv.eduquest.core.designsystem.theme.NavMotion
import com.eyadmkv.eduquest.core.designsystem.theme.Motion
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.feature.home.HomeScreen
import com.eyadmkv.eduquest.feature.home.HomeViewModel
import com.eyadmkv.eduquest.feature.learn.LearnScreen
import com.eyadmkv.eduquest.feature.learn.LearnViewModel
import com.eyadmkv.eduquest.feature.learn.SubjectDetailScreen
import com.eyadmkv.eduquest.feature.learn.SubjectDetailViewModel
import com.eyadmkv.eduquest.feature.lesson.LessonScreen
import com.eyadmkv.eduquest.feature.lesson.LessonViewModel
import com.eyadmkv.eduquest.feature.onboarding.OnboardingFlow
import com.eyadmkv.eduquest.feature.onboarding.OnboardingViewModel
import com.eyadmkv.eduquest.feature.progress.ProgressScreen
import com.eyadmkv.eduquest.feature.progress.ProgressViewModel
import com.eyadmkv.eduquest.feature.quests.QuestsScreen
import com.eyadmkv.eduquest.feature.quests.QuestsViewModel
import com.eyadmkv.eduquest.feature.quiz.QuizScreen
import com.eyadmkv.eduquest.feature.quiz.QuizViewModel
import com.eyadmkv.eduquest.feature.quiz.ResultScreen
import com.eyadmkv.eduquest.feature.settings.ContentPacksScreen
import com.eyadmkv.eduquest.feature.settings.ContentPacksViewModel
import com.eyadmkv.eduquest.feature.settings.SettingsScreen
import com.eyadmkv.eduquest.feature.settings.SettingsViewModel
import com.eyadmkv.eduquest.ui.navigation.EduQuestViewModelFactory
import com.eyadmkv.eduquest.ui.navigation.Routes
import com.eyadmkv.eduquest.ui.navigation.RootViewModel

private data class MainDestination(
    val route: String,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
fun EduQuestApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = androidx.compose.runtime.remember(container) { EduQuestViewModelFactory(container) }
    val rootViewModel: RootViewModel = viewModel(factory = factory)
    val rootState by rootViewModel.state.collectAsStateWithLifecycle()
    val motionEnabled = com.eyadmkv.eduquest.core.designsystem.theme.LocalMotionEnabled.current
    // Read here, not inside the transition lambdas: those are not composable scopes. The push
    // mirrors in Arabic, so the direction is decided once for the whole host.
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl

    when {
        rootState.isLoading -> LoadingState(Modifier.fillMaxSize())
        else -> NavHost(
            navController = navController,
            startDestination = if (rootState.onboardingCompleted) Routes.HOME else Routes.ONBOARDING,
            modifier = Modifier.fillMaxSize(),
            // Two motions, because there are two relationships between screens. Going deeper
            // (list to detail, subject to lesson, lesson to practice) is a shared-axis push along
            // X: the outgoing screen slides a third of the way out and fades, the incoming one
            // arrives from the leading edge. Sibling tabs are not a hierarchy, so they cross
            // through each other with a fade-through and no slide. Both mirror in RTL, and both
            // collapse to a cut when the system asks for reduced motion.
            enterTransition = {
                if (isTabSwitch(initialState, targetState)) {
                    fadeThroughIn(motionEnabled)
                } else {
                    sharedAxisIn(motionEnabled, forward = true, rtl = rtl)
                }
            },
            exitTransition = {
                if (isTabSwitch(initialState, targetState)) {
                    fadeThroughOut(motionEnabled)
                } else {
                    sharedAxisOut(motionEnabled, forward = true, rtl = rtl)
                }
            },
            popEnterTransition = {
                if (isTabSwitch(initialState, targetState)) {
                    fadeThroughIn(motionEnabled)
                } else {
                    sharedAxisIn(motionEnabled, forward = false, rtl = rtl)
                }
            },
            popExitTransition = {
                if (isTabSwitch(initialState, targetState)) {
                    fadeThroughOut(motionEnabled)
                } else {
                    sharedAxisOut(motionEnabled, forward = false, rtl = rtl)
                }
            },
        ) {
            composable(Routes.ONBOARDING) {
                val vm: OnboardingViewModel = viewModel(factory = factory)
                OnboardingFlow(
                    viewModel = vm,
                    onFinished = {
                        rootViewModel.refresh()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.HOME) {
                MainShell(navController, Routes.HOME, container, factory) { padding ->
                    val vm: HomeViewModel = viewModel(factory = factory)
                    HomeScreen(
                        viewModel = vm,
                        contentPadding = padding,
                        onOpenLesson = { lessonId -> navController.navigate(Routes.lesson(lessonId)) },
                        onOpenSubject = { subjectId -> navController.navigate(Routes.subject(subjectId)) },
                        onSeeAllSubjects = { navController.navigateMain(Routes.LEARN) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onStartPractice = { lessonId -> navController.navigate(Routes.quiz(lessonId)) },
                    )
                }
            }

            composable(Routes.LEARN) {
                MainShell(navController, Routes.LEARN, container, factory) { padding ->
                    val vm: LearnViewModel = viewModel(factory = factory)
                    LearnScreen(
                        viewModel = vm,
                        contentPadding = padding,
                        onOpenSubject = { subjectId -> navController.navigate(Routes.subject(subjectId)) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }
            }

            composable(Routes.QUESTS) {
                MainShell(navController, Routes.QUESTS, container, factory) { padding ->
                    val vm: QuestsViewModel = viewModel(factory = factory)
                    QuestsScreen(viewModel = vm, contentPadding = padding)
                }
            }

            composable(Routes.PROGRESS) {
                MainShell(navController, Routes.PROGRESS, container, factory) { padding ->
                    val vm: ProgressViewModel = viewModel(factory = factory)
                    ProgressScreen(
                        viewModel = vm,
                        contentPadding = padding,
                        onPractise = { lessonId -> navController.navigate(Routes.quiz(lessonId)) },
                        onOpenSubject = { subjectId -> navController.navigate(Routes.subject(subjectId)) },
                    )
                }
            }

            composable(Routes.SUBJECT) { entry ->
                val subjectId = entry.arguments?.getString(Routes.ARG_SUBJECT_ID).orEmpty()
                val vm: SubjectDetailViewModel = viewModel(factory = factory)
                SubjectDetailScreen(
                    subjectId = subjectId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenLesson = { lessonId -> navController.navigate(Routes.lesson(lessonId)) },
                    onStartPractice = { lessonId -> navController.navigate(Routes.quiz(lessonId)) },
                )
            }

            composable(Routes.LESSON) { entry ->
                val lessonId = entry.arguments?.getString(Routes.ARG_LESSON_ID).orEmpty()
                val vm: LessonViewModel = viewModel(factory = factory)
                LessonScreen(
                    lessonId = lessonId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onStartPractice = { id -> navController.navigate(Routes.quiz(id)) },
                )
            }

            composable(Routes.QUIZ) { entry ->
                val lessonId = entry.arguments?.getString(Routes.ARG_LESSON_ID).orEmpty()
                val vm: QuizViewModel = viewModel(factory = factory)
                QuizScreen(
                    lessonId = lessonId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onFinished = { sessionId ->
                        navController.navigate(Routes.result(sessionId)) {
                            popUpTo(Routes.QUIZ) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.RESULT) { entry ->
                val sessionId = entry.arguments?.getString(Routes.ARG_SESSION_ID).orEmpty()
                val vm: QuizViewModel = viewModel(factory = factory)
                ResultScreen(
                    sessionId = sessionId,
                    viewModel = vm,
                    onRetry = { lessonId ->
                        navController.navigate(Routes.quiz(lessonId)) {
                            popUpTo(Routes.RESULT) { inclusive = true }
                        }
                    },
                    onBackToSubject = { navController.popBackStack(Routes.HOME, inclusive = false) },
                )
            }

            composable(Routes.SETTINGS) {
                MainShell(navController, Routes.SETTINGS, container, factory) { padding ->
                    val vm: SettingsViewModel = viewModel(factory = factory)
                    Box(Modifier.padding(padding)) {
                        SettingsScreen(
                            viewModel = vm,
                            onBack = { navController.popBackStack() },
                            onOpenPacks = { navController.navigate(Routes.PACKS) },
                            onOpenAbout = { navController.navigate(Routes.ABOUT) },
                            onPreferencesChanged = { rootViewModel.refresh() },
                        )
                    }
                }
            }

            composable(Routes.ABOUT) {
                com.eyadmkv.eduquest.feature.about.AboutScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.PACKS) {
                val vm: ContentPacksViewModel = viewModel(factory = factory)
                ContentPacksScreen(viewModel = vm, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun MainShell(
    navController: NavHostController,
    currentRoute: String,
    container: AppContainer,
    factory: EduQuestViewModelFactory,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit,
) {
    val destinations = listOf(
        MainDestination(Routes.HOME, R.string.nav_home, AppIcons.Home),
        MainDestination(Routes.LEARN, R.string.nav_learn, AppIcons.Book),
        MainDestination(Routes.QUESTS, R.string.nav_quests, AppIcons.Trophy),
        MainDestination(Routes.PROGRESS, R.string.nav_progress, AppIcons.Insights),
        // Settings is a destination, not a hidden route: language, stage, grade, installed
        // content, the privacy note, the reset and About all live behind it, so it needs a door
        // on the same shelf as the tabs rather than only a link from two screens.
        MainDestination(Routes.SETTINGS, R.string.nav_settings, AppIcons.Settings),
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
            ) {
                destinations.forEach { destination ->
                    val selected = backStackEntry?.destination?.hierarchy?.any { it.route == destination.route } == true ||
                        currentRoute == destination.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        // One line, shortened if it must be: a navigation label that wraps to a
                        // second line at large text reads as a layout bug.
                        label = {
                            Text(
                                stringResource(destination.labelRes),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                            indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) { content(padding) }
    }
}

/** Navigating between the four main destinations resets to the graph root rather than stacking. */
private fun NavHostController.navigateMain(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Routes that sit beside each other in the bottom bar: siblings, not a hierarchy. */
private val TabRoutes = setOf(Routes.HOME, Routes.LEARN, Routes.QUESTS, Routes.PROGRESS, Routes.SETTINGS)

private fun isTabSwitch(
    initial: androidx.navigation.NavBackStackEntry,
    target: androidx.navigation.NavBackStackEntry,
): Boolean = initial.destination.route in TabRoutes && target.destination.route in TabRoutes

/**
 * Shared axis X. [forward] is the reading direction of the push: content arrives from the end
 * edge and leaves towards the start edge, so the motion agrees with "deeper".
 */
private fun sharedAxisIn(motionEnabled: Boolean, forward: Boolean, rtl: Boolean): EnterTransition {
    val sign = if (forward == !rtl) 1f else -1f
    val ms = NavMotion.scaled(NavMotion.SharedAxisMs, motionEnabled)
    return fadeIn(tween(ms, easing = NavMotion.EmphasizedDecelerate)) +
        slideInHorizontally(tween(ms, easing = NavMotion.EmphasizedDecelerate)) { offset -> (offset * sign).toInt() }
}

private fun sharedAxisOut(motionEnabled: Boolean, forward: Boolean, rtl: Boolean): ExitTransition {
    val sign = if (forward == !rtl) 1f else -1f
    val ms = NavMotion.scaled(NavMotion.SharedAxisMs, motionEnabled)
    val travel = NavMotion.OutgoingTravel
    return fadeOut(tween(ms, easing = NavMotion.EmphasizedAccelerate)) +
        slideOutHorizontally(tween(ms, easing = NavMotion.EmphasizedAccelerate)) { offset ->
            (-offset * travel * sign).toInt()
        }
}

private fun fadeThroughIn(motionEnabled: Boolean): EnterTransition {
    val ms = NavMotion.scaled(NavMotion.FadeThroughInMs, motionEnabled)
    val delay = NavMotion.scaled(NavMotion.FadeThroughOutMs, motionEnabled)
    return fadeIn(tween(ms, delayMillis = delay, easing = NavMotion.EmphasizedDecelerate)) +
        scaleIn(
            initialScale = if (motionEnabled) NavMotion.IncomingScale else 1f,
            animationSpec = tween(ms, delayMillis = delay, easing = NavMotion.EmphasizedDecelerate),
        )
}

private fun fadeThroughOut(motionEnabled: Boolean): ExitTransition {
    val ms = NavMotion.scaled(NavMotion.FadeThroughOutMs, motionEnabled)
    return fadeOut(tween(ms, easing = NavMotion.EmphasizedAccelerate))
}
