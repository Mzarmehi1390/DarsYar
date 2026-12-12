package com.mzarmehi1390.darsyar.features.dashboard.presentation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSettingsAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSkeletonCard
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.PlannerTaskCard
import com.mzarmehi1390.darsyar.core.designsystem.TaskEditorDialog
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardTaskSummary
import kotlinx.coroutines.launch

data class DashboardUiState(
    val tasks: List<StudyTask> = emptyList(),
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
 * Home page, rebuilt to follow Flutter's dashboard: page heading, the progress
 * hero card, the two quick actions and the upcoming tasks. Nothing here reads
 * the exam or planner schedule, because Flutter keeps those on their own pages.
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
) {
    val tasks = state.tasks
    val errorMessage = state.errorMessage
    // One bounded pass computes every dashboard aggregate.
    val summary = remember(tasks) { DashboardTaskSummary.from(tasks) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var showTaskEditor by remember { mutableStateOf(false) }
    var deletingTask by remember { mutableStateOf<StudyTask?>(null) }
    var isDeletingTask by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        // The floating pill covers the bottom of the screen, so the snackbar is
        // lifted above it instead of appearing underneath.
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = darsYarPageBottomClearance())) },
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
                    subtitle = "برنامه‌ریزی هوشمند برای یادگیری بهتر",
                    icon = Icons.Rounded.AutoStories,
                    trailing = onSettings?.let { action -> { DarsYarSettingsAction(action) } },
                )
            }
            item {
                DashboardProgressCard(
                    completedCount = summary.completedCount,
                    totalCount = summary.totalCount,
                    progress = summary.progress,
                    progressPercent = summary.progressPercent,
                )
            }
            item { DarsYarSectionTitle("دسترسی سریع") }
            item {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 350.dp
                    if (compact) {
                        Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                            DashboardQuickAction(
                                icon = Icons.Rounded.CalendarMonth,
                                title = "برنامه‌ریزی درسی",
                                subtitle = "مدیریت وظایف",
                                tint = Color(0xFFDCE7FF),
                                iconTint = Color(0xFF0B2E73),
                                compact = true,
                                onClick = onPlanner,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            DashboardQuickAction(
                                icon = Icons.Rounded.FactCheck,
                                title = "پاسخ‌برگ آزمون",
                                subtitle = "ثبت پاسخ‌ها",
                                tint = Color(0xFFDCF3FE),
                                iconTint = Color(0xFF08344A),
                                compact = true,
                                onClick = onExams,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardSpacing)) {
                            DashboardQuickAction(
                                icon = Icons.Rounded.CalendarMonth,
                                title = "برنامه‌ریزی درسی",
                                subtitle = "مدیریت وظایف",
                                tint = Color(0xFFDCE7FF),
                                iconTint = Color(0xFF0B2E73),
                                onClick = onPlanner,
                                modifier = Modifier.weight(1f),
                            )
                            DashboardQuickAction(
                                icon = Icons.Rounded.FactCheck,
                                title = "پاسخ‌برگ آزمون",
                                subtitle = "ثبت پاسخ‌ها",
                                tint = Color(0xFFDCF3FE),
                                iconTint = Color(0xFF08344A),
                                onClick = onExams,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "وظایف پیش رو",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(onClick = onPlanner) { Text("مشاهده همه") }
                }
            }
            when {
                state.isLoading -> item {
                    DarsYarSkeletonCard(height = 88.dp)
                }
                errorMessage != null -> item {
                    Text(
                        errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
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
                    )
                }
            }
        }
    }

    if (showTaskEditor) {
        TaskEditorDialog(
            task = editingTask,
            initialDueDate = java.time.LocalDate.now(),
            onDismiss = { showTaskEditor = false },
            onSave = { task ->
                onSaveTask(task) { result ->
                    scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                    if (result is DashboardActionResult.Success) showTaskEditor = false
                }
            },
        )
    }

    deletingTask?.let { task ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!isDeletingTask) deletingTask = null },
            title = { Text("حذف وظیفه") },
            text = { Text("آیا از حذف «${task.title}» مطمئن هستی؟") },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingTask,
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
                ) { Text(if (isDeletingTask) "در حال حذف…" else "حذف", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingTask,
                    onClick = { deletingTask = null },
                ) { Text("انصراف") }
            },
        )
    }
}

/** Progress hero card, matching Flutter's headed glass card. */
@Composable
private fun DashboardProgressCard(
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    progressPercent: Int,
) {
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = if (animationsEnabled) {
            DarsYarMotion.springSpec()
        } else {
            snap()
        },
        label = "dashboard-progress",
    )
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "هر روز، یک قدم به هدفت نزدیک‌تر",
                    modifier = Modifier.weight(1f),
                    // Flutter sets the hero headline at 20 with a tight line height.
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 27.sp),
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.width(DarsYarTokens.cardSpacing))
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(19.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
            Text(
                text = "برنامه‌ات را ساده نگه دار و با استمرار پیش برو.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (totalCount == 0) {
                        "هنوز وظیفه‌ای ثبت نشده است"
                    } else {
                        "وظایف انجام‌شده: ${PersianDigits.format(completedCount)} از ${PersianDigits.format(totalCount)}"
                    },
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${PersianDigits.format(progressPercent)}٪",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarsYarTokens.accent),
                )
            }
        }
    }
}

/** Two large pressable cards with a tinted icon well matching each section. */
@Composable
private fun DashboardQuickAction(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val iconBackground = if (dark) tint.copy(alpha = 0.22f) else tint
    val iconColor = if (dark) DarsYarTokens.accentLight else iconTint
    DarsYarSurface(
        modifier = modifier
            .height(if (compact) 96.dp else 136.dp)
            .clickable(role = Role.Button, onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DarsYarTokens.compactCardContentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardSpacing),
            ) {
                QuickActionIcon(icon, iconBackground, iconColor)
                Column(Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            // The glyph sits at the top and the labels at the bottom, so the
            // card has no dead band under its text.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DarsYarTokens.cardContentPadding),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start,
            ) {
                QuickActionIcon(icon, iconBackground, iconColor)
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                    Text(title, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionIcon(
    icon: ImageVector,
    background: Color,
    color: Color,
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(23.dp),
        )
    }
}

/** Empty state with an icon, a title and an explanation, as in Flutter. */
@Composable
private fun DashboardEmptyTasks(title: String, subtitle: String) {
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        ) {
            Icon(
                imageVector = Icons.Rounded.EventAvailable,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
