package com.mzarmehi1390.darsyar.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarGlassBackground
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

    fun navigateToSettings() {
        navController.navigate(SettingsRoute) { launchSingleTop = true }
    }

    // The three primary tabs match Flutter's main study destinations. Settings
    // is a header action instead of a bottom-tab destination.
    val destinations = listOf(
        AppDestination("خانه", Icons.Rounded.GridView, currentDestination?.hasRoute(HomeRoute::class) == true) { navigateTo(HomeRoute) },
        AppDestination("برنامه‌ریزی", Icons.Rounded.CalendarMonth, currentDestination?.hasRoute(PlannerRoute::class) == true) { navigateTo(PlannerRoute) },
        AppDestination("پاسخ‌برگ", Icons.Rounded.FactCheck, currentDestination?.hasRoute(ExamsRoute::class) == true) { navigateTo(ExamsRoute) },
    )

    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    // The pill floats over the scrolling pages, so the shell measures it and
    // hands every page the exact height its content must leave free at the end.
    val density = LocalDensity.current
    var pillOverlayHeight by remember { mutableStateOf(0.dp) }
    val pageBottomClearance = if (pillOverlayHeight > 0.dp) {
        pillOverlayHeight + DarsYarTokens.pageBottomGap
    } else {
        DarsYarTokens.pageBottomClearance
    }

    CompositionLocalProvider(LocalDarsYarPageBottomClearance provides pageBottomClearance) {
        Box(Modifier.fillMaxSize()) {
            // The backdrop paints once behind the whole shell, like Flutter's
            // GlassAmbientBackground.
            DarsYarBackdrop()
            // Let route content extend behind the pill. Consume the bottom system inset
            // instead of reserving it above the overlay; scroll pages add their own end clearance.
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
                        fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                            slideInVertically(
                                initialOffsetY = { height -> height / 24 },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                    } else {
                        EnterTransition.None
                    }
                },
                exitTransition = {
                    if (animationsEnabled) {
                        fadeOut(animationSpec = tween(durationMillis = 120)) +
                            slideOutVertically(
                                targetOffsetY = { height -> -height / 48 },
                                animationSpec = tween(durationMillis = 140, easing = FastOutLinearInEasing),
                            )
                    } else {
                        ExitTransition.None
                    }
                },
                popEnterTransition = {
                    if (animationsEnabled) {
                        fadeIn(animationSpec = tween(durationMillis = 150)) +
                            slideInVertically(
                                initialOffsetY = { height -> -height / 32 },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                    } else {
                        EnterTransition.None
                    }
                },
                popExitTransition = {
                    if (animationsEnabled) {
                        fadeOut(animationSpec = tween(durationMillis = 110)) +
                            slideOutVertically(
                                targetOffsetY = { height -> height / 48 },
                                animationSpec = tween(durationMillis = 120, easing = FastOutLinearInEasing),
                            )
                    } else {
                        ExitTransition.None
                    }
                },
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
                    onSettings = ::navigateToSettings,
                )
            }
            composable<PlannerRoute> {
                val viewModel: PlannerViewModel = hiltViewModel()
                PlannerScreen(
                    viewModel,
                    onStatistics = { navController.navigate(StatisticsRoute) { launchSingleTop = true } },
                    onSettings = ::navigateToSettings,
                )
            }
            composable<ExamsRoute> {
                val viewModel: ExamViewModel = hiltViewModel()
                ExamsScreen(viewModel, onSettings = ::navigateToSettings)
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
                    onBack = { navController.popBackStack() },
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
                    onSettings = ::navigateToSettings,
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
            DarsYarNavigationPill(
                destinations,
                Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        // Includes the pill, its margins and the gesture-bar strip
                        // below it, which is what the pages have to clear.
                        pillOverlayHeight = with(density) { size.height.toDp() }
                    },
            )
        }
    }
}

/**
 * Detached, rounded tab bar.
 *
 * Each tab is an icon over its label inside a tinted selected pill, so the three
 * primary destinations read as one quiet control instead of an opaque strip.
 * Every tab exposes its text plus a selected state
 * that the navigation smoke test asserts.
 */
@Composable
private fun DarsYarNavigationPill(
    destinations: List<AppDestination>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = DarsYarTokens.navigationPillHorizontalInset,
                    top = DarsYarTokens.navigationPillVerticalMargin,
                    end = DarsYarTokens.navigationPillHorizontalInset,
                    bottom = 0.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val pillShape = RoundedCornerShape(DarsYarTokens.navigationPillCornerRadius)
            Surface(
                modifier = Modifier.fillMaxWidth().darsYarGlassBackground(
                    shape = pillShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = pillShape,
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 0.dp,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = DarsYarTokens.navigationPillContentPadding,
                            vertical = DarsYarTokens.navigationPillTabVerticalPadding,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    destinations.forEach { destination ->
                        DestinationTab(destination, Modifier.weight(1f))
                    }
                }
            }
        }
        // The gap under the pill and the gesture-bar area are solid, so scrolled
        // content never shows as a strip between the pill and the system bar.
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(DarsYarTokens.navigationPillVerticalMargin)
                .background(MaterialTheme.colorScheme.background),
        )
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(MaterialTheme.colorScheme.background),
        )
    }
}

@Composable
private fun DestinationTab(destination: AppDestination, modifier: Modifier = Modifier) {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val primary = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val contentColor by animateColorAsState(
        targetValue = if (destination.selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "navigation-tab-tint",
    )
    val tabBackground by animateColorAsState(
        targetValue = if (destination.selected) primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "navigation-tab-background",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (destination.selected) 1.06f else 1f,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "navigation-tab-icon-scale",
    )
    val iconWellAlpha by animateFloatAsState(
        targetValue = if (destination.selected) 1f else 0f,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "navigation-tab-icon-well",
    )
    val iconWellShape = RoundedCornerShape(DarsYarTokens.navigationPillIconWellCornerRadius)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(DarsYarTokens.navigationPillTabCornerRadius))
            .background(tabBackground)
            .selectable(
                selected = destination.selected,
                role = Role.Tab,
                onClick = destination.onClick,
            )
            .padding(vertical = DarsYarTokens.navigationPillTabVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Box(
            modifier = Modifier.size(DarsYarTokens.navigationPillIconWellSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(DarsYarTokens.navigationPillIconWellSize)
                    .graphicsLayer {
                        alpha = iconWellAlpha
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    .darsYarGlassBackground(
                        shape = iconWellShape,
                        containerColor = primary.copy(alpha = if (dark) 0.22f else 0.16f),
                        borderColor = primary.copy(alpha = 0.32f),
                    ),
            )
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(DarsYarTokens.navigationPillIconSize).graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            )
        }
        Text(
            text = destination.label,
            color = contentColor,
            fontSize = DarsYarTokens.navigationPillLabelSize,
            lineHeight = 13.sp,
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
