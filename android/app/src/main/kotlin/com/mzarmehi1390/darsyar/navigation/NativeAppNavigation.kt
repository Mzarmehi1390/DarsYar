package com.mzarmehi1390.darsyar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.data.AppBackupSettingsGateway
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardActionResult
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardScreen
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardUiState
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardUpcomingExam
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardTodaySummary
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamViewModel
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamsScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerViewModel
import com.mzarmehi1390.darsyar.features.settings.presentation.BackupSettingsScreen
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceRecord
import com.mzarmehi1390.darsyar.features.statistics.domain.StudyRecordSummary
import com.mzarmehi1390.darsyar.features.statistics.presentation.StatisticsScreen
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable private data object HomeRoute
@Serializable private data object PlannerRoute
@Serializable private data object ExamsRoute
@Serializable private data object StatisticsRoute
@Serializable private data object SettingsRoute

@Composable
fun NativeAppNavigation(
    backupSettingsGateway: AppBackupSettingsGateway,
    preferencesRepository: DarsYarPreferencesRepository,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun navigateHome() = navController.navigate(HomeRoute) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun navigatePlanner() = navController.navigate(PlannerRoute) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun navigateExams() = navController.navigate(ExamsRoute) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun navigateStatistics() = navController.navigate(StatisticsRoute) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun navigateSettings() = navController.navigate(SettingsRoute) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    val destinations = listOf(
        AppDestination("خانه", "⌂", currentDestination?.route == HomeRoute::class.qualifiedName, ::navigateHome),
        AppDestination("برنامه‌ریز", "▦", currentDestination?.route == PlannerRoute::class.qualifiedName, ::navigatePlanner),
        AppDestination("آزمون‌ها", "✓", currentDestination?.route == ExamsRoute::class.qualifiedName, ::navigateExams),
        AppDestination("آمار", "▤", currentDestination?.route == StatisticsRoute::class.qualifiedName, ::navigateStatistics),
        AppDestination("تنظیمات", "⚙", currentDestination?.route == SettingsRoute::class.qualifiedName, ::navigateSettings),
    )

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        thickness = 1.dp,
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { destination ->
                            NavigationBarItem(
                                selected = destination.selected,
                                onClick = destination.onClick,
                                icon = {
                                    Text(
                                        destination.symbol,
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                },
                                label = {
                                    Text(
                                        destination.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(navController, startDestination = HomeRoute, modifier = Modifier.padding(padding)) {
                composable<HomeRoute> {
                    val plannerViewModel: PlannerViewModel = hiltViewModel()
                    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
                    val examViewModel: ExamViewModel = hiltViewModel()
                    val examState by examViewModel.uiState.collectAsStateWithLifecycle()
                    val todayDate = LocalDate.now()
                    val today = todayDate.toString()
                    val upcomingExam = remember(examState.sheets, today) {
                        examState.sheets.asSequence()
                            .filter { !it.isCompleted && it.scheduledDate?.let { date -> date >= today } == true }
                            .minByOrNull { it.scheduledDate.orEmpty() }
                            ?.let { DashboardUpcomingExam(it.name, it.scheduledDate.orEmpty()) }
                    }
                    DashboardScreen(
                        state = DashboardUiState(
                            tasks = plannerState.tasks,
                            upcomingExam = upcomingExam,
                            todaySummary = remember(plannerState.tasks, plannerState.sessions, today) {
                                DashboardTodaySummary.from(plannerState.tasks, plannerState.sessions, todayDate)
                            },
                            isLoading = plannerState.isLoading,
                            errorMessage = plannerState.errorMessage,
                        ),
                        onPlanner = ::navigatePlanner,
                        onExams = ::navigateExams,
                        onToggleTask = plannerViewModel::toggleTask,
                        onToggleSession = plannerViewModel::toggleSession,
                        onSaveTask = { task, callback ->
                            plannerViewModel.saveTask(task) { callback(it.toDashboardActionResult()) }
                        },
                        onDeleteTask = { id, callback ->
                            plannerViewModel.deleteTask(id) { callback(it.toDashboardActionResult()) }
                        },
                    )
                }
                composable<PlannerRoute> {
                    val viewModel: PlannerViewModel = hiltViewModel()
                    PlannerScreen(viewModel)
                }
                composable<ExamsRoute> {
                    val viewModel: ExamViewModel = hiltViewModel()
                    ExamsScreen(viewModel)
                }
                composable<StatisticsRoute> {
                    val plannerViewModel: PlannerViewModel = hiltViewModel()
                    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
                    val examViewModel: ExamViewModel = hiltViewModel()
                    val examState by examViewModel.uiState.collectAsStateWithLifecycle()
                    val examPerformance = remember(examState.results) {
                        examState.results.map { ExamPerformanceRecord(it.percentage) }
                    }
                    StatisticsScreen(
                        sessions = plannerState.sessions,
                        tasks = plannerState.tasks,
                        examResults = examPerformance,
                        studyRecords = plannerState.studyRecords.map {
                            StudyRecordSummary(
                                dateKey = it.dateKey,
                                subject = it.subject,
                                durationSeconds = it.durationSeconds,
                                id = it.id,
                                startedAtEpochMillis = it.startedAtEpochMillis,
                            )
                        },
                    )
                }
                composable<SettingsRoute> {
                    BackupSettingsScreen(backupSettingsGateway, preferencesRepository)
                }
            }
        }
    }
}

private fun com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.toDashboardActionResult(): DashboardActionResult =
    when (this) {
        com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Success -> DashboardActionResult.Success
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Invalid -> DashboardActionResult.Invalid(reason)
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Failure -> DashboardActionResult.Failure(cause)
    }

private data class AppDestination(
    val label: String,
    val symbol: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)
