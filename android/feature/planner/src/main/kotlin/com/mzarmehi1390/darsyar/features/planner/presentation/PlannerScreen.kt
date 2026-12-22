package com.mzarmehi1390.darsyar.features.planner.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarHeaderActions
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSnackbarHost
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectResolver
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectVisual
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.JalaliDatePickerDialog
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.PlannerTaskCard
import com.mzarmehi1390.darsyar.core.designsystem.TaskEditorDialog
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.planner.domain.FocusBreakSettings
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerCalendar
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerOperations
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerSummary
import com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerPhase
import com.mzarmehi1390.darsyar.features.planner.domain.StudyTimerState
import com.mzarmehi1390.darsyar.features.planner.domain.StudyWeekIcsExport
import com.mzarmehi1390.darsyar.features.planner.domain.StudyWeekIcsExporter
import com.mzarmehi1390.darsyar.features.planner.domain.TaskOperations
import com.mzarmehi1390.darsyar.features.planner.domain.TaskRescheduleTarget
import com.mzarmehi1390.darsyar.features.planner.domain.TaskStatusFilter
import com.mzarmehi1390.darsyar.features.planner.domain.TodayFocusSummary
import com.mzarmehi1390.darsyar.features.planner.domain.TodayFocusSummaryOperations
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PlannerScreen(
    viewModel: PlannerViewModel,
    onSettings: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    openTaskId: String? = null,
    openDateIso: String? = null,
    onOpenTaskHandled: () -> Unit = {},
    onOpenDateHandled: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isExportingWeek by remember { mutableStateOf(false) }
    var pendingWeekExport by remember { mutableStateOf<StudyWeekIcsExport?>(null) }
    val exportWeekLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/calendar"),
    ) { uri: Uri? ->
        val export = pendingWeekExport
        pendingWeekExport = null
        if (uri == null || export == null) {
            isExportingWeek = false
        } else {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Unable to open selected destination.")
                        output.bufferedWriter(Charsets.UTF_8).use { it.write(export.content) }
                    }
                    snackbar.showSnackbar(
                        "برنامهٔ هفته در فایل تقویم ذخیره شد (${PersianDigits.format(export.eventCount)} جلسه).",
                    )
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    snackbar.showSnackbar("ذخیرهٔ فایل تقویم انجام نشد.")
                } finally {
                    isExportingWeek = false
                }
            }
        }
    }
    var showTaskEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var pendingTaskDeletion by remember { mutableStateOf<StudyTask?>(null) }
    var isDeletingTask by remember { mutableStateOf(false) }
    var isSavingTask by remember { mutableStateOf(false) }
    var taskSaveError by remember { mutableStateOf<String?>(null) }
    var isDeletingSession by remember { mutableStateOf(false) }
    var taskSearchQuery by remember { mutableStateOf("") }
    var focusSubject by remember { mutableStateOf("") }
    var focusDurationMinutes by remember { mutableStateOf(25) }
    var customFocusMinutes by remember { mutableStateOf("") }
    var taskStatusFilter by remember { mutableStateOf(TaskStatusFilter.ALL) }
    var taskTagFilter by rememberSaveable { mutableStateOf("") }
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
    val todayFocusSummary = remember(state.studyRecords, today) {
        TodayFocusSummaryOperations.from(state.studyRecords, today)
    }
    val availableTaskTags = remember(state.tasks) {
        TaskOperations.allTags(state.tasks)
    }
    LaunchedEffect(availableTaskTags, taskTagFilter) {
        if (taskTagFilter.isNotBlank() &&
            availableTaskTags.none { it.equals(taskTagFilter, ignoreCase = true) }
        ) {
            taskTagFilter = ""
        }
    }
    val visibleTasks = remember(
        state.tasks,
        taskSearchQuery,
        taskStatusFilter,
        taskTagFilter,
        today,
    ) {
        TaskOperations.filter(
            tasks = state.tasks,
            query = taskSearchQuery,
            status = taskStatusFilter,
            today = today,
            tag = taskTagFilter.ifBlank { null },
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

    LaunchedEffect(openTaskId, state.isLoading, state.tasks) {
        val taskId = openTaskId ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect
        val task = state.tasks.firstOrNull { it.id == taskId }
        if (task != null) {
            editingTask = task
            showTaskEditor = true
        }
        onOpenTaskHandled()
    }

    LaunchedEffect(openDateIso) {
        val date = PlannerCalendar.parseDateKey(openDateIso) ?: return@LaunchedEffect
        weekStart = PlannerCalendar.startOfWeek(date)
        selectedDate = date
        onOpenDateHandled()
    }

    LaunchedEffect(showTaskEditor) {
        if (showTaskEditor) taskSaveError = null
    }

    // Like Flutter, the weekly report card lives inline in the planner; the
    // header only carries the settings action.
    Scaffold(
        containerColor = Color.Transparent,
        // The floating pill covers the bottom of the screen, so the snackbar is
        // lifted above it instead of appearing underneath.
        snackbarHost = {
            DarsYarSnackbarHost(
                hostState = snackbar,
                modifier = Modifier.padding(bottom = darsYarPageBottomClearance()),
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(
                    horizontal = DarsYarTokens.pageHorizontalPadding,
                    vertical = DarsYarTokens.pageVerticalPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
        ) {
            DarsYarPageHeader(
                title = "برنامه‌ریزی درسی",
                subtitle = "جلسه‌های مطالعه، وظایف و گزارش هفته",
                clayIcon = DarsYarClayIcon.Planner,
                trailing = if (onSearch != null || onSettings != null) {
                    { DarsYarHeaderActions(onSearch = onSearch, onSettings = onSettings) }
                } else {
                    null
                },
            )
            state.errorMessage?.let { message -> PlannerErrorCard(message = message) }
            if (state.isLoading) {
                DarsYarLoadingPanel(Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    // The bottom bar floats over the list; without this clearance the
                    // last card sits underneath it.
                    contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                ) {
                    item {
                        FocusTimerCard(
                            timer = state.timer,
                            focusSubject = focusSubject,
                            onFocusSubjectChange = { focusSubject = it.take(120) },
                            focusDurationMinutes = focusDurationMinutes,
                            customFocusMinutes = customFocusMinutes,
                            onCustomFocusMinutesChange = { raw ->
                                val digits = PersianDigits.toLatinDigits(raw)
                                    .filter(Char::isDigit)
                                    .take(3)
                                customFocusMinutes = PersianDigits.toPersianDigits(digits)
                                digits.toIntOrNull()?.let { minutes ->
                                    if (minutes in 1..600) focusDurationMinutes = minutes
                                }
                            },
                            onPresetDurationSelected = { focusDurationMinutes = it },
                            breakEnabled = state.breakEnabled,
                            breakMinutes = state.breakMinutes,
                            onBreakEnabledChange = viewModel::setBreakEnabled,
                            onBreakMinutesSelected = viewModel::setBreakMinutes,
                            todayFocusSummary = todayFocusSummary,
                            onPause = viewModel::pauseFocusTimer,
                            onResume = viewModel::resumeFocusTimer,
                            onStart = {
                                viewModel.startFocusTimer(focusDurationMinutes * 60, focusSubject)
                            },
                            onReset = viewModel::resetFocusTimer,
                        )
                    }
                    item {
                        WeekNavigator(
                            weekStart = weekStart,
                            onPreviousWeek = {
                                val previousWeekStart = PlannerCalendar.shiftWeek(weekStart, -1)
                                weekStart = previousWeekStart
                                selectedDate = previousWeekStart
                            },
                            onNextWeek = {
                                val nextWeekStart = PlannerCalendar.shiftWeek(weekStart, 1)
                                weekStart = nextWeekStart
                                selectedDate = nextWeekStart
                            },
                            onOpenPicker = { showWeekPicker = true },
                            isExporting = isExportingWeek,
                            onExportWeek = {
                                if (!isExportingWeek) {
                                    val export = StudyWeekIcsExporter.export(
                                        weekStart = weekStart,
                                        sessions = sessionsInWeek,
                                        generatedAt = Instant.now(),
                                    )
                                    if (export.eventCount == 0) {
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                "در این هفته جلسه‌ای برای خروجی وجود ندارد.",
                                            )
                                        }
                                    } else {
                                        pendingWeekExport = export
                                        isExportingWeek = true
                                        try {
                                            exportWeekLauncher.launch(export.fileName)
                                        } catch (_: Exception) {
                                            pendingWeekExport = null
                                            isExportingWeek = false
                                            scope.launch {
                                                snackbar.showSnackbar(
                                                    "باز کردن پنجرهٔ ذخیرهٔ فایل ممکن نشد.",
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                        )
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
                        DarsYarClayTextButton(
                            text = if (isCopyingWeek) "در حال کپی…" else "کپی این هفته به هفته بعد",
                            enabled = !isCopyingWeek && copyableSessionCount + datedTaskCount > 0,
                            onClick = { showWeekCopyConfirmation = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item { DarsYarSectionTitle("انتخاب روز") }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                        ) {
                            items(weekDates, key = { it.toString() }) { date ->
                                val day = PlannerCalendar.weekdayForDate(date)
                                val jalaliDate = JalaliDate.fromGregorian(date)
                                val label = "${weekdayName(day)} ${PersianDigits.format(jalaliDate.day)}"
                                DarsYarClayChip(
                                    label = label,
                                    selected = selectedDate == date,
                                    onClick = { selectedDate = date },
                                    semanticLabel = "انتخاب $label",
                                )
                            }
                        }
                    }
                    item { DarsYarSectionTitle("نمای کلی هفته") }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                        ) {
                            items(weekDates, key = { it.toString() }) { date ->
                                val day = PlannerCalendar.weekdayForDate(date)
                                val jalaliDate = JalaliDate.fromGregorian(date)
                                val summary = sessionSummariesByDate.getValue(date)
                                val dayName = weekdayName(day)
                                val displayDate = PersianDigits.toPersianDigits(
                                    jalaliDate.toDisplayString(),
                                )
                                WeekDayCard(
                                    dayName = dayName,
                                    dateLabel = "${PersianDigits.format(jalaliDate.day)}/" +
                                        PersianDigits.format(jalaliDate.month),
                                    isToday = date == today,
                                    isSelected = selectedDate == date,
                                    sessionCount = summary.sessionCount,
                                    completedSessionCount = summary.completedSessionCount,
                                    plannedMinutes = summary.plannedMinutes,
                                    completion = summary.completion,
                                    accessibilityLabel = if (date == today) {
                                        "امروز، $dayName، $displayDate"
                                    } else {
                                        "انتخاب $dayName، $displayDate"
                                    },
                                    onSelect = { selectedDate = date },
                                )
                            }
                        }
                    }
                    item { WeeklyPlannerReport(summary = weeklySummary) }
                    item {
                        // Header row with the add action, as in Flutter: the page does
                        // not use a floating button, so nothing is duplicated.
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val compact = maxWidth < 340.dp
                            val openTaskEditor = {
                                editingTask = null
                                showTaskEditor = true
                            }
                            if (compact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(
                                        DarsYarTokens.compactContentSpacing,
                                    ),
                                ) {
                                    PlannerTaskHeader(
                                        remainingTaskCount = remainingTaskCount,
                                        visibleTaskCount = visibleTasks.size,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    DarsYarActionButton(
                                        text = "ثبت وظیفه",
                                        onClick = openTaskEditor,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(
                                        DarsYarTokens.compactContentSpacing,
                                    ),
                                ) {
                                    PlannerTaskHeader(
                                        remainingTaskCount = remainingTaskCount,
                                        visibleTaskCount = visibleTasks.size,
                                        modifier = Modifier.weight(1f),
                                    )
                                    DarsYarActionButton(
                                        text = "ثبت وظیفه",
                                        onClick = openTaskEditor,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        DarsYarClayTextField(
                            value = taskSearchQuery,
                            onValueChange = { taskSearchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = "جست‌وجوی کار یا درس",
                            placeholder = "مثلاً ریاضی یا تمرین فصل اول",
                        )
                    }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                        ) {
                            item {
                                DarsYarClayChip(
                                    label = "همه",
                                    selected = taskStatusFilter == TaskStatusFilter.ALL,
                                    onClick = { taskStatusFilter = TaskStatusFilter.ALL },
                                )
                            }
                            item {
                                DarsYarClayChip(
                                    label = "باقی‌مانده",
                                    selected = taskStatusFilter == TaskStatusFilter.ACTIVE,
                                    onClick = { taskStatusFilter = TaskStatusFilter.ACTIVE },
                                )
                            }
                            item {
                                DarsYarClayChip(
                                    label = "انجام‌شده",
                                    selected = taskStatusFilter == TaskStatusFilter.COMPLETED,
                                    onClick = { taskStatusFilter = TaskStatusFilter.COMPLETED },
                                )
                            }
                            item {
                                DarsYarClayChip(
                                    label = "عقب‌افتاده",
                                    selected = taskStatusFilter == TaskStatusFilter.OVERDUE,
                                    onClick = { taskStatusFilter = TaskStatusFilter.OVERDUE },
                                )
                            }
                        }
                    }
                    if (availableTaskTags.isNotEmpty()) {
                        item {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(
                                    DarsYarTokens.compactContentSpacing,
                                ),
                            ) {
                                item {
                                    DarsYarClayChip(
                                        label = "همهٔ برچسب‌ها",
                                        selected = taskTagFilter.isBlank(),
                                        onClick = { taskTagFilter = "" },
                                        semanticLabel = "همهٔ برچسب‌ها",
                                    )
                                }
                                items(availableTaskTags, key = { tag -> "tag-$tag" }) { tag ->
                                    DarsYarClayChip(
                                        label = tag,
                                        selected = taskTagFilter.equals(tag, ignoreCase = true),
                                        onClick = { taskTagFilter = tag },
                                        semanticLabel = "فیلتر برچسب $tag",
                                    )
                                }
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
                            val hasActiveFilters =
                                taskSearchQuery.isNotBlank() || taskTagFilter.isNotBlank()
                            EmptyPlannerCard(
                                title = if (hasActiveFilters) "موردی پیدا نشد" else "کاری با این وضعیت نیست",
                                subtitle = if (hasActiveFilters) {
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
                                        if (result !is PlannerActionResult.Success) {
                                            scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                                        }
                                    }
                                },
                                onEdit = {
                                    editingTask = task
                                    showTaskEditor = true
                                },
                                onDelete = { pendingTaskDeletion = task },
                                onRescheduleTomorrow = {
                                    viewModel.rescheduleTask(
                                        task = task,
                                        target = TaskRescheduleTarget.Tomorrow,
                                    ) { result ->
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (result is PlannerActionResult.Success) {
                                                    "سررسید «${task.title}» به " +
                                                        "${TaskRescheduleTarget.Tomorrow.label} منتقل شد."
                                                } else {
                                                    result.toUserMessage()
                                                },
                                            )
                                        }
                                    }
                                },
                                onRescheduleNextWeek = {
                                    viewModel.rescheduleTask(
                                        task = task,
                                        target = TaskRescheduleTarget.NextWeek,
                                    ) { result ->
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (result is PlannerActionResult.Success) {
                                                    "سررسید «${task.title}» به " +
                                                        "${TaskRescheduleTarget.NextWeek.label} منتقل شد."
                                                } else {
                                                    result.toUserMessage()
                                                },
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                    item {
                        DarsYarSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 28.dp,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            depth = DarsYarClayDepth.Raised,
                            elevation = DarsYarTokens.clayCardElevation,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DarsYarTokens.cardContentPadding),
                                verticalArrangement = Arrangement.spacedBy(
                                    DarsYarTokens.cardContentSpacing,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(
                                        DarsYarTokens.compactContentSpacing,
                                    ),
                                ) {
                                    DarsYarClayIconWell(
                                        icon = DarsYarClayIcon.StudySession,
                                        size = 42.dp,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(
                                            DarsYarTokens.microContentSpacing,
                                        ),
                                    ) {
                                        Text(
                                            weekdayName(
                                                PlannerCalendar.weekdayForDate(selectedDate),
                                            ),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            formatDueDate(selectedDate.toString()),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Box {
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
                                                val targetName = weekdayName(
                                                    PlannerCalendar.weekdayForDate(target),
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("کپی به $targetName") },
                                                    onClick = {
                                                        dayCopyTarget = target
                                                        showDayCopyMenu = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                                DarsYarActionButton(
                                    text = "جلسه جدید",
                                    onClick = {
                                        editingSession = null
                                        showSessionEditor = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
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
                                        if (result !is PlannerActionResult.Success) {
                                            scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                                        }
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
            title = {
                PlannerDialogTitle(
                    icon = DarsYarClayIcon.StudySession,
                    title = "کپی برنامهٔ روز",
                )
            },
            text = {
                Text(
                    "${selectedDaySessions.size} جلسه از ${formatDueDate(selectedDate.toString())} به " +
                        "${formatDueDate(target.toString())} کپی می‌شود. وضعیت انجام‌شدن نسخه‌های جدید بازنشانی می‌شود. " +
                        "اگر روز مقصد برنامه داشته باشد، هیچ تغییری انجام نخواهد شد.",
                )
            },
            confirmButton = {
                DarsYarActionButton(
                    text = if (isCopyingDay) "در حال کپی…" else "تأیید کپی",
                    enabled = !isCopyingDay,
                    onClick = {
                        isCopyingDay = true
                        viewModel.copySelectedDayTo(selectedDate, target) { result ->
                            isCopyingDay = false
                            dayCopyTarget = null
                            scope.launch { snackbar.showSnackbar(result.toUserMessage()) }
                        }
                    },
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !isCopyingDay,
                    onClick = { dayCopyTarget = null },
                )
            },
        )
    }

    if (showWeekCopyConfirmation) {
        val datedSessionCount = sessionsInWeek.size
        DarsYarAlertDialog(
            onDismissRequest = { if (!isCopyingWeek) showWeekCopyConfirmation = false },
            title = {
                PlannerDialogTitle(
                    icon = DarsYarClayIcon.Planner,
                    title = "کپی برنامهٔ هفتگی",
                )
            },
            text = {
                Text(
                    "$datedSessionCount جلسه و $datedTaskCount کار به هفتهٔ " +
                        "${formatDueDate(weekStart.plusDays(7).toString())} کپی می‌شود. " +
                        "وضعیت انجام‌شدن در نسخهٔ جدید بازنشانی می‌شود و برنامهٔ موجود هفتهٔ مقصد جایگزین نخواهد شد.",
                )
            },
            confirmButton = {
                DarsYarActionButton(
                    text = "تأیید کپی",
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
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !isCopyingWeek,
                    onClick = { showWeekCopyConfirmation = false },
                )
            },
        )
    }

    pendingTaskDeletion?.let { task ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!isDeletingTask) pendingTaskDeletion = null },
            title = {
                PlannerDialogTitle(
                    icon = DarsYarClayIcon.Delete,
                    title = "حذف وظیفه",
                    iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                    iconTint = MaterialTheme.colorScheme.error,
                    iconAccent = MaterialTheme.colorScheme.error,
                )
            },
            text = { Text("وظیفه «${task.title}» حذف شود؟") },
            confirmButton = {
                DarsYarClayTextButton(
                    text = if (isDeletingTask) "در حال حذف…" else "حذف",
                    enabled = !isDeletingTask,
                    contentColor = MaterialTheme.colorScheme.error,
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
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !isDeletingTask,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { pendingTaskDeletion = null },
                )
            },
        )
    }

    pendingSessionDeletion?.let { session ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!isDeletingSession) pendingSessionDeletion = null },
            title = {
                PlannerDialogTitle(
                    icon = DarsYarClayIcon.Delete,
                    title = "حذف جلسه مطالعه",
                    iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                    iconTint = MaterialTheme.colorScheme.error,
                    iconAccent = MaterialTheme.colorScheme.error,
                )
            },
            text = { Text("جلسه «${session.title}» حذف شود؟") },
            confirmButton = {
                DarsYarClayTextButton(
                    text = if (isDeletingSession) "در حال حذف…" else "حذف",
                    enabled = !isDeletingSession,
                    contentColor = MaterialTheme.colorScheme.error,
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
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !isDeletingSession,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { pendingSessionDeletion = null },
                )
            },
        )
    }

    if (showTaskEditor) {
        TaskEditorDialog(
            task = editingTask,
            initialDueDate = selectedDate,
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
                    viewModel.saveTask(task) { result ->
                        isSavingTask = false
                        if (result is PlannerActionResult.Success) {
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
private fun PlannerErrorCard(message: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.errorContainer,
        depth = DarsYarClayDepth.Raised,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Flag,
                size = 38.dp,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                tint = scheme.error,
                accent = scheme.error,
            )
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = scheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun FocusTimerCard(
    timer: StudyTimerState,
    focusSubject: String,
    onFocusSubjectChange: (String) -> Unit,
    focusDurationMinutes: Int,
    customFocusMinutes: String,
    onCustomFocusMinutesChange: (String) -> Unit,
    onPresetDurationSelected: (Int) -> Unit,
    breakEnabled: Boolean,
    breakMinutes: Int,
    onBreakEnabledChange: (Boolean) -> Unit,
    onBreakMinutesSelected: (Int) -> Unit,
    todayFocusSummary: TodayFocusSummary,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStart: () -> Unit,
    onReset: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val isBreak = timer.phase == StudyTimerPhase.Break
    val timeText = PersianDigits.toPersianDigits(
        "%02d:%02d".format(timer.remainingSeconds / 60, timer.remainingSeconds % 60),
    )
    val containerColor by animateColorAsState(
        targetValue = if (isBreak) scheme.tertiaryContainer else scheme.surfaceContainerLow,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "focus-timer-container",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isBreak) {
            scheme.tertiary.copy(alpha = 0.36f)
        } else {
            scheme.secondary.copy(alpha = 0.22f)
        },
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "focus-timer-border",
    )
    val timeColor by animateColorAsState(
        targetValue = if (isBreak) scheme.onTertiaryContainer else scheme.primary,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "focus-timer-time",
    )
    val iconWellColor by animateColorAsState(
        targetValue = if (isBreak) {
            scheme.surfaceContainerLowest.copy(alpha = 0.72f)
        } else {
            scheme.secondaryContainer
        },
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "focus-timer-icon-well",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = containerColor,
                borderColor = borderColor,
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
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
                    icon = if (isBreak) DarsYarClayIcon.Break else DarsYarClayIcon.FocusTimer,
                    size = 44.dp,
                    containerColor = iconWellColor,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBreak) "استراحت کوتاه" else "تایمر تمرکز",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isBreak) {
                        Text(
                            text = "بین دو بازهٔ تمرکز، کمی نفس بکش.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = timeColor,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )
                    DarsYarClayProgress(
                        progress = focusTimerProgress(timer.durationSeconds, timer.remainingSeconds),
                        height = 10.dp,
                        containerColor = if (isBreak) {
                            scheme.surfaceContainerLow
                        } else {
                            scheme.surfaceContainerHigh
                        },
                        contentColor = when {
                            isBreak -> scheme.tertiary
                            timer.isComplete -> scheme.primary
                            else -> scheme.secondary
                        },
                    )
                    if (timer.isComplete) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DarsYarClayIcon(
                                icon = DarsYarClayIcon.Check,
                                contentDescription = null,
                                size = 18.dp,
                                tint = if (isBreak) scheme.tertiary else scheme.primary,
                                accent = scheme.secondary,
                            )
                            Spacer(Modifier.width(DarsYarTokens.tightContentSpacing))
                            Text(
                                text = if (isBreak) {
                                    "استراحت به پایان رسید"
                                } else {
                                    "زمان تمرکز به پایان رسید"
                                },
                                modifier = Modifier.weight(1f, fill = false),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isBreak) scheme.tertiary else scheme.primary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            DarsYarClayTextField(
                value = focusSubject,
                onValueChange = onFocusSubjectChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !timer.hasStarted,
                singleLine = true,
                label = "درس (اختیاری)",
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                items(listOf(25, 50, 90)) { minutes ->
                    DarsYarClayChip(
                        label = "${PersianDigits.format(minutes)} دقیقه",
                        selected = focusDurationMinutes == minutes,
                        onClick = { onPresetDurationSelected(minutes) },
                        enabled = !timer.hasStarted,
                    )
                }
            }
            // Custom duration, as in Flutter's session editor:
            // any value between 1 and 600 minutes is allowed and
            // deselects the presets once it differs from them.
            DarsYarClayTextField(
                value = customFocusMinutes,
                onValueChange = onCustomFocusMinutesChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !timer.hasStarted,
                singleLine = true,
                label = "زمان دلخواه",
                suffix = "دقیقه",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Text(
                text = "مجموع انتخابی: ${PersianDigits.format(focusDurationMinutes)} دقیقه",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                ) {
                    Text(
                        text = "استراحت کوتاه بعد از هر تمرکز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        item {
                            DarsYarClayChip(
                                label = "خاموش",
                                selected = !breakEnabled,
                                onClick = { onBreakEnabledChange(false) },
                                enabled = !timer.hasStarted,
                            )
                        }
                        item {
                            DarsYarClayChip(
                                label = "روشن",
                                selected = breakEnabled,
                                onClick = { onBreakEnabledChange(true) },
                                enabled = !timer.hasStarted,
                            )
                        }
                    }
                    if (breakEnabled) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                        ) {
                            items(FocusBreakSettings.breakMinuteChoices) { minutes ->
                                DarsYarClayChip(
                                    label = "${PersianDigits.format(minutes)} دقیقه",
                                    selected = breakMinutes == minutes,
                                    onClick = { onBreakMinutesSelected(minutes) },
                                    enabled = !timer.hasStarted,
                                )
                            }
                        }
                        Text(
                            text = "بعد از هر تمرکز تمام‌شده ${PersianDigits.format(breakMinutes)} دقیقه استراحت می‌کنی.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    timer.isRunning -> DarsYarActionButton(
                        text = "توقف",
                        onClick = onPause,
                        modifier = Modifier.weight(1f),
                    )
                    timer.hasStarted && !timer.isComplete -> DarsYarActionButton(
                        text = "ادامه",
                        onClick = onResume,
                        modifier = Modifier.weight(1f),
                    )
                    else -> DarsYarActionButton(
                        text = if (timer.isComplete) "شروع دوباره" else "شروع مطالعه",
                        onClick = onStart,
                        modifier = Modifier.weight(1f),
                    )
                }
                DarsYarClayTextButton(
                    text = "بازنشانی",
                    onClick = onReset,
                    enabled = timer.hasStarted,
                )
            }
            if (!timer.hasStarted || timer.isComplete) {
                TodayFocusSummaryLine(todayFocusSummary)
            }
        }
    }
}

@Composable
private fun TodayFocusSummaryLine(summary: TodayFocusSummary) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarClaySurface(
                shape = RoundedCornerShape(18.dp),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        DarsYarClayIcon(
            icon = if (summary.hasHistory) {
                DarsYarClayIcon.Check
            } else {
                DarsYarClayIcon.FocusTimer
            },
            contentDescription = null,
            size = 18.dp,
            tint = if (summary.hasHistory) scheme.primary else scheme.onSurfaceVariant,
            accent = scheme.secondary,
        )
        Text(
            text = if (summary.hasHistory) {
                "امروز: ${PersianDigits.format(summary.intervals)} بازهٔ تمرکز، " +
                    "${PersianDigits.format(summary.totalMinutes)} دقیقه"
            } else {
                "امروز هنوز تمرکزی ثبت نشده."
            },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = if (summary.hasHistory) scheme.onSurface else scheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun focusTimerProgress(durationSeconds: Int, remainingSeconds: Int): Float {
    if (durationSeconds <= 0) return 0f
    val elapsedSeconds = (durationSeconds - remainingSeconds).coerceAtLeast(0)
    return (elapsedSeconds.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f)
}

@Composable
private fun WeekNavigator(
    weekStart: LocalDate,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenPicker: () -> Unit,
    isExporting: Boolean,
    onExportWeek: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val centerInteraction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(28.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.primary.copy(alpha = 0.18f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DarsYarIconButton(description = "هفتهٔ قبل", onClick = onPreviousWeek) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            // The whole week header is one pressable control: it opens the
            // Jalali calendar, so picking any date lands on that week — no
            // stepping through weeks one by one.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .darsYarPressFeedback(centerInteraction, pressedScale = 0.97f)
                    .darsYarSurfaceBackground(
                        shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                        containerColor = scheme.primaryContainer.copy(alpha = 0.42f),
                        depth = DarsYarClayDepth.Recessed,
                        elevation = 0.dp,
                        interactionSource = centerInteraction,
                    )
                    .clickable(
                        interactionSource = centerInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = onOpenPicker,
                    )
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Planner,
                        contentDescription = null,
                        tint = scheme.primary,
                        size = 20.dp,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "هفته برنامه‌ریزی",
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${formatDueDate(weekStart.toString())} تا ${formatDueDate(weekStart.plusDays(6).toString())}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DarsYarIconButton(description = "هفتهٔ بعد", onClick = onNextWeek) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        WeekExportAction(isExporting = isExporting, onClick = onExportWeek)
    }
}

@Composable
private fun WeekExportAction(
    isExporting: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarPressFeedback(interaction, pressedScale = 0.97f)
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = scheme.secondaryContainer.copy(alpha = 0.55f),
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
                interactionSource = interaction,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = !isExporting,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        ) {
            DarsYarClayIcon(
                icon = DarsYarClayIcon.Export,
                contentDescription = null,
                size = 22.dp,
                tint = scheme.primary,
                accent = scheme.secondary,
            )
            Text(
                text = if (isExporting) "در حال آماده‌سازی خروجی…" else "خروجی تقویم هفته",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlannerQuickStats(
    totalSessions: Int,
    completedSessions: Int,
    selectedDayMinutes: Int,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        PlannerQuickStat(
            label = "جلسه‌ها",
            value = totalSessions,
            icon = DarsYarClayIcon.StudySession,
            accentContainer = scheme.secondaryContainer,
            modifier = Modifier.weight(1f),
        )
        PlannerQuickStat(
            label = "انجام‌شده",
            value = completedSessions,
            icon = DarsYarClayIcon.Check,
            accentContainer = scheme.primaryContainer,
            modifier = Modifier.weight(1f),
        )
        PlannerQuickStat(
            label = "دقیقهٔ روز",
            value = selectedDayMinutes,
            icon = DarsYarClayIcon.FocusTimer,
            accentContainer = scheme.tertiaryContainer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlannerQuickStat(
    label: String,
    value: Int,
    icon: DarsYarClayIcon,
    accentContainer: Color,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedValue by animateIntAsState(
        targetValue = value,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "planner-stat-value",
    )
    DarsYarSurface(
        modifier = modifier.heightIn(min = 112.dp),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = icon,
                size = 34.dp,
                containerColor = accentContainer,
            )
            Text(
                text = PersianDigits.format(animatedValue),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun WeekDayCard(
    dayName: String,
    dateLabel: String,
    isToday: Boolean,
    isSelected: Boolean,
    sessionCount: Int,
    completedSessionCount: Int,
    plannedMinutes: Int,
    completion: Float,
    accessibilityLabel: String,
    onSelect: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val selectionProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "planner-day-selection",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) scheme.secondaryContainer else scheme.surfaceContainerLow,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "planner-day-color",
    )
    val elevation by animateDpAsState(
        targetValue = if (isSelected) {
            DarsYarTokens.clayCardElevation
        } else {
            DarsYarTokens.clayControlElevation
        },
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "planner-day-elevation",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> scheme.secondary.copy(alpha = 0.42f)
            isToday -> scheme.primary.copy(alpha = 0.34f)
            else -> scheme.outlineVariant.copy(alpha = 0.55f)
        },
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "planner-day-border",
    )
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .width(168.dp)
            .heightIn(min = 126.dp)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.96f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onSelect,
            )
            .semantics {
                contentDescription = accessibilityLabel
                selected = isSelected
            }
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(24.dp),
                containerColor = containerColor,
                borderColor = borderColor,
                depth = DarsYarClayDepth.Raised,
                elevation = elevation,
                interactionSource = interactionSource,
                relief = 0.72f + 0.28f * selectionProgress,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = if (isToday) "$dayName · امروز" else dayName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isSelected -> scheme.onSecondaryContainer
                        isToday -> scheme.primary
                        else -> scheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(DarsYarTokens.tightContentSpacing))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) {
                        scheme.onSecondaryContainer.copy(alpha = 0.8f)
                    } else {
                        scheme.onSurfaceVariant
                    },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                DarsYarClayIcon(
                    icon = when {
                        sessionCount > 0 && completedSessionCount >= sessionCount ->
                            DarsYarClayIcon.Check
                        sessionCount > 0 -> DarsYarClayIcon.StudySession
                        else -> DarsYarClayIcon.Planner
                    },
                    contentDescription = null,
                    size = 17.dp,
                    tint = if (isSelected) scheme.primary else scheme.onSurfaceVariant,
                    accent = scheme.secondary,
                )
                Text(
                    text = "${PersianDigits.format(sessionCount)} جلسه · " +
                        "${PersianDigits.format(plannedMinutes)} دقیقه",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) scheme.onSecondaryContainer else scheme.onSurface,
                )
            }
            DarsYarClayProgress(
                progress = completion.coerceIn(0f, 1f),
                height = 10.dp,
                containerColor = if (isSelected) {
                    scheme.onSecondaryContainer.copy(alpha = 0.16f)
                } else {
                    scheme.surfaceVariant
                },
                contentColor = scheme.primary,
            )
            Text(
                text = if (sessionCount == 0) {
                    "بدون برنامه"
                } else {
                    "${PersianDigits.format(completedSessionCount)} از " +
                        "${PersianDigits.format(sessionCount)} انجام‌شده"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    scheme.onSecondaryContainer.copy(alpha = 0.82f)
                } else {
                    scheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun WeeklyPlannerReport(summary: PlannerSummary) {
    val scheme = MaterialTheme.colorScheme
    val progress = summary.completion.toFloat().coerceIn(0f, 1f)
    val targetPercent = kotlin.math.round(progress * 100).toInt().coerceIn(0, 100)
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val animatedPercent by animateIntAsState(
        targetValue = targetPercent,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "planner-weekly-percent",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = scheme.primaryContainer,
                borderColor = scheme.primary.copy(alpha = 0.26f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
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
                    size = 44.dp,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.62f),
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
                Text(
                    text = "گزارش هفتگی مطالعه",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WeeklyMetric(
                    label = "برنامه‌ریزی‌شده",
                    minutes = summary.plannedMinutes,
                    modifier = Modifier.weight(1f),
                )
                WeeklyMetric(
                    label = "تکمیل‌شده",
                    minutes = summary.completedMinutes,
                    modifier = Modifier.weight(1f),
                )
                WeeklyProgressMetric(
                    percent = animatedPercent,
                    modifier = Modifier.weight(1f),
                )
            }
            DarsYarClayProgress(
                progress = progress,
                height = 12.dp,
                containerColor = scheme.onPrimaryContainer.copy(alpha = 0.16f),
                contentColor = scheme.primary,
            )
            Text(
                text = if (summary.totalSessionCount == 0) {
                    "با افزودن جلسه‌ها، گزارش اینجا نمایش داده می‌شود."
                } else {
                    "${summary.completedSessionCount} از ${summary.totalSessionCount} جلسه تکمیل شده است."
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onPrimaryContainer.copy(alpha = 0.82f),
            )
        }
    }
}

@Composable
private fun WeeklyMetric(
    label: String,
    minutes: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.56f),
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
    ) {
        Text(
            text = PersianDigits.format(minutes),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = "دقیقه",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WeeklyProgressMetric(
    percent: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.56f),
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
    ) {
        Text(
            text = "${PersianDigits.format(percent)}٪",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = "پیشرفت",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PlannerTaskHeader(
    remainingTaskCount: Int,
    visibleTaskCount: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = DarsYarClayIcon.Tasks,
            size = 42.dp,
            containerColor = scheme.tertiaryContainer,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = "فهرست وظایف",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$remainingTaskCount کار باقی‌مانده · $visibleTaskCount نمایش",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SessionCard(
    session: StudySession,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val completed = session.completed
    val subjectArt = DarsYarSubjectResolver.resolve(session.subject)
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val doneProgress by animateFloatAsState(
        targetValue = if (completed) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "session-done-progress",
    )
    val cardColor by animateColorAsState(
        targetValue = lerp(scheme.surfaceContainerLow, scheme.primaryContainer, doneProgress * 0.36f),
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "session-done-color",
    )
    val elevation by animateDpAsState(
        targetValue = if (completed) 1.dp else DarsYarTokens.clayCardElevation,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "session-done-elevation",
    )
    val titleColor by animateColorAsState(
        targetValue = if (completed) scheme.onSurfaceVariant else scheme.onSurface,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "session-title-color",
    )
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = cardColor,
        depth = DarsYarClayDepth.Raised,
        elevation = elevation,
        relief = 1f - 0.55f * doneProgress,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarSubjectVisual(
                    subject = session.subject,
                    size = 48.dp,
                    art = subjectArt,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (completed) TextDecoration.LineThrough else null,
                        color = titleColor,
                    )
                    SessionMetaRow(
                        subjectIcon = subjectArt.icon,
                        subjectLabel = session.subject.ifBlank { "بدون درس مشخص" },
                        startTime = formatTime(session.startMinutes),
                        durationLabel = "${PersianDigits.format(session.durationMinutes)} دقیقه",
                    )
                }
            }
            SessionActionRow(
                completed = completed,
                onToggle = onToggle,
                onEdit = onEdit,
                onDelete = onDelete,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SessionMetaRow(
    subjectIcon: DarsYarClayIcon,
    subjectLabel: String,
    startTime: String,
    durationLabel: String,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        SessionMetaPill(
            icon = subjectIcon,
            label = subjectLabel,
        )
        SessionMetaPill(
            icon = DarsYarClayIcon.StudySession,
            label = startTime,
        )
        SessionMetaPill(
            icon = DarsYarClayIcon.FocusTimer,
            label = durationLabel,
        )
    }
}

@Composable
private fun SessionMetaPill(
    icon: DarsYarClayIcon,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 16.dp,
            tint = MaterialTheme.colorScheme.primary,
            accent = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SessionActionRow(
    completed: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
    ) {
        DarsYarClayTextButton(
            text = if (completed) "✓ انجام‌شده" else "○ انجام‌نشده",
            onClick = onToggle,
            contentColor = if (completed) scheme.primary else scheme.onSurfaceVariant,
        )
        DarsYarClayTextButton(
            text = "ویرایش",
            onClick = onEdit,
            contentColor = scheme.onSurfaceVariant,
        )
        DarsYarClayTextButton(
            text = "حذف",
            onClick = onDelete,
            contentColor = scheme.error,
        )
    }
}

@Composable
private fun EmptyPlannerCard(
    title: String,
    subtitle: String,
    icon: DarsYarClayIcon = DarsYarClayIcon.Planner,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 12.dp, fromScale = 0.97f),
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
                    .size(96.dp)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(32.dp),
                        containerColor = scheme.secondaryContainer.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = icon,
                    contentDescription = null,
                    size = 72.dp,
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = scheme.onSurface,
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

@Composable
private fun PlannerDialogTitle(
    icon: DarsYarClayIcon,
    title: String,
    iconContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    iconTint: Color? = null,
    iconAccent: Color? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = icon,
            size = 42.dp,
            containerColor = iconContainerColor,
            tint = iconTint,
            accent = iconAccent,
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun PlannerValidationMessage(text: String) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = scheme.errorContainer.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Flat,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        color = scheme.onErrorContainer,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val scheme = MaterialTheme.colorScheme

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            PlannerDialogTitle(
                icon = DarsYarClayIcon.StudySession,
                title = if (session == null) "جلسهٔ جدید" else "ویرایش جلسه",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = "عنوان جلسه",
                )
                DarsYarClayTextField(
                    value = subject,
                    onValueChange = { subject = it.take(50) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = "درس (اختیاری)",
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                ) {
                    Text(
                        text = "روز هفته",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        items(listOf(6, 0, 1, 2, 3, 4, 5), key = { it }) { day ->
                            DarsYarClayChip(
                                label = weekdayName(day),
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
                            )
                        }
                    }
                }
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.surfaceContainerLow,
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.compactContentSpacing,
                            ),
                        ) {
                            DarsYarClayIconWell(
                                icon = DarsYarClayIcon.FocusTimer,
                                size = 38.dp,
                                containerColor = scheme.secondaryContainer,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(
                                    DarsYarTokens.microContentSpacing,
                                ),
                            ) {
                                Text(
                                    text = "ساعت شروع",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = startTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        DarsYarClayTextButton(
                            text = if (showTimePicker) "بستن انتخابگر" else "انتخاب ساعت",
                            onClick = { showTimePicker = !showTimePicker },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (showTimePicker) {
                            DarsYarSurface(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                                containerColor = scheme.surfaceContainerLowest,
                                depth = DarsYarClayDepth.Raised,
                                elevation = DarsYarTokens.clayControlElevation,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(DarsYarTokens.compactCardContentPadding),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(
                                        DarsYarTokens.compactContentSpacing,
                                    ),
                                ) {
                                    BoxWithConstraints(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (maxWidth < 264.dp) {
                                            TimeInput(
                                                state = timePickerState,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        } else {
                                            TimePicker(state = timePickerState)
                                        }
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(
                                            DarsYarTokens.smallContentSpacing,
                                            Alignment.End,
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(
                                            DarsYarTokens.smallContentSpacing,
                                        ),
                                    ) {
                                        DarsYarClayTextButton(
                                            text = "انصراف",
                                            onClick = { showTimePicker = false },
                                            contentColor = scheme.onSurfaceVariant,
                                        )
                                        DarsYarActionButton(
                                            text = "اعمال ساعت",
                                            onClick = {
                                                startTime = formatTime(
                                                    timePickerState.hour * 60 + timePickerState.minute,
                                                )
                                                showTimePicker = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                DarsYarClayTextField(
                    value = duration,
                    onValueChange = {
                        duration = PersianDigits.toPersianDigits(
                            PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(4),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = "مدت (دقیقه)",
                    singleLine = true,
                )
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.primaryContainer.copy(alpha = 0.32f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.compactContentSpacing,
                            ),
                        ) {
                            DarsYarClayIconWell(
                                icon = DarsYarClayIcon.Planner,
                                size = 38.dp,
                                containerColor = scheme.primaryContainer,
                            )
                            Text(
                                text = scheduledDate?.let { "تاریخ مشخص: ${formatDueDate(it)}" }
                                    ?: "جلسهٔ هفتگی بر اساس روز انتخاب‌شده",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.smallContentSpacing,
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.smallContentSpacing,
                            ),
                        ) {
                            DarsYarClayTextButton(
                                text = "تعیین تاریخ",
                                onClick = { showDatePicker = true },
                            )
                            if (scheduledDate != null) {
                                DarsYarClayTextButton(
                                    text = "حذف تاریخ",
                                    onClick = { scheduledDate = null },
                                    contentColor = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                when {
                    !validStartTime -> PlannerValidationMessage("ساعت شروع معتبر نیست.")
                    !validDuration -> PlannerValidationMessage(
                        "مدت جلسه باید بین ۱ تا ۱۴۴۰ دقیقه باشد.",
                    )
                    !staysWithinDay -> PlannerValidationMessage(
                        "جلسه نباید از نیمه‌شب عبور کند؛ ساعت شروع یا مدت را تغییر بده.",
                    )
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیره",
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
            )
        },
        dismissButton = {
            DarsYarClayTextButton(text = "انصراف", onClick = onDismiss)
        },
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
