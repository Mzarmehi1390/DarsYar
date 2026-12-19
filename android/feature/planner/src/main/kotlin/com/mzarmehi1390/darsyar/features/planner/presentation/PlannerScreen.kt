package com.mzarmehi1390.darsyar.features.planner.presentation

import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectVisual
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSettingsAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog

import com.mzarmehi1390.darsyar.core.designsystem.JalaliDatePickerDialog
import com.mzarmehi1390.darsyar.core.designsystem.PlannerTaskCard
import com.mzarmehi1390.darsyar.core.designsystem.TaskEditorDialog

import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerCalendar
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerOperations
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerSummary
import com.mzarmehi1390.darsyar.features.planner.domain.TaskOperations
import com.mzarmehi1390.darsyar.features.planner.domain.TaskStatusFilter
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@Composable
fun PlannerScreen(
    viewModel: PlannerViewModel,
    onSettings: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFocusTimerInProgress = state.timer.hasStarted
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showTaskEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var pendingTaskDeletion by remember { mutableStateOf<StudyTask?>(null) }
    var isDeletingTask by remember { mutableStateOf(false) }
    var isDeletingSession by remember { mutableStateOf(false) }
    var taskSearchQuery by remember { mutableStateOf("") }
    var focusSubject by remember { mutableStateOf("") }
    var focusDurationMinutes by remember { mutableStateOf(25) }
    var customFocusMinutes by remember { mutableStateOf("") }
    var taskStatusFilter by remember { mutableStateOf(TaskStatusFilter.ALL) }
    var showSessionEditor by remember { mutableStateOf(false) }
    var showWeekPicker by remember { mutableStateOf(false) }
    var showWeekCopyConfirmation by remember { mutableStateOf(false) }
    var showDayCopyMenu by remember { mutableStateOf(false) }
    var dayCopyTarget by remember { mutableStateOf<LocalDate?>(null) }
    var isCopyingDay by remember { mutableStateOf(false) }
    var isCopyingWeek by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<StudySession?>(null) }
    var pendingSessionDeletion by remember { mutableStateOf<StudySession?>(null) }
    var weekStart by remember { mutableStateOf(PlannerCalendar.startOfWeek(LocalDate.now())) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val weekDates = remember(weekStart) { PlannerCalendar.days(weekStart) }
    // Match the Flutter planner summary: aggregate the complete schedule once,
    // while keeping week-scoped records separate for copy-week eligibility.
    val sessionsInWeek = remember(state.sessions, weekStart) {
        PlannerOperations.sessionsForPlannerWeek(state.sessions, weekStart)
    }
    val weeklySummary = remember(sessionsInWeek) { PlannerSummary.fromSessions(sessionsInWeek) }
    // Cache derived collections so typing in the task search does not re-filter
    // or re-sort the selected day's schedule.
    val selectedDaySessions = remember(state.sessions, selectedDate) {
        PlannerOperations.sessionsForPlannerDate(state.sessions, selectedDate)
    }
    val today = LocalDate.now()
    val visibleTasks = remember(state.tasks, taskSearchQuery, taskStatusFilter, today) {
        TaskOperations.filter(
            tasks = state.tasks,
            query = taskSearchQuery,
            status = taskStatusFilter,
            today = today,
        )
    }
    val remainingTaskCount = remember(state.tasks) { state.tasks.count { !it.done } }
    val datedTaskCount = remember(state.tasks, weekStart) {
        state.tasks.count { task ->
            PlannerCalendar.parseDateKey(task.dueDate)
                ?.let { PlannerCalendar.isInWeek(it, weekStart) } == true
        }
    }
    // Aggregate the seven overview cards in one pass; no per-day list filtering.
    val sessionSummariesByDate = remember(state.sessions, weekDates) {
        PlannerOperations.sessionSummariesByDate(state.sessions, weekDates)
    }

    // Like Flutter, the weekly report card lives inline in the planner; the
    // header only carries the settings action.
    Scaffold(
    containerColor = Color.Transparent,
    // The floating pill covers the bottom of the screen, so the snackbar is
    // lifted above it instead of appearing underneath.
    snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = darsYarPageBottomClearance())) },
) { contentPadding ->
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = DarsYarTokens.pageHorizontalPadding, vertical = DarsYarTokens.pageVerticalPadding),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        DarsYarPageHeader(
            title = "برنامه‌ریزی درسی",
            subtitle = "جلسه‌های مطالعه، وظایف و گزارش هفته",
            clayIcon = DarsYarClayIcon.Planner,
            trailing = onSettings?.let { { DarsYarSettingsAction(it) } },
        )
        state.errorMessage?.let { message ->
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
                containerColor = MaterialTheme.colorScheme.errorContainer,
            ) {
                Text(
                    message,
                    modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardSpacing),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        if (state.isLoading) {
            DarsYarLoadingPanel(Modifier.fillMaxWidth().weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                // The bottom bar floats over the list; without this clearance the
                // last card sits underneath it.
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    bottom = darsYarPageBottomClearance(),
                ),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                item {
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                                ) {
                                    DarsYarClayIconWell(
                                        icon = DarsYarClayIcon.FocusTimer,
                                        size = 38.dp,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    )
                                    Text("تایمر تمرکز", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    PersianDigits.toPersianDigits(
                                        "%02d:%02d".format(state.timer.remainingSeconds / 60, state.timer.remainingSeconds % 60),
                                    ),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            OutlinedTextField(
                                value = focusSubject,
                                onValueChange = { focusSubject = it.take(120) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isFocusTimerInProgress,
                                singleLine = true,
                                label = { Text("درس (اختیاری)") },
                            )
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                            ) {
                                items(listOf(25, 50, 90)) { minutes ->
                                    FilterChip(
                                        selected = focusDurationMinutes == minutes,
                                        onClick = { focusDurationMinutes = minutes },
                                        enabled = !isFocusTimerInProgress,
                                        label = { Text("${PersianDigits.format(minutes)} دقیقه") },
                                    )
                                }
                            }
                            // Custom duration, as in Flutter's session editor:
                            // any value between 1 and 600 minutes is allowed and
                            // deselects the presets once it differs from them.
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                            ) {
                                OutlinedTextField(
                                    value = customFocusMinutes,
                                    onValueChange = { raw ->
                                        val digits = PersianDigits.toLatinDigits(raw).filter(Char::isDigit).take(3)
                                        customFocusMinutes = PersianDigits.toPersianDigits(digits)
                                        digits.toIntOrNull()?.let { minutes ->
                                            if (minutes in 1..600) focusDurationMinutes = minutes
                                        }
                                    },
                                    modifier = Modifier.width(110.dp),
                                    enabled = !isFocusTimerInProgress,
                                    singleLine = true,
                                    label = { Text("زمان دلخواه") },
                                    suffix = { Text("دقیقه") },
                                )
                                Text(
                                    "مجموع انتخابی: ${PersianDigits.format(focusDurationMinutes)} دقیقه",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                when {
                                    state.timer.isRunning -> Button(
                                        onClick = viewModel::pauseFocusTimer,
                                        modifier = Modifier.weight(1f),
                                    ) { Text("توقف") }
                                    state.timer.hasStarted && !state.timer.isComplete -> Button(
                                            onClick = viewModel::resumeFocusTimer,
                                            modifier = Modifier.weight(1f),
                                        ) { Text("ادامه") }
                                    else -> Button(
                                        onClick = { viewModel.startFocusTimer(focusDurationMinutes * 60, focusSubject) },
                                        modifier = Modifier.weight(1f),
                                    ) { Text(if (state.timer.isComplete) "شروع دوباره" else "شروع مطالعه") }
                                }
                                TextButton(
                                    onClick = viewModel::resetFocusTimer,
                                    enabled = state.timer.hasStarted,
                                ) { Text("بازنشانی") }
                            }
                            if (state.timer.isComplete) {
                                Text("زمان تمرکز به پایان رسید", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            val previousWeekStart = PlannerCalendar.shiftWeek(weekStart, -1)
                            weekStart = previousWeekStart
                            selectedDate = previousWeekStart
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "هفتهٔ قبل",
                            )
                        }
                        // The whole week header is one pressable control: it
                        // opens the Jalali calendar, so picking any date lands
                        // on that week — no stepping through weeks one by one.
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showWeekPicker = true }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.Planner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 20.dp,
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("هفته برنامه‌ریزی", fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "${formatDueDate(weekStart.toString())} تا ${formatDueDate(weekStart.plusDays(6).toString())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        IconButton(onClick = {
                            val nextWeekStart = PlannerCalendar.shiftWeek(weekStart, 1)
                            weekStart = nextWeekStart
                            selectedDate = nextWeekStart
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "هفتهٔ بعد",
                            )
                        }
                    }
                }
                item {
                    PlannerQuickStats(
                        totalSessions = weeklySummary.totalSessionCount,
                        completedSessions = weeklySummary.completedSessionCount,
                        selectedDayMinutes = selectedDaySessions.sumOf(StudySession::durationMinutes),
                    )
                }
                item {
                    val copyableSessionCount = sessionsInWeek.size
                    TextButton(
                        enabled = !isCopyingWeek && copyableSessionCount + datedTaskCount > 0,
                        onClick = { showWeekCopyConfirmation = true },
                    ) { Text(if (isCopyingWeek) "در حال کپی…" else "کپی این هفته به هفته بعد") }
                }
                item {
                    Text(
                        "انتخاب روز",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                        items(weekDates, key = { it.toString() }) { date ->
                            val day = PlannerCalendar.weekdayForDate(date)
                            val jalaliDate = JalaliDate.fromGregorian(date)
                            val label = "${weekdayName(day)} ${PersianDigits.format(jalaliDate.day)}"
                            FilterChip(
                                selected = selectedDate == date,
                                onClick = { selectedDate = date },
                                label = { Text(label) },
                                modifier = Modifier.semantics {
                                    contentDescription = "انتخاب $label"
                                },
                            )
                        }
                    }
                }
                item {
                    Text(
                        "نمای کلی هفته",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                        items(weekDates, key = { it.toString() }) { date ->
                            val day = PlannerCalendar.weekdayForDate(date)
                            val jalaliDate = JalaliDate.fromGregorian(date)
                            val summary = sessionSummariesByDate.getValue(date)
                            val isSelected = selectedDate == date
                            DarsYarSurface(
                                modifier = Modifier
                                    .width(168.dp)
                                    .heightIn(min = 108.dp)
                                    .clickable(role = Role.Button) { selectedDate = date }
                                    .semantics {
                                        contentDescription = if (date == today) {
                                            "امروز، ${weekdayName(day)}، ${PersianDigits.toPersianDigits(jalaliDate.toDisplayString())}"
                                        } else {
                                            "انتخاب ${weekdayName(day)}، ${PersianDigits.toPersianDigits(jalaliDate.toDisplayString())}"
                                        }
                                        selected = isSelected
                                    },
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.compactCardContentPadding),
                                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            if (date == today) "${weekdayName(day)} · امروز" else weekdayName(day),
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                                                else if (date == today) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            "${PersianDigits.format(jalaliDate.day)}/${PersianDigits.format(jalaliDate.month)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        "${PersianDigits.format(summary.sessionCount)} جلسه · ${PersianDigits.format(summary.plannedMinutes)} دقیقه",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                    androidx.compose.material3.LinearProgressIndicator(
                                        progress = summary.completion.toFloat().coerceIn(0f, 1f),
                                        modifier = Modifier.fillMaxWidth(),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    )
                                    Text(
                                        if (summary.sessionCount == 0) "بدون برنامه"
                                        else "${PersianDigits.format(summary.completedSessionCount)} از ${PersianDigits.format(summary.sessionCount)} انجام‌شده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                item { WeeklyPlannerReport(summary = weeklySummary) }
                item {
                    // Header row with the add action, as in Flutter: the page does
                    // not use a floating button, so nothing is duplicated.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                            ) {
                                DarsYarClayIconWell(
                                    icon = DarsYarClayIcon.Tasks,
                                    size = 36.dp,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                )
                                Text(
                                    "فهرست وظایف",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                "${remainingTaskCount} کار باقی‌مانده · ${visibleTasks.size} نمایش",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(onClick = {
                            editingTask = null
                            showTaskEditor = true
                        }) { Text("ثبت وظیفه") }
                    }
                }
                item {
                    OutlinedTextField(
                        value = taskSearchQuery,
                        onValueChange = { taskSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("جست‌وجوی کار یا درس") },
                        placeholder = { Text("مثلاً ریاضی یا تمرین فصل اول") },
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                        item {
                            FilterChip(
                                selected = taskStatusFilter == TaskStatusFilter.ALL,
                                onClick = { taskStatusFilter = TaskStatusFilter.ALL },
                                label = { Text("همه") },
                            )
                        }
                        item {
                            FilterChip(
                                selected = taskStatusFilter == TaskStatusFilter.ACTIVE,
                                onClick = { taskStatusFilter = TaskStatusFilter.ACTIVE },
                                label = { Text("باقی‌مانده") },
                            )
                        }
                        item {
                            FilterChip(
                                selected = taskStatusFilter == TaskStatusFilter.COMPLETED,
                                onClick = { taskStatusFilter = TaskStatusFilter.COMPLETED },
                                label = { Text("انجام‌شده") },
                            )
                        }
                        item {
                            FilterChip(
                                selected = taskStatusFilter == TaskStatusFilter.OVERDUE,
                                onClick = { taskStatusFilter = TaskStatusFilter.OVERDUE },
                                label = { Text("عقب‌افتاده") },
                            )
                        }
                    }
                }
                if (state.tasks.isEmpty()) {
                    item {
                        EmptyPlannerCard(
                            title = "هنوز کاری ثبت نکرده‌ای",
                            subtitle = "با دکمهٔ «ثبت وظیفه» اولین کارت را اضافه کن.",
                            icon = DarsYarClayIcon.Tasks,
                        )
                    }
                } else if (visibleTasks.isEmpty()) {
                    item {
                        EmptyPlannerCard(
                            title = if (taskSearchQuery.isNotBlank()) "موردی پیدا نشد" else "کاری با این وضعیت نیست",
                            subtitle = if (taskSearchQuery.isNotBlank()) {
                                "جست‌وجو یا فیلتر را تغییر بده."
                            } else {
                                "فیلتر وضعیت را عوض کن تا کارهای دیگر را ببینی."
                            },
                            icon = DarsYarClayIcon.Tasks,
                        )
                    }
                } else {
                    items(visibleTasks, key = { it.id }) { task ->
                        PlannerTaskCard(
                            task = task,
                            onToggle = {
                                viewModel.toggleTask(task) { result ->
                                    if (result !is PlannerActionResult.Success) scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                                }
                            },
                            onEdit = {
                                editingTask = task
                                showTaskEditor = true
                            },
                            onDelete = { pendingTaskDeletion = task },
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                            Text(
                                weekdayName(PlannerCalendar.weekdayForDate(selectedDate)),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                formatDueDate(selectedDate.toString()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DarsYarIconButton(
                                description = "کپی برنامه این روز",
                                enabled = !isCopyingDay && selectedDaySessions.isNotEmpty(),
                                onClick = { showDayCopyMenu = true },
                            ) {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.StudySession,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 22.dp,
                                )
                            }
                            DropdownMenu(
                                expanded = showDayCopyMenu,
                                onDismissRequest = { showDayCopyMenu = false },
                            ) {
                                weekDates.filter { it != selectedDate }.forEach { target ->
                                    DropdownMenuItem(
                                        text = { Text("کپی به ${weekdayName(PlannerCalendar.weekdayForDate(target))}") },
                                        onClick = {
                                            dayCopyTarget = target
                                            showDayCopyMenu = false
                                        },
                                    )
                                }
                            }
                            Button(onClick = {
                                editingSession = null
                                showSessionEditor = true
                            }) { Text("جلسه جدید") }
                        }
                    }
                }
                if (selectedDaySessions.isEmpty()) {
                    item {
                        EmptyPlannerCard(
                            title = "برای این روز جلسه‌ای نداری",
                            subtitle = "با دکمهٔ «جلسه جدید» یک زمان مطالعه اضافه کن.",
                            icon = DarsYarClayIcon.StudySession,
                        )
                    }
                } else {
                    items(selectedDaySessions, key = { it.id }) { session ->
                        SessionCard(
                            session = session,
                            onToggle = {
                                viewModel.toggleSession(session) { result ->
                                    if (result !is PlannerActionResult.Success) scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                                }
                            },
                            onEdit = {
                                editingSession = session
                                showSessionEditor = true
                            },
                            onDelete = { pendingSessionDeletion = session },
                        )
                    }
                }
            }
        }
    }
}

