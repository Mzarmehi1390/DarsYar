package com.mzarmehi1390.darsyar.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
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
    // from the published app recognises the same navigation. The selected tab is
    // resolved from the route type, not from a class-name string, so it keeps
    // working in the minified release build.
    val destinations = listOf(
        AppDestination("خانه", Icons.Rounded.GridView, currentDestination?.hasRoute(HomeRoute::class) == true) { navigateTo(HomeRoute) },
        AppDestination("برنامه‌ریزی", Icons.Rounded.CalendarMonth, currentDestination?.hasRoute(PlannerRoute::class) == true) { navigateTo(PlannerRoute) },
        AppDestination("پاسخ‌برگ", Icons.Rounded.FactCheck, currentDestination?.hasRoute(ExamsRoute::class) == true) { navigateTo(ExamsRoute) },
        AppDestination("تنظیمات", Icons.Rounded.Tune, currentDestination?.hasRoute(SettingsRoute::class) == true) { navigateTo(SettingsRoute) },
    )

    Box(Modifier.fillMaxSize()) {
        // The backdrop paints once behind the whole shell, like Flutter's
        // GlassAmbientBackground.
        DarsYarBackdrop()
        Scaffold(
            containerColor = Color.Transparent,
            // One detached pill replaces the full-width bar, so the shell does
            // not run an opaque strip across the bottom of every screen.
            bottomBar = { DarsYarNavigationPill(destinations) },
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

/**
 * Detached, rounded tab bar.
 *
 * Each tab is an icon over its label inside a tinted selected pill, so the four
 * destinations read as one quiet control instead of an opaque strip. The shell
 * keeps Flutter's labels, and every tab exposes its text plus a selected state
 * that the navigation smoke test asserts.
 */
@Composable
private fun DarsYarNavigationPill(destinations: List<AppDestination>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            // Keep the material confined to the pill; do not wash out scroll content behind it.
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { destination ->
                    DestinationTab(destination, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DestinationTab(destination: AppDestination, modifier: Modifier = Modifier) {
    val contentColor = if (destination.selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val tabBackground = if (destination.selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(tabBackground)
            .selectable(
                selected = destination.selected,
                role = Role.Tab,
                onClick = destination.onClick,
            )
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = destination.label,
            color = contentColor,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
        )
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
