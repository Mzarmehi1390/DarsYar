package com.mzarmehi1390.darsyar.features.dashboard.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarHeaderActions
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSkeletonCard
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSnackbarHost
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.PlannerTaskCard
import com.mzarmehi1390.darsyar.core.designsystem.TaskEditorDialog
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardStudyEntry
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardTaskSummary
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardWeeklyGoalSummary
import com.mzarmehi1390.darsyar.features.dashboard.domain.weekdayInitial
import com.mzarmehi1390.darsyar.features.dashboard.domain.weekdayName
import java.time.LocalDate
import kotlinx.coroutines.launch

data class DashboardUiState(
    val tasks: List<StudyTask> = emptyList(),
    val studyEntries: List<DashboardStudyEntry> = emptyList(),
    val weeklyGoalMinutes: Int = WeeklyStudyGoal.DEFAULT_MINUTES,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

sealed interface DashboardActionResult {
    data object Success : DashboardActionResult
    data class Invalid(val reason: String) : DashboardActionResult
    data class Failure(val cause: Throwable) : DashboardActionResult
}

private fun DashboardActionResult.toUserMessage(): String = when (this) {
    DashboardActionResult.Success -> "عملیات با موفقیت انجام شد"
    is DashboardActionResult.Invalid -> reason
    is DashboardActionResult.Failure -> cause.message ?: "عملیات ناموفق بود"
}

/**
 * Home page, rebuilt as a warm clay studio: a sculpted welcome/progress hero,
 * two large dimensional quick actions and the upcoming task rows. All existing
 * state, task actions, navigation callbacks and message contracts stay intact.
 */
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onPlanner: () -> Unit,
    onExams: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onSaveTask: (StudyTask, (DashboardActionResult) -> Unit) -> Unit,
    onDeleteTask: (String, (DashboardActionResult) -> Unit) -> Unit,
    onSettings: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    onInsights: (() -> Unit)? = null,
    onFlashcards: (() -> Unit)? = null,
    onRescheduleTaskTomorrow: ((StudyTask, (DashboardActionResult) -> Unit) -> Unit)? = null,
    onRescheduleTaskNextWeek: ((StudyTask, (DashboardActionResult) -> Unit) -> Unit)? = null,
    onWeeklyGoalChange: (Int) -> Unit = {},
) {
    val tasks = state.tasks
    val errorMessage = state.errorMessage
    // One bounded pass computes every dashboard aggregate.
    val summary = remember(tasks) { DashboardTaskSummary.from(tasks) }
    val today = LocalDate.now()
    val weeklyGoalSummary = remember(state.studyEntries, state.weeklyGoalMinutes, today) {
        DashboardWeeklyGoalSummary.from(
            records = state.studyEntries,
            goalMinutes = state.weeklyGoalMinutes,
            today = today,
        )
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var showTaskEditor by remember { mutableStateOf(false) }
    var isSavingTask by remember { mutableStateOf(false) }
    var taskSaveError by remember { mutableStateOf<String?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var deletingTask by remember { mutableStateOf<StudyTask?>(null) }
    var isDeletingTask by remember { mutableStateOf(false) }

    LaunchedEffect(showTaskEditor) {
        if (showTaskEditor) taskSaveError = null
    }

    Scaffold(
        containerColor = Color.Transparent,
        // The floating clay dock covers the bottom of the screen, so the
        // snackbar pill is lifted above it instead of appearing underneath.
        snackbarHost = {
            DarsYarSnackbarHost(
                hostState = snackbar,
                modifier = Modifier.padding(bottom = darsYarPageBottomClearance()),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("darsyar_dashboard_scroll_container"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = DarsYarTokens.pageHorizontalPadding,
                end = DarsYarTokens.pageHorizontalPadding,
                top = DarsYarTokens.pageVerticalPadding,
                bottom = darsYarPageBottomClearance(),
            ),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.sectionSpacing),
        ) {
            item {
                DarsYarPageHeader(
                    title = "درس‌یار",
                    subtitle = "وظایف درسی و پیشرفت مطالعه",
                    clayIcon = DarsYarClayIcon.Book,
                    trailing = if (onSearch != null || onSettings != null) {
                        { DarsYarHeaderActions(onSearch = onSearch, onSettings = onSettings) }
                    } else {
                        null
                    },
                )
            }
            item {
                DashboardHeroCard(
                    completedCount = summary.completedCount,
                    totalCount = summary.totalCount,
                    progress = summary.progress,
                    progressPercent = summary.progressPercent,
                    goalMinutes = weeklyGoalSummary.goalMinutes,
                    onEditGoal = { showGoalDialog = true },
                )
            }
            item { WeeklyGoalCard(summary = weeklyGoalSummary, onOpenInsights = onInsights) }
            item { DarsYarSectionTitle("دسترسی سریع") }
            item {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 350.dp
                    if (compact) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                        ) {
                            DashboardQuickAction(
                                icon = DarsYarClayIcon.Planner,
                                title = "برنامه‌ریزی درسی",
                                subtitle = "مدیریت وظایف",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                compact = true,
                                onClick = onPlanner,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            DashboardQuickAction(
                                icon = DarsYarClayIcon.Exams,
                                title = "پاسخ‌برگ آزمون",
                                subtitle = "ثبت پاسخ‌ها",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                compact = true,
                                onClick = onExams,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (onFlashcards != null) {
                                DashboardQuickAction(
                                    icon = DarsYarClayIcon.Flashcards,
                                    title = "فلش‌کارت‌ها",
                                    subtitle = "مرور کارت‌های درسی",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    compact = true,
                                    onClick = onFlashcards,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardSpacing)) {
                                DashboardQuickAction(
                                    icon = DarsYarClayIcon.Planner,
                                    title = "برنامه‌ریزی درسی",
                                    subtitle = "مدیریت وظایف",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    onClick = onPlanner,
                                    modifier = Modifier.weight(1f),
                                )
                                DashboardQuickAction(
                                    icon = DarsYarClayIcon.Exams,
                                    title = "پاسخ‌برگ آزمون",
                                    subtitle = "ثبت پاسخ‌ها",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                    onClick = onExams,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (onFlashcards != null) {
                                DashboardQuickAction(
                                    icon = DarsYarClayIcon.Flashcards,
                                    title = "فلش‌کارت‌ها",
                                    subtitle = "مرور کارت‌های درسی",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    compact = true,
                                    onClick = onFlashcards,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DarsYarSectionTitle(
                        title = "وظایف پیش رو",
                        modifier = Modifier.weight(1f),
                    )
                    DarsYarClayTextButton(
                        text = "مشاهده همه",
                        onClick = onPlanner,
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            when {
                state.isLoading -> item {
                    DarsYarSkeletonCard(height = 96.dp)
                }
                errorMessage != null -> item {
                    DashboardErrorCard(message = errorMessage)
                }
                summary.pendingTasks.isEmpty() -> item {
                    DashboardEmptyTasks(
                        title = "هنوز وظیفه‌ای ثبت نشده",
                        subtitle = "از بخش برنامه‌ریزی، اولین وظیفه‌ات را اضافه کن.",
                    )
                }
                else -> items(summary.pendingTasks, key = StudyTask::id) { task ->
                    PlannerTaskCard(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onEdit = { editingTask = task; showTaskEditor = true },
                        onDelete = { deletingTask = task },
                        onRescheduleTomorrow = onRescheduleTaskTomorrow?.let { reschedule ->
                            {
                                reschedule(task) { result ->
                                    val message = if (result is DashboardActionResult.Success) {
                                        "سررسید «${task.title}» به فردا منتقل شد."
                                    } else {
                                        result.toUserMessage()
                                    }
                                    scope.launch { snackbar.showSnackbar(message) }
                                }
                            }
                        },
                        onRescheduleNextWeek = onRescheduleTaskNextWeek?.let { reschedule ->
                            {
                                reschedule(task) { result ->
                                    val message = if (result is DashboardActionResult.Success) {
                                        "سررسید «${task.title}» به هفتهٔ بعد منتقل شد."
                                    } else {
                                        result.toUserMessage()
                                    }
                                    scope.launch { snackbar.showSnackbar(message) }
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    if (showGoalDialog) {
        WeeklyGoalDialog(
            currentGoalMinutes = weeklyGoalSummary.goalMinutes,
            onDismiss = { showGoalDialog = false },
            onSave = { minutes ->
                onWeeklyGoalChange(minutes)
                showGoalDialog = false
            },
        )
    }

    if (showTaskEditor) {
        TaskEditorDialog(
            task = editingTask,
            initialDueDate = java.time.LocalDate.now(),
            isSaving = isSavingTask,
            saveErrorMessage = taskSaveError,
            onDismiss = {
                if (!isSavingTask) {
                    showTaskEditor = false
                    taskSaveError = null
                }
            },
            onSave = { task ->
                if (!isSavingTask) {
                    isSavingTask = true
                    taskSaveError = null
                    onSaveTask(task) { result ->
                        isSavingTask = false
                        if (result is DashboardActionResult.Success) {
                            showTaskEditor = false
                            taskSaveError = null
                        } else {
                            taskSaveError = result.toUserMessage()
                        }
                        scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                    }
                }
            },
        )
    }

    deletingTask?.let { task ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!isDeletingTask) deletingTask = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .darsYarClaySurface(
                                shape = RoundedCornerShape(16.dp),
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                depth = DarsYarClayDepth.Raised,
                                elevation = DarsYarTokens.clayControlElevation,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        DarsYarClayIcon(
                            icon = DarsYarClayIcon.Delete,
                            contentDescription = null,
                            size = 28.dp,
                            tint = MaterialTheme.colorScheme.error,
                            accent = MaterialTheme.colorScheme.error,
                        )
                    }
                    Text(
                        text = "حذف وظیفه",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            text = { Text("آیا از حذف «${task.title}» مطمئن هستی؟") },
            confirmButton = {
                DarsYarClayTextButton(
                    text = if (isDeletingTask) "در حال حذف…" else "حذف",
                    enabled = !isDeletingTask,
                    contentColor = MaterialTheme.colorScheme.error,
                    onClick = {
                        if (!isDeletingTask) {
                            isDeletingTask = true
                            onDeleteTask(task.id) { result ->
                                scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                                isDeletingTask = false
                                if (result is DashboardActionResult.Success) deletingTask = null
                            }
                        }
                    },
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !isDeletingTask,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { deletingTask = null },
                )
            },
        )
    }
}

/**
 * The dashboard's memorable centerpiece: a warm terracotta clay slab with a
 * welcome message, task progress and the dimensional progress scene. It reads
 * only the aggregates already computed for the dashboard.
 */
@Composable
private fun DashboardHeroCard(
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    progressPercent: Int,
    goalMinutes: Int,
    onEditGoal: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarClaySurface(
                shape = shape,
                containerColor = scheme.primaryContainer,
                depth = DarsYarClayDepth.Floating,
                borderColor = scheme.primary.copy(alpha = 0.26f),
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 340.dp
            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HeroTextColumn(
                        completedCount = completedCount,
                        totalCount = totalCount,
                        progress = progress,
                        progressPercent = progressPercent,
                        goalMinutes = goalMinutes,
                        onEditGoal = onEditGoal,
                        modifier = Modifier.weight(1f),
                    )
                    HeroProgressScene(modifier = Modifier.size(112.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            HeroEyebrow()
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "امروز یک قدم جلوتر",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onPrimaryContainer,
                                lineHeight = 28.sp,
                            )
                        }
                        HeroProgressScene(modifier = Modifier.size(72.dp))
                    }
                    HeroProgressSummary(
                        completedCount = completedCount,
                        totalCount = totalCount,
                        progress = progress,
                        progressPercent = progressPercent,
                    )
                    HeroGoalPill(
                        goalMinutes = goalMinutes,
                        onClick = onEditGoal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTextColumn(
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    progressPercent: Int,
    goalMinutes: Int,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
    ) {
        HeroEyebrow()
        Text(
            text = "امروز یک قدم جلوتر",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            lineHeight = 28.sp,
        )
        HeroProgressSummary(
            completedCount = completedCount,
            totalCount = totalCount,
            progress = progress,
            progressPercent = progressPercent,
        )
        HeroGoalPill(
            goalMinutes = goalMinutes,
            onClick = onEditGoal,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Sculpted goal pill in the progress hero that opens the weekly goal editor. */
@Composable
private fun HeroGoalPill(
    goalMinutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .darsYarPressFeedback(interactionSource, pressedScale = 0.97f)
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "ویرایش هدف هفتگی"
            }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
    ) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Progress,
            contentDescription = null,
            size = 18.dp,
            tint = scheme.primary,
        )
        Text(
            text = "هدف هفتگی: ${PersianDigits.format(goalMinutes)} دقیقه",
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.primary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Edit,
            contentDescription = null,
            size = 16.dp,
            tint = scheme.primary,
        )
    }
}

@Composable
private fun HeroEyebrow() {
    Text(
        text = "مسیر مطالعه",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun HeroProgressSummary(
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    progressPercent: Int,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedPercent by animateIntAsState(
        targetValue = progressPercent,
        animationSpec = if (animationsEnabled) {
            DarsYarMotion.springSpec()
        } else {
            snap()
        },
        label = "dashboard-percent",
    )
    Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (totalCount == 0) {
                    "هنوز وظیفه‌ای ثبت نشده است"
                } else {
                    "${PersianDigits.format(completedCount)} از ${PersianDigits.format(totalCount)} وظیفه انجام شده"
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimaryContainer,
            )
            Box(
                modifier = Modifier
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(999.dp),
                        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.78f),
                        depth = DarsYarClayDepth.Raised,
                        elevation = DarsYarTokens.clayControlElevation,
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "${PersianDigits.format(animatedPercent)}٪",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.primary,
                )
            }
        }
        DarsYarClayProgress(
            progress = progress,
            height = 12.dp,
            containerColor = scheme.onPrimaryContainer.copy(alpha = 0.16f),
            contentColor = scheme.primary,
        )
    }
}

/** A dimensional progress scene: three rising clay bars with a glowing orb. */
@Composable
private fun HeroProgressScene(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = modifier.darsYarClaySurface(
            shape = RoundedCornerShape(32.dp),
            containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.58f),
            depth = DarsYarClayDepth.Recessed,
        ),
        contentAlignment = Alignment.Center,
    ) {
        val iconSize = maxWidth * 0.78f
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Progress,
            contentDescription = null,
            size = iconSize,
            tint = scheme.onPrimaryContainer,
            accent = scheme.secondary,
        )
    }
}

/** A large clay quick-action slab with its own dimensional icon and accent. */
@Composable
private fun DashboardQuickAction(
    icon: DarsYarClayIcon,
    title: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    DarsYarSurface(
        modifier = modifier
            .heightIn(min = if (compact) 108.dp else 158.dp)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.97f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        cornerRadius = 28.dp,
        containerColor = containerColor,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
        interactionSource = interactionSource,
    ) {
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickActionIcon(icon, accentColor)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor,
                        maxLines = 2,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.78f),
                        maxLines = 2,
                    )
                }
                QuickActionArrow(contentColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    QuickActionIcon(icon, accentColor)
                    QuickActionArrow(contentColor)
                }
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor,
                        maxLines = 2,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.78f),
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionIcon(icon: DarsYarClayIcon, accentColor: Color) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(62.dp)
            .darsYarClaySurface(
                shape = RoundedCornerShape(22.dp),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.62f),
                depth = DarsYarClayDepth.Recessed,
            ),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 50.dp,
            tint = accentColor,
            accent = scheme.primary,
        )
    }
}

@Composable
private fun QuickActionArrow(contentColor: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .darsYarClaySurface(
                shape = RoundedCornerShape(17.dp),
                containerColor = contentColor.copy(alpha = 0.12f),
                depth = DarsYarClayDepth.Raised,
                elevation = 1.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = contentColor,
        )
    }
}

/** Empty state with a large dimensional clay star, title and explanation. */
@Composable
private fun DashboardEmptyTasks(title: String, subtitle: String) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(36.dp),
                        containerColor = scheme.primaryContainer.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Sparkle,
                    contentDescription = null,
                    size = 78.dp,
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Clay error panel so a failed read stays readable and consistent. */
@Composable
private fun DashboardErrorCard(message: String) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        containerColor = scheme.errorContainer,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayControlElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(14.dp),
                        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.58f),
                        depth = DarsYarClayDepth.Recessed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Sparkle,
                    contentDescription = null,
                    size = 28.dp,
                    tint = scheme.error,
                    accent = scheme.error,
                )
            }
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = scheme.onErrorContainer,
            )
        }
    }
}