dayCopyTarget?.let { target ->
    DarsYarAlertDialog(
        onDismissRequest = { if (!isCopyingDay) dayCopyTarget = null },
        title = { Text("کپی برنامهٔ روز") },
        text = {
            Text(
                "${selectedDaySessions.size} جلسه از ${formatDueDate(selectedDate.toString())} به " +
                    "${formatDueDate(target.toString())} کپی می‌شود. وضعیت انجام‌شدن نسخه‌های جدید بازنشانی می‌شود. " +
                    "اگر روز مقصد برنامه داشته باشد، هیچ تغییری انجام نخواهد شد."
            )
        },
        confirmButton = {
            Button(
                enabled = !isCopyingDay,
                onClick = {
                    isCopyingDay = true
                    viewModel.copySelectedDayTo(selectedDate, target) { result ->
                        isCopyingDay = false
                        dayCopyTarget = null
                        scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                    }
                },
            ) { Text(if (isCopyingDay) "در حال کپی…" else "تأیید کپی") }
        },
        dismissButton = {
            TextButton(enabled = !isCopyingDay, onClick = { dayCopyTarget = null }) {
                Text("انصراف")
            }
        },
    )
}

if (showWeekCopyConfirmation) {
    val datedSessionCount = sessionsInWeek.size
    DarsYarAlertDialog(
        onDismissRequest = { if (!isCopyingWeek) showWeekCopyConfirmation = false },
        title = { Text("کپی برنامهٔ هفتگی") },
        text = {
            Text(
                "$datedSessionCount جلسه و $datedTaskCount کار به هفتهٔ " +
                    "${formatDueDate(weekStart.plusDays(7).toString())} کپی می‌شود. " +
                    "وضعیت انجام‌شدن در نسخهٔ جدید بازنشانی می‌شود و برنامهٔ موجود هفتهٔ مقصد جایگزین نخواهد شد."
            )
        },
        confirmButton = {
            Button(
                enabled = !isCopyingWeek,
                onClick = {
                    isCopyingWeek = true
                    showWeekCopyConfirmation = false
                    viewModel.copyWeekToNext(weekStart) { result ->
                        isCopyingWeek = false
                        scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                        if (result == PlannerActionResult.Success) {
                            weekStart = weekStart.plusDays(7)
                            selectedDate = weekStart
                        }
                    }
                },
            ) { Text("تأیید کپی") }
        },
        dismissButton = {
            TextButton(enabled = !isCopyingWeek, onClick = { showWeekCopyConfirmation = false }) {
                Text("انصراف")
            }
        },
    )
}

