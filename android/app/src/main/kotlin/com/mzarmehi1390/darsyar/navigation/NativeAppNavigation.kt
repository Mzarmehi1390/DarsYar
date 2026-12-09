package com.mzarmehi1390.darsyar.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.data.AppBackupSettingsGateway
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackdrop
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardActionResult
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardScreen
import com.mzarmehi1390.darsyar.features.dashboard.presentation.DashboardUiState
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamViewModel
import com.mzarmehi1390.darsyar.features.exams.presentation.ExamsScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerScreen
import com.mzarmehi1390.darsyar.features.planner.presentation.PlannerViewModel
import com.mzarmehi1390.darsyar.features.settings.presentation.BackupSettingsScreen
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceRecord
import com.mzarmehi1390.darsyar.features.statistics.domain.StudyRecordSummary
import com.mzarmehi1390.darsyar.features.statistics.presentation.StatisticsScreen
import kotlinx.serialization.Serializable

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

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // The four tabs and their glyphs match the Flutter shell, so a user moving
    // from the published app recognises the same navigation.
    val destinations = listOf(
        AppDestination("خانه", Icons.Rounded.GridView, currentDestination?.route == HomeRoute::class.qualifiedName) { navigateTo(HomeRoute) },
        AppDestination("برنامه‌ریزی", Icons.Rounded.CalendarMonth, currentDestination?.route == PlannerRoute::class.qualifiedName) { navigateTo(PlannerRoute) },
        AppDestination("پاسخ‌برگ", Icons.Rounded.FactCheck, currentDestination?.route == ExamsRoute::class.qualifiedName) { navigateTo(ExamsRoute) },
        AppDestination("تنظیمات", Icons.Rounded.Tune, currentDestination?.route == SettingsRoute::class.qualifiedName) { navigateTo(SettingsRoute) },
    )

    Box(Modifier.fillMaxSize()) {
        // The atmospheric backdrop paints once behind the whole shell, like
        // Flutter's GlassAmbientBackground.
        DarsYarBackdrop()
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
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
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label,
                                    )
                                },
                                label = {
                                    Text(
                                        destination.label,
                                        fontSize = 10.5.sp,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController,
                startDestination = HomeRoute,
                modifier = Modifier
                    .padding(padding)
                    .background(Color.Transparent),
            ) {
                composable<HomeRoute> {
                    val plannerViewModel: PlannerViewModel = hiltViewModel()
                    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
                    DashboardScreen(
                        state = DashboardUiState(
                            tasks = plannerState.tasks,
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
                    )
                }
                composable<PlannerRoute> {
                    val viewModel: PlannerViewModel = hiltViewModel()
                    PlannerScreen(viewModel, onStatistics = { navigateTo(StatisticsRoute) })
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

private fun com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.toDashboardActionResult() =
    when (this) {
        com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Success -> DashboardActionResult.Success
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Invalid -> DashboardActionResult.Invalid(reason)
        is com.mzarmehi1390.darsyar.features.planner.presentation.PlannerActionResult.Failure -> DashboardActionResult.Failure(cause)
    }

private data class AppDestination(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)
