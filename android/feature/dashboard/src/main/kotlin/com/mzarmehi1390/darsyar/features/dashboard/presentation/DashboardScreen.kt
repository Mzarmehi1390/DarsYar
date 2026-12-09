package com.mzarmehi1390.darsyar.features.dashboard.presentation

import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardTaskSummary
import com.mzarmehi1390.darsyar.features.dashboard.domain.DashboardTodaySummary
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.core.designsystem.PlannerTaskCard
import com.mzarmehi1390.darsyar.core.designsystem.TaskEditorDialog
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUpcomingExam(val name: String, val scheduledDate: String)

data class DashboardUiState(
    val tasks: List<StudyTask> = emptyList(),
    val upcomingExam: DashboardUpcomingExam? = null,
    val todaySummary: DashboardTodaySummary = DashboardTodaySummary(emptyList(), emptyList()),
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

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onPlanner: () -> Unit,
    onExams: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onToggleSession: (com.mzarmehi1390.darsyar.core.common.models.StudySession) -> Unit,
    onSaveTask: (StudyTask, (DashboardActionResult) -> Unit) -> Unit,
    onDeleteTask: (String, (DashboardActionResult) -> Unit) -> Unit,
) {
    val tasks = state.tasks
    val errorMessage = state.errorMessage
    // One bounded pass computes every dashboard aggregate; the pending preview
    // never materializes more than three task references.
    val summary = remember(tasks) { DashboardTaskSummary.from(tasks) }
    val completedCount = summary.completedCount
    val pendingTasks = summary.pendingTasks
    val progress = summary.progress
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var showTaskEditor by remember { mutableStateOf(false) }
    var deletingTask by remember { mutableStateOf<StudyTask?>(null) }
    var isDeletingTask by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("darsyar_dashboard_scroll_container"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = DarsYarTokens.pageHorizontalPadding,
                vertical = DarsYarTokens.pageVerticalPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.sectionSpacing),
        ) {
            item {
                DarsYarPageHeader(
                    title = "درس‌یار",
                    subtitle = "برنامه‌ریزی هوشمند برای یادگیری بهتر",
                )
            }
            item {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
                        DarsYarSectionTitle("تمرکز امروز · پیشرفت کارها")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${PersianDigits.format(completedCount)} از ${PersianDigits.format(summary.totalCount)} کار انجام‌شده")
                            Text(if (tasks.isEmpty()) "—" else "${PersianDigits.format(summary.progressPercent)}٪", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        when {
                            state.isLoading -> Text("در حال دریافت اطلاعات…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            errorMessage != null -> Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            tasks.isEmpty() -> Text("هنوز کاری ثبت نکرده‌ای. از برنامه‌ریز اولین کار خودت را اضافه کن.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            else -> Text("${PersianDigits.format(summary.remainingCount)} کار باقی مانده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            state.upcomingExam?.let { exam ->
                item(key = "dashboard-upcoming-exam") {
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
                            Text("آزمون پیشِ رو", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(exam.name, style = MaterialTheme.typography.bodyLarge)
                            val formattedDate = runCatching {
                                com.mzarmehi1390.darsyar.core.common.JalaliDate
                                    .fromGregorian(LocalDate.parse(exam.scheduledDate)).toDisplayString()
                            }.getOrDefault(exam.scheduledDate)
                            Text(
                                "تاریخ: ${PersianDigits.toPersianDigits(formattedDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onExams) { Text("مشاهدهٔ آزمون‌ها") }
                        }
                    }
                }
            }
            item(key = "dashboard-today-plan") {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                        Text("برنامهٔ امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (state.todaySummary.sessions.isEmpty() && state.todaySummary.dueTasks.isEmpty()) {
                            Text("برای امروز جلسهٔ مطالعه یا تکلیف زمان‌بندی‌شده‌ای نداری.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        state.todaySummary.sessions.forEach { session ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .padding(vertical = DarsYarTokens.compactContentSpacing)
                                    .semantics {
                                        contentDescription = "جلسهٔ مطالعه ${session.title}، درس ${session.subject}"
                                        stateDescription = if (session.completed) "انجام‌شده" else "انجام‌نشده"
                                    }
                                    .clickable(role = Role.Button) { onToggleSession(session) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                                    Text(session.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(session.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val hour = session.startMinutes / 60
                                val minute = (session.startMinutes % 60).toString().padStart(2, '0')
                                Text(
                                    PersianDigits.toPersianDigits("${hour.toString().padStart(2, '0')}:$minute"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (session.completed) Text("انجام‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                        if (state.todaySummary.dueTasks.isNotEmpty()) {
                            Text("تکالیف امروز", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            state.todaySummary.dueTasks.forEach { task ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .padding(vertical = DarsYarTokens.compactContentSpacing)
                                        .semantics {
                                            contentDescription = "تکلیف ${task.title}، درس ${task.subject}"
                                            stateDescription = if (task.done) "انجام‌شده" else "باقی‌مانده"
                                        }
                                        .clickable(role = Role.Button) { onToggleTask(task) },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                                        Text(task.title, style = MaterialTheme.typography.bodyMedium)
                                        Text(task.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        if (task.done) "انجام‌شده" else "باقی‌مانده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (task.done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    )
                                }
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
                    DarsYarSectionTitle("کارهای پیشِ رو")
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onPlanner) { Text("مشاهده همه") }
                }
            }
            if (state.isLoading) {
                item { Text("در حال بارگذاری کارها…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else if (pendingTasks.isEmpty()) {
                item {
                    Text(
                        if (tasks.isEmpty()) "با افزودن کار در برنامه‌ریز، آن‌ها را اینجا دنبال کن."
                        else "عالی است؛ فعلاً کار ناتمامی نداری.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(pendingTasks, key = StudyTask::id) { task ->
                    PlannerTaskCard(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onEdit = { editingTask = task; showTaskEditor = true },
                        onDelete = { deletingTask = task },
                    )
                }
            }
            // Quick actions are independent of task availability. Keep them
            // visible for first launch and when every task is already complete.
            item {
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
                    DarsYarSectionTitle("دسترسی سریع")
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth < 360.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                                DashboardQuickAction(
                                    title = "برنامه‌ریزی درسی",
                                    subtitle = "مدیریت وظایف و جلسات مطالعه",
                                    actionLabel = "رفتن به برنامه‌ریز ←",
                                    onClick = onPlanner,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                DashboardQuickAction(
                                    title = "پاسخ‌برگ آزمون",
                                    subtitle = "ساخت آزمون و ثبت پاسخ‌ها",
                                    actionLabel = "رفتن به آزمون‌ها ←",
                                    onClick = onExams,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
                                DashboardQuickAction(
                                    title = "برنامه‌ریزی درسی",
                                    subtitle = "مدیریت وظایف و جلسات مطالعه",
                                    actionLabel = "رفتن به برنامه‌ریز ←",
                                    onClick = onPlanner,
                                    modifier = Modifier.weight(1f),
                                )
                                DashboardQuickAction(
                                    title = "پاسخ‌برگ آزمون",
                                    subtitle = "ساخت آزمون و ثبت پاسخ‌ها",
                                    actionLabel = "رفتن به آزمون‌ها ←",
                                    onClick = onExams,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }


    if (showTaskEditor) {
        TaskEditorDialog(
            task = editingTask,
            initialDueDate = LocalDate.now(),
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


@Composable
private fun DashboardQuickAction(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DarsYarSurface(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}