pendingTaskDeletion?.let { task ->
    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeletingTask) pendingTaskDeletion = null },
        title = { Text("حذف وظیفه") },
        text = { Text("وظیفه «${task.title}» حذف شود؟") },
        confirmButton = {
            TextButton(
                enabled = !isDeletingTask,
                onClick = {
                    if (!isDeletingTask) {
                        isDeletingTask = true
                        viewModel.deleteTask(task.id) { result ->
                            scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                            isDeletingTask = false
                            if (result == PlannerActionResult.Success) pendingTaskDeletion = null
                        }
                    }
                },
            ) { Text(if (isDeletingTask) "در حال حذف…" else "حذف", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = {
            TextButton(
                enabled = !isDeletingTask,
                onClick = { pendingTaskDeletion = null },
            ) { Text("انصراف") }
        },
    )
}

pendingSessionDeletion?.let { session ->
    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeletingSession) pendingSessionDeletion = null },
        title = { Text("حذف جلسه مطالعه") },
        text = { Text("جلسه «${session.title}» حذف شود؟") },
        confirmButton = {
            TextButton(
                enabled = !isDeletingSession,
                onClick = {
                    if (!isDeletingSession) {
                        isDeletingSession = true
                        viewModel.deleteSession(session.id) { result ->
                            scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                            isDeletingSession = false
                            if (result == PlannerActionResult.Success) pendingSessionDeletion = null
                        }
                    }
                },
            ) { Text(if (isDeletingSession) "در حال حذف…" else "حذف", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = {
            TextButton(
                enabled = !isDeletingSession,
                onClick = { pendingSessionDeletion = null },
            ) { Text("انصراف") }
        },
    )
}

if (showTaskEditor) {
    TaskEditorDialog(
        task = editingTask,
        initialDueDate = selectedDate,
        onDismiss = { showTaskEditor = false },
        onSave = { task ->
            viewModel.saveTask(task) { result ->
                scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                if (result is PlannerActionResult.Success) showTaskEditor = false
            }
        },
    )
}

if (showSessionEditor) {
    SessionEditorDialog(
        session = editingSession,
        initialDate = selectedDate,
        onDismiss = { showSessionEditor = false },
        onSave = { session ->
            viewModel.saveSession(session) { result ->
                scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                if (result is PlannerActionResult.Success) showSessionEditor = false
            }
        },
    )
}

if (showWeekPicker) {
    // Picking any date in the Jalali calendar selects that whole week; the
    // day selection jumps to the tapped date so the planner lands visibly.
    JalaliDatePickerDialog(
        initialIsoDate = weekStart.toString(),
        onDismiss = { showWeekPicker = false },
        onDateSelected = { isoDate ->
            runCatching { LocalDate.parse(isoDate) }.getOrNull()?.let { date ->
                weekStart = PlannerCalendar.startOfWeek(date)
                selectedDate = date
            }
            showWeekPicker = false
        },
    )
}

}