@Composable
private fun WeeklyGoalCard(
    summary: DashboardWeeklyGoalSummary,
    onOpenInsights: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Progress,
                    size = 42.dp,
                    containerColor = scheme.secondaryContainer,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = "هدف مطالعهٔ هفتگی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "هدف: ${PersianDigits.format(summary.goalMinutes)} دقیقه در هفته",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 300.dp || fontScale >= 1.5f
                if (stacked) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        ClayGoalProgressRing(
                            progress = summary.progress,
                            progressPercent = summary.progressPercent,
                            modifier = Modifier.size(104.dp),
                        )
                        GoalRemainingText(
                            summary = summary,
                            centered = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ClayGoalProgressRing(
                            progress = summary.progress,
                            progressPercent = summary.progressPercent,
                            modifier = Modifier.size(96.dp),
                        )
                        GoalRemainingText(
                            summary = summary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            StreakTracker(summary = summary)
            if (onOpenInsights != null) {
                DarsYarClayTextButton(
                    text = "مشاهدهٔ بینش مطالعه",
                    onClick = onOpenInsights,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun GoalRemainingText(
    summary: DashboardWeeklyGoalSummary,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
    ) {
        Text(
            text = if (summary.goalReached) {
                "هدف هفتگی تکمیل شد"
            } else {
                "باقی‌مانده تا هدف: ${PersianDigits.format(summary.remainingMinutes)} دقیقه"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (summary.goalReached) scheme.secondary else scheme.primary,
            textAlign = textAlign,
        )
        val supporting = when {
            !summary.hasStudyRecords -> "هنوز مطالعه‌ای ثبت نشده؛ با یک جلسهٔ تمرکز شروع کن."
            summary.studiedMinutes == 0 -> "در این هفته هنوز دقیقهٔ مطالعه‌ای ثبت نشده است."
            else -> "${PersianDigits.format(summary.studiedMinutes)} دقیقه از " +
                "${PersianDigits.format(summary.goalMinutes)} دقیقه مطالعه شده است."
        }
        Text(
            text = supporting,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = textAlign,
        )
    }
}

@Composable
private fun ClayGoalProgressRing(
    progress: Float,
    progressPercent: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "weekly-goal-ring",
    )
    Box(
        modifier = modifier
            .darsYarClaySurface(
                shape = CircleShape,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Recessed,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "پیشرفت هدف هفتگی: ${PersianDigits.format(progressPercent)} درصد"
                progressBarRangeInfo = ProgressBarRangeInfo(animatedProgress, 0f..1f)
            }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = scheme.surfaceContainerHigh,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = scheme.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "${PersianDigits.format(progressPercent)}٪",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun StreakTracker(summary: DashboardWeeklyGoalSummary) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
        depth = DarsYarClayDepth.Recessed,
        elevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Text(
                    text = "زنجیرهٔ مطالعهٔ ۷ روز اخیر",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = if (summary.streakDays > 0) {
                        "${PersianDigits.format(summary.streakDays)} روز پیاپی مطالعه"
                    } else {
                        "هنوز زنجیره‌ای شروع نشده"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (summary.streakDays > 0) scheme.primary else scheme.onSurfaceVariant,
                    fontWeight = if (summary.streakDays > 0) FontWeight.Bold else FontWeight.Normal,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                summary.lastSevenDays.forEach { day ->
                    val studied = day.studied
                    val dotColor by animateColorAsState(
                        targetValue = if (studied) scheme.primary else scheme.surfaceContainerHigh,
                        animationSpec = if (animationsEnabled) {
                            DarsYarMotion.selectionSpec()
                        } else {
                            snap()
                        },
                        label = "dashboard-streak-dot",
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .darsYarClaySurface(
                                    shape = RoundedCornerShape(12.dp),
                                    containerColor = dotColor,
                                    depth = if (studied) {
                                        DarsYarClayDepth.Raised
                                    } else {
                                        DarsYarClayDepth.Recessed
                                    },
                                    elevation = if (studied) 1.dp else 0.dp,
                                )
                                .semantics {
                                    contentDescription = "${day.weekdayName()}، " +
                                        (if (studied) "مطالعه‌شده" else "بدون مطالعه")
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (studied) {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.Check,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = scheme.onPrimary,
                                    accent = scheme.onPrimary,
                                )
                            }
                        }
                        Text(
                            text = day.weekdayInitial(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (studied) scheme.primary else scheme.onSurfaceVariant,
                            fontWeight = if (studied) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WeeklyGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var minutesText by remember(currentGoalMinutes) {
        mutableStateOf(PersianDigits.format(currentGoalMinutes))
    }
    val parsedMinutes = PersianDigits.toLatinDigits(minutesText).toIntOrNull()
    val validGoal = parsedMinutes != null && WeeklyStudyGoal.isValid(parsedMinutes)
    val presets = listOf(300, 600, 900, 1200)

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Progress,
                    size = 42.dp,
                    containerColor = scheme.secondaryContainer,
                )
                Text(
                    text = "هدف مطالعهٔ هفتگی",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                Text(
                    text = "هدف زمان مطالعه در هفته را بر حسب دقیقه انتخاب کن. " +
                        "هدف فعلی: ${PersianDigits.format(currentGoalMinutes)} دقیقه.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                ) {
                    presets.forEach { preset ->
                        DarsYarClayChip(
                            label = "${PersianDigits.format(preset)} دقیقه",
                            selected = parsedMinutes == preset,
                            onClick = { minutesText = PersianDigits.format(preset) },
                        )
                    }
                }
                DarsYarClayTextField(
                    value = minutesText,
                    onValueChange = { raw ->
                        minutesText = PersianDigits.toPersianDigits(
                            PersianDigits.toLatinDigits(raw).filter(Char::isDigit).take(5),
                        )
                    },
                    label = "دقیقه در هفته",
                    suffix = "دقیقه",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text(
                    text = "هدف باید بین ${PersianDigits.format(WeeklyStudyGoal.MIN_MINUTES)} تا " +
                        "${PersianDigits.format(WeeklyStudyGoal.MAX_MINUTES)} دقیقه باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (validGoal) scheme.onSurfaceVariant else scheme.error,
                )
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیره",
                enabled = validGoal,
                onClick = { parsedMinutes?.let(onSave) },
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                contentColor = scheme.onSurfaceVariant,
            )
        },
    )
}
