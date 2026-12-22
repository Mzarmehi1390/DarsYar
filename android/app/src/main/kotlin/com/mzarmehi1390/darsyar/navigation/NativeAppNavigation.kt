package com.mzarmehi1390.darsyar.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mzarmehi1390.darsyar.data.AppBackupSettingsGateway
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferences
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackdrop
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBottomBar
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBottomBarItem
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarPageBottomClearance
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardStudyEntry
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardActionResult
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardScreen
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardUiState
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamViewModel
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamsScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerViewModel
import com.mzarmehi1390.darsyar.features.planner.domain.TaskRescheduleTarget
import com.mzarmehi1390.darsyar.features.settings.presentation.BackupSettingsScreen
import com.mzarmehi1390.darsyar.flashcards.FlashcardsScreen
import com.mzarmehi1390.darsyar.flashcards.FlashcardsViewModel
import com.mzarmehi1390.darsyar.insights.StudyInsightsScreen
import com.mzarmehi1390.darsyar.insights.StudyInsightsViewModel
import com.mzarmehi1390.darsyar.search.GlobalSearchScreen
import com.mzarmehi1390.darsyar.search.GlobalSearchViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable private data object HomeRoute
@Serializable private data object PlannerRoute
@Serializable private data object ExamsRoute
@Serializable private data object SettingsRoute
@Serializable private data object SearchRoute
@Serializable private data object InsightsRoute
@Serializable private data object FlashcardsRoute

