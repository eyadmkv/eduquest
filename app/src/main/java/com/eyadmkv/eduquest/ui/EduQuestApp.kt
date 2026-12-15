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
import androidx.compose.foundation.layout.heightIn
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
import com.eyadmkv.eduquest.core.designsystem.theme.Motion
import com.eyadmkv.eduquest.core.designsystem.theme.NavMotion
import com.eyadmkv.eduquest.core.designsystem.theme.pressScale
import com.eyadmkv.eduquest.core.net.OfflineStrip
import com.eyadmkv.eduquest.core.net.rememberOnline
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    /** The same drawing, closed and filled, for the tab the learner is on. */
    val iconSelected: androidx.compose.ui.graphics.vector.ImageVector = icon,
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
                        onStartMastery = { unitId ->
                            navController.navigate(
                                Routes.challenge(unitId, com.eyadmkv.eduquest.domain.model.ChallengeKind.MASTERY.name),
                            )
                        },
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
                    onOpenChallenge = { unitId, kind -> navController.navigate(Routes.challenge(unitId, kind)) },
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
                    onBackToSubject = { subjectId ->
                        val target = Routes.resultBackTarget(subjectId)
                        if (target == null) {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        } else {
                            // Unwind to Home first: the subject sits under the lesson, the quiz and
                            // this result, so popping to Home and pushing the subject lands on the
                            // subject itself rather than stacking a second copy on the back stack.
                            navController.navigate(target) {
                                popUpTo(Routes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }

            composable(
                Routes.CHALLENGE,
                arguments = listOf(
                    androidx.navigation.navArgument(Routes.ARG_UNIT_ID) { type = androidx.navigation.NavType.StringType },
                    androidx.navigation.navArgument(Routes.ARG_KIND) { type = androidx.navigation.NavType.StringType },
                ),
            ) { entry ->
                val unitId = entry.arguments?.getString(Routes.ARG_UNIT_ID).orEmpty()
                val kind = com.eyadmkv.eduquest.domain.model.ChallengeKind.valueOf(
                    entry.arguments?.getString(Routes.ARG_KIND) ?: com.eyadmkv.eduquest.domain.model.ChallengeKind.TIMED.name,
                )
                val vm: com.eyadmkv.eduquest.feature.challenge.ChallengeViewModel = viewModel(factory = factory)
                val state by vm.state.collectAsStateWithLifecycle()
                val languageTag = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].toLanguageTag()
                androidx.compose.runtime.LaunchedEffect(unitId, kind, languageTag) {
                    vm.load(unitId, kind, languageTag)
                }
                val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                val back = { navController.popBackStack(); Unit }
                when (state.phase) {
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.LOADING ->
                        com.eyadmkv.eduquest.core.designsystem.component.LoadingState()
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.ENTRY ->
                        com.eyadmkv.eduquest.feature.challenge.ChallengeEntryScreen(
                            state = state.ui,
                            onStart = { vm.start(fontScale) },
                            onBack = back,
                            onNotNow = back,
                        )
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.IN_PROGRESS ->
                        com.eyadmkv.eduquest.feature.challenge.ChallengeProgressScreen(
                            state = state.ui,
                            onSelect = vm::select,
                            onNext = vm::next,
                            onBack = { vm.finish() },
                        )
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.RESULT ->
                        com.eyadmkv.eduquest.feature.challenge.ChallengeResultScreen(
                            state = state.ui,
                            onReview = vm::review,
                            onAgain = vm::again,
                            onDone = back,
                            onBack = back,
                        )
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.REVIEW ->
                        com.eyadmkv.eduquest.feature.challenge.ChallengeReviewScreen(
                            state = state.ui,
                            onBack = vm::backToResult,
                        )
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.LOCKED ->
                        com.eyadmkv.eduquest.feature.challenge.ChallengeLockedScreen(
                            state = state.ui,
                            onGoToUnit = back,
                            onBack = back,
                        )
                    com.eyadmkv.eduquest.feature.challenge.ChallengePhase.UNAVAILABLE ->
                        com.eyadmkv.eduquest.core.designsystem.component.EmptyState(
                            icon = com.eyadmkv.eduquest.ui.component.AppIcons.Lock,
                            title = stringResource(R.string.challenge_locked_headline),
                            body = stringResource(R.string.challenge_locked_body, state.ui.topicName, state.ui.neededQuestions, state.ui.reviewedQuestions),
                        )
                }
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
                com.eyadmkv.eduquest.feature.about.AboutScreen(
                    profileStore = container.profileStore,
                    onBack = { navController.popBackStack() },
                )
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
        MainDestination(Routes.HOME, R.string.nav_home, AppIcons.NavHome, AppIcons.NavHomeFilled),
        MainDestination(Routes.LEARN, R.string.nav_learn, AppIcons.NavLearn, AppIcons.NavLearnFilled),
        MainDestination(Routes.QUESTS, R.string.nav_quests, AppIcons.NavQuests, AppIcons.NavQuestsFilled),
        MainDestination(
            Routes.PROGRESS,
            R.string.nav_progress,
            AppIcons.NavProgress,
            AppIcons.NavProgressFilled,
        ),
        // Settings is a destination, not a hidden route: language, stage, grade, installed
        // content, the privacy note, the reset and About all live behind it, so it needs a door
        // on the same shelf as the tabs rather than only a link from two screens.
        MainDestination(
            Routes.SETTINGS,
            R.string.nav_settings,
            AppIcons.NavSettings,
            AppIcons.NavSettingsFilled,
        ),
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val online = rememberOnline()
    val haptic = LocalHapticFeedback.current
    Scaffold(
        // Only when there is no connection, and only for as long as that lasts: the strip is the
        // Scaffold's top bar rather than an overlay, so the page below it is never covered.
        topBar = { OfflineStrip(visible = !online) },
        bottomBar = {
            // The bar takes its own height at the default scale and grows for the wrapped labels
            // at large text, so nothing is clipped and nothing disappears.
            val navDensity = androidx.compose.ui.platform.LocalDensity.current
            val fontScale = navDensity.fontScale
            val largeTextNav = fontScale >= 1.5f
            val navLabels = destinations.map { stringResource(it.labelRes) }
            val navLabelStyle = if (!largeTextNav) {
                androidx.compose.material3.MaterialTheme.typography.labelMedium
            } else {
                navLabelStyleFor(navLabels, fontScale, navDensity)
            }
            NavigationBar(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                modifier = Modifier.heightIn(min = 80.dp),
            ) {
                destinations.forEach { destination ->
                    val selected = backStackEntry?.destination?.hierarchy?.any { it.route == destination.route } == true ||
                        currentRoute == destination.route
                    val interaction = androidx.compose.runtime.remember { MutableInteractionSource() }
                    NavigationBarItem(
                        selected = selected,
                        interactionSource = interaction,
                        modifier = Modifier.pressScale(interaction, pressedScale = 0.94f),
                        onClick = {
                            if (!selected) {
                                // The bar is the one control a thumb finds without looking, so a
                                // tab change is confirmed in the hand as well as on the screen.
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                if (selected) destination.iconSelected else destination.icon,
                                contentDescription = null,
                            )
                        },
                        // The label is kept at every font scale: the person who turned the text up
                        // is the one who most needs to read which tab is which. Above 1.5x the five
                        // labels cannot fit on one line, so they wrap to two and the bar grows to
                        // hold them rather than truncating them.
                        label = {
                            Text(
                                stringResource(destination.labelRes),
                                style = navLabelStyle,
                                maxLines = if (largeTextNav) 2 else 1,
                                // Every tab reserves the second line at large text, so the icons and
                                // labels of all five line up instead of stepping down the bar.
                                minLines = if (largeTextNav) 2 else 1,
                                overflow = if (largeTextNav) TextOverflow.Visible else TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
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

/**
 * The label size for the navigation bar at a large font scale.
 *
 * Five tabs on a phone leave about 82dp each. At a full 2x the label text is 24sp, so even the
 * word "Home" is wider than its slot and Compose breaks it mid-word ("Hom/e"), which is not a
 * label any more. The label still grows with the system setting, but only as far as the longest
 * word in the current language can go while staying whole, so nothing truncates and nothing is
 * broken across lines. Measured per language, because the Arabic labels are different lengths.
 */
@androidx.compose.runtime.Composable
private fun navLabelStyleFor(
    labels: List<String>,
    fontScale: Float,
    density: androidx.compose.ui.unit.Density,
): androidx.compose.ui.text.TextStyle {
    val base = androidx.compose.material3.MaterialTheme.typography.labelMedium
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val slot = with(density) { (411.dp / labels.size).toPx() } - with(density) { 18.dp.toPx() }
    var chosen = 1f
    var scale = fontScale
    while (scale >= 1f) {
        val style = base.copy(fontSize = base.fontSize * (scale / fontScale))
        val fits = labels.all { label ->
            label.split(' ').all { word ->
                measurer.measure(word, style = style, maxLines = 1).size.width <= slot
            }
        }
        if (fits) {
            chosen = scale
            break
        }
        scale -= 0.05f
    }
    return base.copy(fontSize = base.fontSize * (chosen / fontScale))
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
    // Position runs on a spring so an interrupted push keeps its velocity; only the fade is timed.
    return fadeIn(tween(ms, easing = NavMotion.EmphasizedDecelerate)) +
        slideInHorizontally(Motion.slide(motionEnabled)) { offset -> (offset * sign).toInt() }
}

private fun sharedAxisOut(motionEnabled: Boolean, forward: Boolean, rtl: Boolean): ExitTransition {
    val sign = if (forward == !rtl) 1f else -1f
    val ms = NavMotion.scaled(NavMotion.SharedAxisMs, motionEnabled)
    val travel = NavMotion.OutgoingTravel
    return fadeOut(tween(ms, easing = NavMotion.EmphasizedAccelerate)) +
        slideOutHorizontally(Motion.slide(motionEnabled)) { offset ->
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