@Composable
private fun PlannerQuickStats(
    totalSessions: Int,
    completedSessions: Int,
    selectedDayMinutes: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        PlannerQuickStat(
            label = "جلسه‌ها",
            value = totalSessions,
            modifier = Modifier.weight(1f),
        )
        PlannerQuickStat(
            label = "انجام‌شده",
            value = completedSessions,
            modifier = Modifier.weight(1f),
        )
        PlannerQuickStat(
            label = "دقیقهٔ روز",
            value = selectedDayMinutes,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlannerQuickStat(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
) {
    DarsYarSurface(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        ) {
            Text(
                PersianDigits.format(value),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeeklyPlannerReport(summary: PlannerSummary) {
    val progress = summary.completion.toFloat().coerceIn(0f, 1f)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = 24.dp,
        containerColor = if (dark) Color(0xFF13244A) else Color(0xFFEAF2FF),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Progress,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 22.dp,
                )
                Text(
                    "گزارش هفتگی مطالعه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                WeeklyMetric("برنامه‌ریزی‌شده", summary.plannedMinutes, Modifier.weight(1f))
                WeeklyMetric("تکمیل‌شده", summary.completedMinutes, Modifier.weight(1f))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                    Text("${PersianDigits.format(kotlin.math.round(progress * 100).toInt().coerceIn(0, 100))}٪", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("پیشرفت", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            androidx.compose.material3.LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(
                if (summary.totalSessionCount == 0) "با افزودن جلسه‌ها، گزارش اینجا نمایش داده می‌شود."
                else "${summary.completedSessionCount} از ${summary.totalSessionCount} جلسه تکمیل شده است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeeklyMetric(label: String, minutes: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
        Text(PersianDigits.format(minutes), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("دقیقه", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@Composable
private fun SessionCard(
    session: StudySession,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val completed = session.completed
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                TextButton(onClick = onToggle) {
                    Text(
                        if (completed) "✓ انجام‌شده" else "○ انجام‌نشده",
                        color = if (completed) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DarsYarSubjectVisual(
                    subject = session.subject,
                    size = 44.dp,
                )
                Text(
                    session.title,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (completed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    color = if (completed) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.FocusTimer,
                    contentDescription = null,
                    size = 15.dp,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    session.subject.ifBlank { "بدون درس مشخص" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("·", color = MaterialTheme.colorScheme.outline)
                Text(
                    formatTime(session.startMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("·", color = MaterialTheme.colorScheme.outline)
                Text(
                    "${PersianDigits.format(session.durationMinutes)} دقیقه",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onEdit) { Text("ویرایش") }
                TextButton(onClick = onDelete) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyPlannerCard(
    title: String,
    subtitle: String,
    icon: DarsYarClayIcon = DarsYarClayIcon.Planner,
) {
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = icon,
                size = 58.dp,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.padding(bottom = DarsYarTokens.smallContentSpacing),
            )
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionEditorDialog(
    session: StudySession?,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (StudySession) -> Unit,
) {
    var title by remember(session?.id) { mutableStateOf(session?.title.orEmpty()) }
    var subject by remember(session?.id) { mutableStateOf(session?.subject.orEmpty()) }
    var weekday by remember(session?.id, initialDate) {
        mutableStateOf(PlannerCalendar.weekdayForDateOrFallback(session?.scheduledDate, initialDate))
    }
    var startTime by remember(session?.id) {
        mutableStateOf(session?.startMinutes?.let(::formatTime) ?: "16:00")
    }
    var showTimePicker by remember(session?.id) { mutableStateOf(false) }
    val initialTime = parseTime(startTime) ?: 16 * 60
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime / 60,
        initialMinute = initialTime % 60,
        is24Hour = true,
    )
    var duration by remember(session?.id) {
        mutableStateOf(session?.durationMinutes?.let(PersianDigits::format) ?: PersianDigits.format(55))
    }
    var scheduledDate by remember(session?.id, initialDate) {
        mutableStateOf<String?>(session?.scheduledDate ?: initialDate.toString())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val parsedTime = parseTime(startTime)
    val parsedDuration = PersianDigits.toLatinDigits(duration).toIntOrNull()
    val validStartTime = parsedTime != null && parsedTime in 0 until 1440
    val validDuration = parsedDuration != null && parsedDuration in 1..1440
    val staysWithinDay = validStartTime && validDuration &&
        parsedDuration!! <= 1440 - parsedTime!!
    val validTime = validStartTime && validDuration && staysWithinDay

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.StudySession,
                    size = 42.dp,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                )
                Text(if (session == null) "جلسهٔ جدید" else "ویرایش جلسه")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("عنوان جلسه") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it.take(50) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("درس (اختیاری)") },
                    singleLine = true,
                )
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                    Text("روز هفته", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                        items(listOf(6, 0, 1, 2, 3, 4, 5), key = { it }) { day ->
                            FilterChip(
                                selected = weekday == day,
                                onClick = {
                                    weekday = day
                                    scheduledDate = PlannerCalendar.dateKey(
                                        PlannerCalendar.dateForWeekday(
                                            PlannerCalendar.startOfWeek(initialDate),
                                            day,
                                        ),
                                    )
                                },
                                label = { Text(weekdayName(day)) },
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                            Text("ساعت شروع", style = MaterialTheme.typography.labelLarge)
                            Text(
                                startTime,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { showTimePicker = !showTimePicker }) {
                            Text(if (showTimePicker) "بستن انتخابگر" else "انتخاب ساعت")
                        }
                    }
                    if (showTimePicker) {
                        DarsYarSurface(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.compactCardContentPadding),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                            ) {
                                TimePicker(state = timePickerState)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    TextButton(onClick = { showTimePicker = false }) { Text("انصراف") }
                                    Button(
                                        onClick = {
                                            startTime = formatTime(
                                                timePickerState.hour * 60 + timePickerState.minute,
                                            )
                                            showTimePicker = false
                                        },
                                    ) { Text("اعمال ساعت") }
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = duration,
                    onValueChange = {
                        duration = PersianDigits.toPersianDigits(
                            PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(4),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("مدت (دقیقه)") },
                    singleLine = true,
                )
                Text(
                    scheduledDate?.let { "تاریخ مشخص: ${formatDueDate(it)}" }
                        ?: "جلسهٔ هفتگی بر اساس روز انتخاب‌شده",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showDatePicker = true }) { Text("تعیین تاریخ") }
                    if (scheduledDate != null) {
                        TextButton(onClick = { scheduledDate = null }) { Text("حذف تاریخ") }
                    }
                }
                when {
                    !validStartTime -> Text(
                        "ساعت شروع معتبر نیست.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    !validDuration -> Text(
                        "مدت جلسه باید بین ۱ تا ۱۴۴۰ دقیقه باشد.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    !staysWithinDay -> Text(
                        "جلسه نباید از نیمه‌شب عبور کند؛ ساعت شروع یا مدت را تغییر بده.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && validTime,
                onClick = {
                    onSave(
                        StudySession(
                            id = session?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            subject = subject.trim(),
                            weekday = weekday,
                            startMinutes = parsedTime!!,
                            durationMinutes = parsedDuration!!,
                            completed = session?.completed ?: false,
                            scheduledDate = scheduledDate,
                        ),
                    )
                },
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialIsoDate = scheduledDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selected ->
                scheduledDate = selected
                scheduledDate?.let(PlannerCalendar::parseDateKey)
                    ?.let(PlannerCalendar::weekdayForDate)
                    ?.let { weekday = it }
                showDatePicker = false
            },
        )
    }
}

private val weekdayNames = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")
private fun weekdayName(day: Int): String = weekdayNames.getOrElse(day) { "روز نامشخص" }
private fun formatTime(minutes: Int): String = PersianDigits.toPersianDigits("%02d:%02d".format(minutes / 60, minutes % 60))
private fun parseTime(value: String): Int? {
    val parts = PersianDigits.toLatinDigits(value).split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}
private fun formatDueDate(value: String): String =
    PersianDigits.toPersianDigits(JalaliDate.formatIsoDateKey(value))

fun PlannerActionResult.toUserMessage(): String = when (this) {
    PlannerActionResult.Success -> "عملیات با موفقیت انجام شد"
    is PlannerActionResult.Invalid -> reason
    is PlannerActionResult.Failure -> cause.message ?: "عملیات ناموفق بود"
}