@Composable
fun NativeAppNavigation(
    backupSettingsGateway: AppBackupSettingsGateway,
    preferencesRepository: DarsYarPreferencesRepository,
    plannerOpenRequest: Int = 0,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    var pendingOpenTaskId by remember { mutableStateOf<String?>(null) }
    var pendingOpenPlannerDateIso by remember { mutableStateOf<String?>(null) }
    var pendingOpenExamSheetId by remember { mutableStateOf<String?>(null) }
    var pendingOpenExamResultId by remember { mutableStateOf<String?>(null) }
    var pendingOpenFlashcardDeckId by remember { mutableStateOf<String?>(null) }

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToSettings() {
        navController.navigate(SettingsRoute) { launchSingleTop = true }
    }

    fun navigateToSearch() {
        navController.navigate(SearchRoute) { launchSingleTop = true }
    }

    fun navigateToInsights() {
        navController.navigate(InsightsRoute) { launchSingleTop = true }
    }

    fun navigateToFlashcards() {
        navController.navigate(FlashcardsRoute) { launchSingleTop = true }
    }

    fun openFromSearch(route: Any) {
        navController.popBackStack()
        navController.navigate(route) { launchSingleTop = true }
    }

    // The three primary tabs match Flutter's main study destinations. Settings
    // is a header action instead of a bottom-bar destination.
    val destinations = listOf(
        AppDestination("خانه", DarsYarClayIcon.Home, currentDestination?.hasRoute(HomeRoute::class) == true) { navigateTo(HomeRoute) },
        AppDestination("برنامه‌ریزی", DarsYarClayIcon.Planner, currentDestination?.hasRoute(PlannerRoute::class) == true) { navigateTo(PlannerRoute) },
        AppDestination("پاسخ‌برگ", DarsYarClayIcon.Exams, currentDestination?.hasRoute(ExamsRoute::class) == true) { navigateTo(ExamsRoute) },
    )

    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    // The bar is opaque and owns the gesture area below it, so the shell
    // measures it and hands every page the exact height to leave free at the end.
    val density = LocalDensity.current
    var barHeight by remember { mutableStateOf(0.dp) }
    // Read once in composition: SideEffect cannot touch composable insets.
    val navBarInsetDp = with(density) {
        WindowInsets.navigationBars.getBottom(density).toDp()
    }
    val pageBottomClearance = if (barHeight > 0.dp) {
        barHeight + DarsYarTokens.pageBottomGap
    } else {
        DarsYarTokens.pageBottomClearance
    }

    CompositionLocalProvider(LocalDarsYarPageBottomClearance provides pageBottomClearance) {
        Box(Modifier.fillMaxSize()) {
            // The backdrop paints once behind the whole shell, like Flutter's
            // GlassAmbientBackground.
            DarsYarBackdrop()
            // Let route content extend behind the bar. The bottom system inset is
            // consumed here because the bar fills it; scroll pages add their own
            // end clearance.
            NavHost(
                navController,
                startDestination = HomeRoute,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .consumeWindowInsets(WindowInsets.navigationBars)
                    .background(Color.Transparent),
                enterTransition = {
                    if (animationsEnabled) {
                        fadeIn(animationSpec = DarsYarMotion.fadeSpec()) +
                            slideInVertically(
                                initialOffsetY = { height -> height / 24 },
                                animationSpec = DarsYarMotion.springSpec(),
                            ) +
                            scaleIn(
                                initialScale = 0.965f,
                                animationSpec = DarsYarMotion.springSpec(),
                            )
                    } else {
                        EnterTransition.None
                    }
                },
                exitTransition = {
                    if (animationsEnabled) {
                        fadeOut(animationSpec = DarsYarMotion.fadeSpec()) +
                            slideOutVertically(
                                targetOffsetY = { height -> -height / 48 },
                                animationSpec = DarsYarMotion.springSpec(),
                            ) +
                            scaleOut(
                                targetScale = 0.985f,
                                animationSpec = DarsYarMotion.springSpec(),
                            )
                    } else {
                        ExitTransition.None
                    }
                },
                popEnterTransition = {
                    if (animationsEnabled) {
                        fadeIn(animationSpec = DarsYarMotion.fadeSpec()) +
                            slideInVertically(
                                initialOffsetY = { height -> -height / 32 },
                                animationSpec = DarsYarMotion.springSpec(),
                            ) +
                            scaleIn(
                                initialScale = 0.975f,
                                animationSpec = DarsYarMotion.springSpec(),
                            )
                    } else {
                        EnterTransition.None
                    }
                },
                popExitTransition = {
                    if (animationsEnabled) {
                        fadeOut(animationSpec = DarsYarMotion.fadeSpec()) +
                            slideOutVertically(
                                targetOffsetY = { height -> height / 48 },
                                animationSpec = DarsYarMotion.springSpec(),
                            ) +
                            scaleOut(
                                targetScale = 0.985f,
                                animationSpec = DarsYarMotion.springSpec(),
                            )
                    } else {
                        ExitTransition.None
                    }
                },
            ) {
                composable<HomeRoute> {
                    val plannerViewModel: PlannerViewModel = hiltViewModel()
                    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
                    val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle(
                        initialValue = DarsYarPreferences(),
                    )
                    val scope = rememberCoroutineScope()
                    val studyEntries = remember(plannerState.studyRecords) {
                        plannerState.studyRecords.map { record ->
                            DashboardStudyEntry(
                                dateKey = record.dateKey,
                                durationSeconds = record.durationSeconds,
                            )
                        }
                    }
                    DashboardScreen(
                        state = DashboardUiState(
                            tasks = plannerState.tasks,
                            studyEntries = studyEntries,
                            weeklyGoalMinutes = preferences.weeklyGoalMinutes,
                            isLoading = plannerState.isLoading,
                            errorMessage = plannerState.errorMessage,
                        ),
                        onPlanner = { navigateTo(PlannerRoute) },
                        onExams = { navigateTo(ExamsRoute) },
                        onToggleTask = plannerViewModel::toggleTask,
                        onSaveTask = { task, callback ->
                            plannerViewModel.saveTask(task) { callback(it.toDashboardActionResult()) }
                        },
                        onDeleteTask = { id, callback ->
                            plannerViewModel.deleteTask(id) { callback(it.toDashboardActionResult()) }
                        },
                        onSettings = ::navigateToSettings,
                        onSearch = ::navigateToSearch,
                        onInsights = ::navigateToInsights,
                        onFlashcards = ::navigateToFlashcards,
                        onRescheduleTaskTomorrow = { task, callback ->
                            plannerViewModel.rescheduleTask(
                                task = task,
                                target = TaskRescheduleTarget.Tomorrow,
                            ) { callback(it.toDashboardActionResult()) }
                        },
                        onRescheduleTaskNextWeek = { task, callback ->
                            plannerViewModel.rescheduleTask(
                                task = task,
                                target = TaskRescheduleTarget.NextWeek,
                            ) { callback(it.toDashboardActionResult()) }
                        },
                        onWeeklyGoalChange = { minutes ->
                            scope.launch {
                                preferencesRepository.setWeeklyGoalMinutes(minutes)
                            }
                        },
                    )
                }
                composable<PlannerRoute> {
                    val viewModel: PlannerViewModel = hiltViewModel()
                    PlannerScreen(
                        viewModel,
                        onSettings = ::navigateToSettings,
                        onSearch = ::navigateToSearch,
                        openTaskId = pendingOpenTaskId,
                        openDateIso = pendingOpenPlannerDateIso,
                        onOpenTaskHandled = { pendingOpenTaskId = null },
                        onOpenDateHandled = { pendingOpenPlannerDateIso = null },
                    )
                }
                composable<ExamsRoute> {
                    val viewModel: ExamViewModel = hiltViewModel()
                    ExamsScreen(
                        viewModel,
                        onSettings = ::navigateToSettings,
                        onSearch = ::navigateToSearch,
                        openSheetId = pendingOpenExamSheetId,
                        openResultId = pendingOpenExamResultId,
                        onOpenSheetHandled = { pendingOpenExamSheetId = null },
                        onOpenResultHandled = { pendingOpenExamResultId = null },
                    )
                }
                composable<SearchRoute> {
                    val searchViewModel: GlobalSearchViewModel = hiltViewModel()
                    GlobalSearchScreen(
                        viewModel = searchViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenTask = { taskId ->
                            pendingOpenTaskId = taskId
                            openFromSearch(PlannerRoute)
                        },
                        onOpenPlannerDate = { dateIso ->
                            pendingOpenPlannerDateIso = dateIso
                            openFromSearch(PlannerRoute)
                        },
                        onOpenExamSheet = { sheetId ->
                            pendingOpenExamSheetId = sheetId
                            openFromSearch(ExamsRoute)
                        },
                        onOpenExamResult = { resultId ->
                            pendingOpenExamResultId = resultId
                            openFromSearch(ExamsRoute)
                        },
                        onOpenFlashcardDeck = { deckId ->
                            pendingOpenFlashcardDeckId = deckId
                            openFromSearch(FlashcardsRoute)
                        },
                    )
                }
                composable<InsightsRoute> {
                    val insightsViewModel: StudyInsightsViewModel = hiltViewModel()
                    StudyInsightsScreen(
                        viewModel = insightsViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<FlashcardsRoute> {
                    val flashcardsViewModel: FlashcardsViewModel = hiltViewModel()
                    FlashcardsScreen(
                        viewModel = flashcardsViewModel,
                        onBack = { navController.popBackStack() },
                        openDeckId = pendingOpenFlashcardDeckId,
                        onOpenDeckHandled = { pendingOpenFlashcardDeckId = null },
                    )
                }
                composable<SettingsRoute> {
                    BackupSettingsScreen(
                        gateway = backupSettingsGateway,
                        preferencesRepository = preferencesRepository,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
            LaunchedEffect(plannerOpenRequest) {
                if (plannerOpenRequest > 0) navigateTo(PlannerRoute)
            }
            // Settings is a pushed page, not a tab: like Flutter, it shows without
            // the bottom bar and its content clears only the gesture area.
            val showBar = currentDestination?.hasRoute(HomeRoute::class) == true ||
                currentDestination?.hasRoute(PlannerRoute::class) == true ||
                currentDestination?.hasRoute(ExamsRoute::class) == true
            if (showBar) {
                DarsYarBottomBar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .testTag("darsyar_bottom_navigation")
                        .onSizeChanged { size ->
                            // Includes the gesture-bar strip the bar fills itself,
                            // which is exactly what the pages have to clear.
                            barHeight = with(density) { size.height.toDp() }
                        },
                ) {
                    destinations.forEach { destination ->
                        DarsYarBottomBarItem(
                            label = destination.label,
                            icon = destination.icon,
                            selected = destination.selected,
                            onClick = destination.onClick,
                        )
                    }
                }
            } else {
                // WindowInsets.navigationBars is a composable property, so it is
                // read in composition and only the assignment runs in the effect.
                SideEffect { barHeight = navBarInsetDp }
            }
        }
    }
}

private fun com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.toDashboardActionResult() =
    when (this) {
        com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Success -> DashboardActionResult.Success
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Invalid -> DashboardActionResult.Invalid(reason)
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Failure -> DashboardActionResult.Failure(cause)
    }

private data class AppDestination(
    val label: String,
    val icon: DarsYarClayIcon,
    val selected: Boolean,
    val onClick: () -> Unit,
)
