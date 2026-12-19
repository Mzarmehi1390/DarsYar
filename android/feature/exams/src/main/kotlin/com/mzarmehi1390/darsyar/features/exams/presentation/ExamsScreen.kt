package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import kotlin.math.roundToInt
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSegmentedControl
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSettingsAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.features.exams.domain.ExamPercentageCalculator
import com.mzarmehi1390.darsyar.features.exams.domain.ExamDurationOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamSheetOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryAnalytics
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistorySummary
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamTakingState
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.UUID
import java.time.Instant
import java.time.ZoneId
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun ExamsScreen(viewModel: ExamViewModel, onSettings: (() -> Unit)? = null) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Flutter opens on «ساخت آزمون جدید», where the create action lives.
    var selectedExamSection by remember { mutableIntStateOf(0) }
    var takingSheet by remember { mutableStateOf<ExamSheet?>(null) }
    var answerKeySheet by remember { mutableStateOf<ExamSheet?>(null) }
    var historicalResult by remember { mutableStateOf<ExamResult?>(null) }
    var renameSheet by remember { mutableStateOf<ExamSheet?>(null) }
    var scheduleSheet by remember { mutableStateOf<ExamSheet?>(null) }
    var deleteSheet by remember { mutableStateOf<ExamSheet?>(null) }
    // A finished attempt can be read back or taken again from the same card.
    var reviewingSheet by remember { mutableStateOf<ExamSheet?>(null) }
    var reviewingResult by remember { mutableStateOf<ExamResult?>(null) }
    // Which saved sheet has its overflow menu open, so only one is ever expanded.
    var savedSheetMenuId by remember { mutableStateOf<String?>(null) }
    var isDeletingSheet by remember { mutableStateOf(false) }
    val historySummary = remember(state.results) { ExamHistoryAnalytics.summarize(state.results) }
    // The timer updates once per second; keep list derivations tied to their source data.
    val orderedResults = remember(state.results) {
        state.results.sortedByDescending { historyTimestamp(it.completedAt) }
    }
    val activeSheet = remember(state.sheets, state.activeExamId) {
        state.sheets.firstOrNull { it.id == state.activeExamId }
    }
    val savedSheets = remember(state.sheets) { state.sheets.asReversed() }

    // Retaking clears the finished attempt, then opens the same sheet again with
    // its key, duration and marking rules intact.
    val restartExam: (ExamSheet) -> Unit = { sheet ->
        viewModel.restartExam(sheet) { result ->
            if (result == ExamActionResult.Success) {
                selectedExamSection = 1
                takingSheet = ExamSheetOperations.restart(sheet)
            } else {
                scope.launch { snackbar.showSnackbar(result.toMessage()) }
            }
        }
    }

    // The persisted deadline remains authoritative in the background. Refresh only
    // while the screen is resumed, avoiding a needless per-second coroutine wakeup.
    LaunchedEffect(takingSheet?.id, state.takingState.isTaking, lifecycleOwner) {
        if (takingSheet != null && state.takingState.isTaking) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.refreshTimer()
                while (true) {
                    delay(1_000)
                    viewModel.refreshTimer()
                }
            }
        }
    }

    LaunchedEffect(state.activeExamId, state.takingState.examId, takingSheet?.id) {
        // Timer expiry completes the attempt in the ViewModel without going through
        // the finish confirmation. Leave the taking screen once the session resets.
        if (takingSheet != null && state.activeExamId == null && state.takingState.examId == null) {
            takingSheet = null
        }
    }

    takingSheet?.let { sheet ->
        Scaffold(
            containerColor = Color.Transparent,
            // The floating pill covers the bottom of the screen, so the snackbar
            // is lifted above it instead of appearing underneath.
            snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = darsYarPageBottomClearance())) },
        ) { contentPadding ->
            ExamTakingScreen(
                sheet = sheet,
                takingState = state.takingState,
                onPause = viewModel::pauseExam,
                onResume = viewModel::resumeExam,
                onBeginFinish = viewModel::beginFinish,
                onCancelFinish = viewModel::cancelFinish,
                onQuestionSelected = viewModel::selectQuestion,
                onDismiss = {
                    viewModel.cancelFinish()
                    viewModel.pauseExam()
                    takingSheet = null
                },
                onDraftChanged = { updated -> viewModel.saveSheet(updated) },
                onFinish = { updated ->
                    viewModel.saveSheet(updated) { saveResult ->
                        if (saveResult == ExamActionResult.Success) {
                            viewModel.completeExam(updated.id) { result ->
                                scope.launch { snackbar.showSnackbar(result.toMessage()) }
                                if (result is ExamActionResult.Completed) takingSheet = null
                            }
                        } else {
                            scope.launch { snackbar.showSnackbar(saveResult.toMessage()) }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding),
            )
        }
        return
    }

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
            title = "پاسخ‌برگ آزمون",
            subtitle = "آزمون‌ها، کلید پاسخ و نتایج",
            clayIcon = DarsYarClayIcon.Exams,
            trailing = onSettings?.let { action -> { DarsYarSettingsAction(action) } },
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
            DarsYarSegmentedControl(
                labels = listOf("آزمون جدید", "آزمون‌های من", "محاسبهٔ درصد"),
                semanticLabels = listOf("ساخت آزمون جدید", "آزمون‌های من", "ماشین‌حساب درصد آزمون"),
                tags = listOf(
                    "darsyar_exam_section_0",
                    "darsyar_exam_section_1",
                    "darsyar_exam_section_2",
                ),
                selectedIndex = selectedExamSection,
                onSelect = { selectedExamSection = it },
                modifier = Modifier.fillMaxWidth(),
            )
            LazyColumn(
                modifier = Modifier.weight(1f).testTag("darsyar_exams_list"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    bottom = darsYarPageBottomClearance(),
                ),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                item {
                    state.activeExamId?.let { activeId ->
                        activeSheet?.let { activeSheet ->
                            DarsYarSurface(
            modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize()
                                    .semantics { contentDescription = "darsyar_active_exam_card" },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
                                Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                                    ) {
                                        DarsYarClayIconWell(
                                            icon = DarsYarClayIcon.Exams,
                                            size = 38.dp,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        )
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                                            Text("آزمون فعال", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(activeSheet.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text("پاسخ‌های ثبت‌شده محفوظ‌اند؛ می‌توانی ادامه بدهی.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(
                                        onClick = {
                                            viewModel.startExam(activeSheet.id) { result ->
                                                if (result == ExamActionResult.Success) {
                                                    takingSheet = state.sheets.firstOrNull { it.id == activeSheet.id } ?: activeSheet
                                                } else {
                                                    scope.launch { snackbar.showSnackbar(result.toMessage()) }
                                                }
                                            }
                                        },
                                        modifier = Modifier.semantics {
                                            contentDescription = "darsyar_active_exam_resume"
                                        },
                                    ) { Text("بازگشت به آزمون") }
                                }
                            }
                        }
                    }
                }
                when (selectedExamSection) {
                    0 -> {
                        item {
                            AddExamSheetPanel(
                                onSave = { name, count, durationSeconds, negativeMarking, scheduledDate, answerKey ->
                                    val createdSheet = ExamSheet(
                                        id = UUID.randomUUID().toString(),
                                        name = name.trim(),
                                        questionCount = count,
                                        durationSeconds = durationSeconds,
                                        negativeMarking = negativeMarking,
                                        scheduledDate = scheduledDate,
                                        answerKey = answerKey,
                                    )
                                    viewModel.saveSheet(createdSheet) { result ->
                                        scope.launch {
                                            snackbar.showSnackbar(result.toMessage())
                                        }
                                        if (result == ExamActionResult.Success) selectedExamSection = 1
                                    }
                                },
                            )
                        }
                    }
                    1 -> {
                        item {
                            DarsYarSectionTitle("پاسخ‌برگ‌های ذخیره‌شده")
                        }
                        if (state.sheets.isEmpty()) {
                            item {
                                EmptyExamCard(
                                    "هنوز آزمونی نساخته‌ای — از بخش ساخت آزمون جدید، اولین پاسخ‌برگت را ایجاد کن.",
                                    icon = DarsYarClayIcon.Exams,
                                )
                            }
                        } else {
                            items(savedSheets, key = { it.id }) { sheet ->
                                DarsYarSurface(
            modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize()
                                        .semantics { contentDescription = "darsyar_exam_saved_card_${sheet.id}" },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
                                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            DarsYarClayIconWell(
                                                icon = DarsYarClayIcon.Exams,
                                                size = 38.dp,
                                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            )
                                            Text(
                                                sheet.name,
                                                modifier = Modifier.weight(1f).semantics {
                                                    contentDescription = "darsyar_exam_saved_sheet_${sheet.name}"
                                                },
                                                maxLines = 2,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                            )
                                            // One overflow menu instead of five buttons, as
                                            // in Flutter's saved_exam_card.dart.
                                            Box {
                                                DarsYarIconButton(
                                                    description = "مدیریت آزمون ${sheet.name}",
                                                    onClick = {
                                                        savedSheetMenuId =
                                                            if (savedSheetMenuId == sheet.id) null else sheet.id
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.MoreHoriz,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = savedSheetMenuId == sheet.id,
                                                    onDismissRequest = { savedSheetMenuId = null },
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text("تغییر نام") },
                                                        leadingIcon = {
                                                            DarsYarClayIcon(DarsYarClayIcon.Edit, contentDescription = null, size = 22.dp)
                                                        },
                                                        onClick = {
                                                            savedSheetMenuId = null
                                                            renameSheet = sheet
                                                        },
                                                    )
                                                    // A finished exam is not scheduled again; it is
                                                    // reviewed or taken again instead.
                                                    if (!sheet.isCompleted) {
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    if (sheet.scheduledDate == null) "زمان‌بندی" else "ویرایش تاریخ",
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                DarsYarClayIcon(DarsYarClayIcon.Planner, contentDescription = null, size = 22.dp)
                                                            },
                                                            onClick = {
                                                                savedSheetMenuId = null
                                                                scheduleSheet = sheet
                                                            },
                                                        )
                                                    }
                                                    DropdownMenuItem(
                                                        text = { Text("ویرایش کلید پاسخ") },
                                                        leadingIcon = {
                                                            DarsYarClayIcon(DarsYarClayIcon.Key, contentDescription = null, size = 22.dp)
                                                        },
                                                        onClick = {
                                                            savedSheetMenuId = null
                                                            answerKeySheet = sheet
                                                        },
                                                    )
                                                    if (!sheet.isCompleted) {
                                                        DropdownMenuItem(
                                                            text = { Text("ثبت نتیجه") },
                                                            leadingIcon = {
                                                                DarsYarClayIcon(
                                                                    DarsYarClayIcon.Exams,
                                                                    contentDescription = null,
                                                                    size = 22.dp,
                                                                )
                                                            },
                                                            onClick = {
                                                                savedSheetMenuId = null
                                                                viewModel.completeExam(sheet.id) { result ->
                                                                    scope.launch {
                                                                        snackbar.showSnackbar(result.toMessage())
                                                                    }
                                                                }
                                                            },
                                                        )
                                                    }
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                "حذف آزمون",
                                                                color = MaterialTheme.colorScheme.error,
                                                            )
                                                        },
                                                        enabled = state.sheets.size > 1,
                                                        leadingIcon = {
                                                            DarsYarClayIcon(
                                                                icon = DarsYarClayIcon.Delete,
                                                                contentDescription = null,
                                                                size = 22.dp,
                                                                tint = MaterialTheme.colorScheme.error,
                                                                accent = MaterialTheme.colorScheme.error,
                                                            )
                                                        },
                                                        onClick = {
                                                            savedSheetMenuId = null
                                                            deleteSheet = sheet
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            "${PersianDigits.format(sheet.questionCount)} سؤال  •  ${formatExamDuration(sheet.durationSeconds)}  •  ${PersianDigits.format(sheet.answers.size)} پاسخ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        // A finished attempt shows its result instead of a schedule.
                                        if (!sheet.isCompleted) {
                                            sheet.scheduledDate?.let { date ->
                                                Text("زمان‌بندی: ${formatScheduledExamDate(date)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        if (sheet.isCompleted) {
                                            val latestResult = orderedResults.firstOrNull { it.examId == sheet.id }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                DarsYarClayIcon(
                                                    icon = DarsYarClayIcon.Check,
                                                    contentDescription = null,
                                                    size = 20.dp,
                                                )
                                                Text(
                                                    "آزمون پایان یافته",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                latestResult?.percentage?.let { percentage ->
                                                    Text(
                                                        "آخرین نتیجه ${PersianDigits.toPersianDigits("${percentage.roundToInt()}٪")}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                            // A finished exam can be read back question by
                                            // question, or taken again with the same key.
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                                            ) {
                                                Button(
                                                    onClick = { reviewingSheet = sheet },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .semantics { contentDescription = "darsyar_exam_review_${sheet.id}" },
                                                ) {
                                                    DarsYarClayIcon(
                                                        icon = DarsYarClayIcon.Review,
                                                        contentDescription = null,
                                                        size = 22.dp,
                                                        tint = LocalContentColor.current,
                                                        accent = MaterialTheme.colorScheme.secondary,
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("بازبینی", fontWeight = FontWeight.Bold, maxLines = 1)
                                                }
                                                OutlinedButton(
                                                    onClick = { restartExam(sheet) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .semantics { contentDescription = "darsyar_exam_retake_${sheet.id}" },
                                                ) {
                                                    DarsYarClayIcon(
                                                        icon = DarsYarClayIcon.Retake,
                                                        contentDescription = null,
                                                        size = 22.dp,
                                                        tint = LocalContentColor.current,
                                                        accent = MaterialTheme.colorScheme.secondary,
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("آزمون دوباره", fontWeight = FontWeight.Bold, maxLines = 1)
                                                }
                                            }
                                        } else {
                                            // Flutter's saved card uses a compact
                                            // 142x44 filled button at the trailing
                                            // edge, not a full-width bar.
                                            Button(
                                                onClick = {
                                                    viewModel.startExam(sheet.id) { result ->
                                                        if (result == ExamActionResult.Success) {
                                                            takingSheet = state.sheets.firstOrNull { it.id == sheet.id } ?: sheet
                                                        } else {
                                                            scope.launch { snackbar.showSnackbar(result.toMessage()) }
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .width(142.dp)
                                                    .height(44.dp)
                                                    .align(Alignment.End)
                                                    .semantics { contentDescription = "darsyar_exam_start" },
                                            ) {
                                                Text(
                                                    if (sheet.answers.isEmpty()) "شروع آزمون" else "ادامه آزمون",
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Text(
                                "نتایج آزمون‌ها",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (state.results.isNotEmpty()) {
                            item(key = "exam-history-summary") { ExamHistorySummaryCard(historySummary) }
                        }
                        if (state.results.isEmpty()) {
                            item { EmptyExamCard("پس از ثبت نتیجه، کارنامه‌ها در این بخش نمایش داده می‌شوند.") }
                        } else {
                            items(orderedResults, key = { it.id }) { result ->
                                ExamHistoryResultCard(
                                    result = result,
                                    onReview = { reviewingResult = result },
                                    onEditAnswerKey = { historicalResult = result },
                                )
                            }
                        }
                    }
                    2 -> {
                        item { ExamPercentageCalculatorCard() }
                    }
                }
            }
        }
    }
}

answerKeySheet?.let { sheet ->
    AnswerKeyDialog(
        sheet = sheet,
        onDismiss = { answerKeySheet = null },
        onSave = { updated, onComplete ->
            viewModel.saveSheet(updated) { result ->
                onComplete(result == ExamActionResult.Success)
                scope.launch { snackbar.showSnackbar(result.toMessage()) }
                if (result == ExamActionResult.Success) answerKeySheet = null
            }
        },
    )
}

deleteSheet?.let { sheet ->
    val matchingNameCount = state.sheets.count { it.name == sheet.name }
    val linkedHistoryCount = state.results.count { result ->
        result.examId == sheet.id ||
            (matchingNameCount == 1 && result.examId == null && result.examName == sheet.name)
    }
    DeleteExamSheetDialog(
        sheet = sheet,
        linkedHistoryCount = linkedHistoryCount,
        isDeleting = isDeletingSheet,
        onDismiss = { if (!isDeletingSheet) deleteSheet = null },
        onConfirm = {
            if (!isDeletingSheet) {
                isDeletingSheet = true
                viewModel.deleteSheet(sheet.id) { result ->
                    isDeletingSheet = false
                    scope.launch {
                        snackbar.showSnackbar(
                            if (result == ExamActionResult.Success) {
                                "برگهٔ آزمون و تاریخچهٔ مرتبط حذف شدند"
                            } else result.toMessage(),
                        )
                    }
                    if (result == ExamActionResult.Success) deleteSheet = null
                }
            }
        },
    )
}

historicalResult?.let { result ->
    val historySheet = remember(result.id, result.answerKey, result.negativeMarking) {
        ExamSheet(
            id = "history-${result.id}",
            name = result.examName,
            questionCount = result.questionCount,
            negativeMarking = result.negativeMarking,
            answers = result.answers,
            answerKey = result.answerKey,
        )
    }
    AnswerKeyDialog(
        sheet = historySheet,
        onDismiss = { historicalResult = null },
        onSave = { updated, onComplete ->
            viewModel.updateHistoricalAnswerKey(
                resultId = result.id,
                answerKey = updated.answerKey,
                negativeMarking = updated.negativeMarking,
            ) { action ->
                onComplete(action == ExamActionResult.Success)
                scope.launch {
                    snackbar.showSnackbar(
                        if (action == ExamActionResult.Success) {
                            "کلید ذخیره شد و درصد نتیجه دوباره محاسبه شد"
                        } else action.toMessage(),
                    )
                }
                if (action == ExamActionResult.Success) historicalResult = null
            }
        },
    )
}

// Active exams render inline in the early return above, not as a dialog.
renameSheet?.let { sheet ->
    RenameExamDialog(
        sheet = sheet,
        onDismiss = { renameSheet = null },
        onSave = { name ->
            val updated = runCatching { ExamSheetOperations.rename(sheet, name) }.getOrNull()
            if (updated == null) {
                scope.launch { snackbar.showSnackbar("نام آزمون نمی‌تواند خالی باشد") }
            } else {
                viewModel.saveSheet(updated) { result ->
                    scope.launch {
                        snackbar.showSnackbar(
                            if (result == ExamActionResult.Success) "نام آزمون و نتایج مرتبط به‌روزرسانی شدند"
                            else result.toMessage(),
                        )
                        if (result == ExamActionResult.Success) renameSheet = null
                    }
                }
            }
        },
    )
}

scheduleSheet?.let { sheet ->
    EditExamScheduleDialog(
        sheet = sheet,
        onDismiss = { scheduleSheet = null },
        onSave = { scheduledDate ->
            viewModel.saveSheet(sheet.copy(scheduledDate = scheduledDate)) { result ->
                scope.launch {
                    snackbar.showSnackbar(
                        if (result == ExamActionResult.Success) "زمان‌بندی آزمون ذخیره شد"
                        else result.toMessage(),
                    )
                    if (result == ExamActionResult.Success) scheduleSheet = null
                }
            }
        },
    )
}

reviewingSheet?.let { sheet ->
    ExamReviewDialog(
        review = remember(sheet.id, sheet.answers, sheet.answerKey) {
            ExamReviewOperations.from(sheet)
        },
        onDismiss = { reviewingSheet = null },
        onRetake = {
            reviewingSheet = null
            restartExam(sheet)
        },
    )
}

reviewingResult?.let { result ->
    // History rows keep their own answer and key snapshots, so they are reviewed
    // from the result itself; a retake needs the sheet that produced them.
    val linkedSheet = state.sheets.firstOrNull { it.id == result.examId }
    ExamReviewDialog(
        review = remember(result.id, result.answers, result.answerKey) {
            ExamReviewOperations.from(result)
        },
        onDismiss = { reviewingResult = null },
        onRetake = linkedSheet?.let { sheet ->
            {
                reviewingResult = null
                restartExam(sheet)
            }
        },
    )
}


}



@Composable
private fun EditExamScheduleDialog(
    sheet: ExamSheet,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
) {
    val initialMillis = remember(sheet.id, sheet.scheduledDate) {
        sheet.scheduledDate?.let { value ->
            runCatching { LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull()
        }
    }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("زمان‌بندی آزمون") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                Text(sheet.name, style = MaterialTheme.typography.titleSmall)
                DatePicker(state = dateState, showModeToggle = false)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val date = dateState.selectedDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    onSave(date)
                },
            ) { Text("ذخیره") }
        },
        dismissButton = {
            Row {
                if (sheet.scheduledDate != null) {
                    TextButton(onClick = { onSave(null) }) { Text("حذف تاریخ") }
                }
                TextButton(onClick = onDismiss) { Text("انصراف") }
            }
        },
    )
}

internal fun formatScheduledExamDate(value: String): String = runCatching {
    JalaliDate.fromGregorian(LocalDate.parse(value)).toDisplayString()
}.getOrDefault(value).let(PersianDigits::toPersianDigits)

private fun formatExamDuration(durationSeconds: Int): String {
    val totalMinutes = (durationSeconds.coerceAtLeast(0) + 59) / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${PersianDigits.format(hours)} ساعت و ${PersianDigits.format(minutes)} دقیقه"
        hours > 0 -> "${PersianDigits.format(hours)} ساعت"
        else -> "${PersianDigits.format(minutes)} دقیقه"
    }
}

private fun historyTimestamp(value: String): Long =
    ExamHistoryDateTime.parseInstant(value)?.toEpochMilli() ?: 0L

internal fun formatHistoryDate(value: String): String {
    val localDateTime = ExamHistoryDateTime.parseInstant(value)
        ?.atZone(ZoneId.systemDefault())
        ?: return value
    val jalaliDate = JalaliDate.fromGregorian(localDateTime.toLocalDate()).toDisplayString()
    val localTime = "%02d:%02d".format(localDateTime.hour, localDateTime.minute)
    return PersianDigits.toPersianDigits("$jalaliDate $localTime")
}

@Composable
private fun RenameExamDialog(
    sheet: ExamSheet,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember(sheet.id) { mutableStateOf(sheet.name) }
    val normalizedName = name.trim()
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغییر نام پاسخ‌برگ") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(100) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("نام آزمون") },
                singleLine = true,
                supportingText = { Text("نام جدید در نتایج مرتبط نیز هماهنگ می‌شود") },
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(normalizedName) },
                enabled = normalizedName.isNotEmpty() && normalizedName != sheet.name,
            ) { Text("ذخیرهٔ نام") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}


@Composable
private fun ExamHistoryResultCard(
    result: ExamResult,
    onReview: () -> Unit,
    onEditAnswerKey: () -> Unit,
) {
    val hasScore = result.percentage != null
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            // Header follows exam_result_card.dart: a 42dp tinted icon well,
            // the exam name, and a rounded percentage badge.
            Row(verticalAlignment = Alignment.CenterVertically) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Exams,
                    size = 44.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    result.examName,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    result.percentage
                        ?.let { PersianDigits.toPersianDigits("${it.roundToInt()}٪") }
                        ?: "بدون کلید",
                    modifier = Modifier
                        .widthIn(min = 64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (hasScore) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        .border(
                            1.dp,
                            if (hasScore) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = if (hasScore) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HistoryMetaPill(DarsYarClayIcon.Planner, formatHistoryDate(result.completedAt))
                HistoryMetaPill(
                    DarsYarClayIcon.Exams,
                    "${PersianDigits.format(result.questionCount)} سؤال",
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HistoryMetaPill(
                    DarsYarClayIcon.Check,
                    "درست: ${PersianDigits.format(result.correct)}",
                )
                HistoryMetaPill(
                    DarsYarClayIcon.Cross,
                    "غلط: ${PersianDigits.format(result.wrong)}",
                )
                HistoryMetaPill(
                    DarsYarClayIcon.Minus,
                    "بی‌پاسخ: ${PersianDigits.format(result.unanswered)}",
                )
            }
            TextButton(
                onClick = onReview,
                modifier = Modifier
                    .align(Alignment.Start)
                    .semantics { contentDescription = "darsyar_exam_review_result_${result.id}" },
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Review,
                    contentDescription = null,
                    size = 20.dp,
                )
                Spacer(Modifier.width(7.dp))
                Text("بازبینی پاسخ‌ها")
            }
            // Flutter only offers key entry for results without a score.
            if (!hasScore) {
                TextButton(
                    onClick = onEditAnswerKey,
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Key,
                        contentDescription = null,
                        size = 20.dp,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("ثبت کلید و محاسبه درصد")
                }
            }
        }
    }
}

/** Compact icon-led metadata pill from exam_result_card.dart's _MetaPill. */
@Composable
private fun HistoryMetaPill(icon: DarsYarClayIcon, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                RoundedCornerShape(10.dp),
            )
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 16.dp,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ExamHistorySummaryCard(summary: ExamHistorySummary) {
    DarsYarSurface(
            modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Progress,
                    size = 36.dp,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                )
                Text("خلاصهٔ عملکرد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                HistoryMetric("تعداد آزمون", summary.attemptCount.toString(), Modifier.weight(1f))
                HistoryMetric("میانگین درصد", summary.averagePercentage?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) } ?: "—", Modifier.weight(1f))
                HistoryMetric("بهترین درصد", summary.bestPercentage?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) } ?: "—", Modifier.weight(1f))
            }
            if (summary.recentTrend.isNotEmpty()) {
                Text("روند ۷ نتیجهٔ قابل محاسبه", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                    summary.recentTrend.forEachIndexed { index, value ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                (index + 1).toString(),
                                modifier = Modifier.width(22.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier.weight(1f).height(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(
                                        (value / 100.0).coerceIn(0.0, 1.0).toFloat(),
                                    )
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                            Text(
                                "${value.toInt()}٪",
                                modifier = Modifier.width(46.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            )
                        }
                    }
                }
            }
            if (summary.scoredAttemptCount < summary.attemptCount) {
                Text(
                    "${summary.attemptCount - summary.scoredAttemptCount} نتیجه بدون کلید پاسخ، از میانگین کنار گذاشته شده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HistoryMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun EmptyExamCard(message: String, icon: DarsYarClayIcon = DarsYarClayIcon.Sparkle) {
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = icon,
                size = 56.dp,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            )
            Text(
                message,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AddExamSheetDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, questionCount: Int, durationSeconds: Int, negativeMarking: Boolean, configureAnswerKey: Boolean, scheduledDate: String?) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var count by remember { mutableStateOf(PersianDigits.format(20)) }
    var hours by remember { mutableStateOf(PersianDigits.format(0)) }
    var minutes by remember { mutableStateOf(PersianDigits.format(30)) }
    var seconds by remember { mutableStateOf(PersianDigits.format(0)) }
    var negativeMarking by remember { mutableStateOf(false) }
    var configureAnswerKey by remember { mutableStateOf(true) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val parsedCount = PersianDigits.toLatinDigits(count).toIntOrNull()
    val parsedDuration = ExamDurationOperations.toSeconds(
        PersianDigits.toLatinDigits(hours).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(minutes).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(seconds).toIntOrNull() ?: -1,
    )

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { contentDescription = "darsyar_exam_creation_dialog" },
        title = { Text("برگهٔ آزمون جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    label = { Text("نام آزمون") },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "darsyar_exam_name" },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = count,
                    onValueChange = { count = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(3)) },
                    label = { Text("تعداد سؤال") },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "darsyar_exam_question_count" },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text("مدت آزمون", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                    OutlinedTextField(
                        value = hours,
                        onValueChange = { hours = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(2)) },
                        modifier = Modifier.weight(1f).semantics { contentDescription = "darsyar_exam_duration_hours" },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("ساعت") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = { minutes = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(2)) },
                        modifier = Modifier.weight(1f).semantics { contentDescription = "darsyar_exam_duration_minutes" },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("دقیقه") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = seconds,
                        onValueChange = { seconds = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(2)) },
                        modifier = Modifier.weight(1f).semantics { contentDescription = "darsyar_exam_duration_seconds" },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("ثانیه") },
                        singleLine = true,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                ) {
                    listOf(15, 30, 45, 60, 90, 120).forEach { preset ->
                        TextButton(
                            onClick = {
                                hours = PersianDigits.format(preset / 60)
                                minutes = PersianDigits.format(preset % 60)
                                seconds = PersianDigits.format(0)
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(PersianDigits.format(preset), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(
                    "زمان باید بین ۱ ثانیه تا ۲۴ ساعت باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = negativeMarking,
                        onCheckedChange = { negativeMarking = it },
                    )
                    Text("اعمال نمرهٔ منفی")
                }
                androidx.compose.material3.OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        "تاریخ آزمون: ${formatScheduledExamDate(date)}"
                    } ?: "افزودن تاریخ آزمون (اختیاری)")
                }
                if (selectedDateMillis != null) TextButton(onClick = { selectedDateMillis = null }) { Text("حذف تاریخ") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = configureAnswerKey,
                        onCheckedChange = { configureAnswerKey = it },
                        modifier = Modifier.semantics {
                            contentDescription = "darsyar_exam_configure_answer_key"
                        },
                    )
                    Text("ورود کلید پاسخ پس از ساخت")
                }
            }
        },
        confirmButton = {
            val submitExam = {
                val scheduledDate = selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }
                onSave(name, parsedCount ?: 0, parsedDuration ?: 0, negativeMarking, configureAnswerKey, scheduledDate)
            }
            Button(
                onClick = submitExam,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "darsyar_exam_save"
                    role = Role.Button
                    onClick(label = "ذخیره") {
                        submitExam()
                        true
                    }
                },
                enabled = name.isNotBlank() &&
                    parsedCount != null && parsedCount in 1..200 &&
                    parsedDuration != null,
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { selectedDateMillis = datePickerState.selectedDateMillis; showDatePicker = false }) { Text("تأیید") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("انصراف") } },
        ) { DatePicker(state = datePickerState) }
    }
}

private fun ExamActionResult.toMessage(): String = when (this) {
    ExamActionResult.Success -> "عملیات با موفقیت انجام شد"
    is ExamActionResult.Completed -> "نتیجهٔ آزمون ثبت شد"
    ExamActionResult.SheetNotFound -> "برگهٔ آزمون پیدا نشد"
    ExamActionResult.CannotDeleteLastSheet -> "آخرین برگهٔ آزمون قابل حذف نیست"
    is ExamActionResult.Invalid -> reason
    is ExamActionResult.Failure -> cause.message ?: "عملیات ناموفق بود"
}


@Composable
private fun ExamTakingDialog(
    sheet: ExamSheet,
    takingState: ExamTakingState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onBeginFinish: () -> Boolean,
    onCancelFinish: () -> Unit,
    onQuestionSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    onDraftChanged: (ExamSheet) -> Unit,
    onFinish: (ExamSheet) -> Unit,
) {
    var currentQuestion by remember(sheet.id) { mutableStateOf(takingState.currentQuestionNumber) }
    var answers by remember(sheet.id) { mutableStateOf(sheet.answers) }
    var marked by remember(sheet.id) { mutableStateOf(sheet.marked) }
    var showFinishConfirmation by remember { mutableStateOf(false) }

    val updatedSheet = sheet.copy(answers = answers, marked = marked)
    val answeredCount = answers.size
    val unansweredCount = (sheet.questionCount - answeredCount).coerceAtLeast(0)

    LaunchedEffect(takingState.currentQuestionNumber) {
        currentQuestion = takingState.currentQuestionNumber.coerceIn(1, sheet.questionCount)
    }

    fun selectQuestion(number: Int) {
        val selected = number.coerceIn(1, sheet.questionCount)
        currentQuestion = selected
        onQuestionSelected(selected)
    }

    LaunchedEffect(takingState.isFinishing, takingState.remainingSeconds) {
        // Expiry is submitted automatically by the ViewModel; only manual finish asks for confirmation.
        if (takingState.isFinishing && takingState.remainingSeconds > 0) {
            showFinishConfirmation = true
        } else if (takingState.remainingSeconds == 0) {
            showFinishConfirmation = false
        }
    }

    DarsYarAlertDialog(
        onDismissRequest = { if (!takingState.isSavingResult) onDismiss() },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                Text(sheet.name, style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val totalSeconds = takingState.remainingSeconds.coerceAtLeast(0)
                    val minutes = totalSeconds / 60
                    val seconds = totalSeconds % 60
                    Text(
                        "زمان باقی‌مانده: %02d:%02d".format(minutes, seconds),
                        modifier = Modifier.semantics { contentDescription = "darsyar_exam_timer" },
                        color = if (totalSeconds <= 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(
                        onClick = if (takingState.isTaking) onPause else onResume,
                        enabled = !takingState.isSavingResult,
                        modifier = Modifier.semantics {
                            contentDescription = if (takingState.isTaking) "توقف موقت آزمون" else "ادامه زمان آزمون"
                        },
                    ) {
                        Text(if (takingState.isTaking) "توقف موقت" else "ادامهٔ زمان")
                    }
                }
                Text(
                    "${PersianDigits.format(answeredCount)} پاسخ ثبت‌شده · ${PersianDigits.format(unansweredCount)} بی‌پاسخ · ${PersianDigits.format(marked.size)} علامت‌دار",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { answeredCount.toFloat() / sheet.questionCount.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "پیشرفت پاسخ‌گویی: ${PersianDigits.format(answeredCount)} از ${PersianDigits.format(sheet.questionCount)} سؤال"
                    },
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.formFieldSpacing),
            ) {
                Text("انتخاب شمارهٔ سؤال", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
                    items(sheet.questionCount) { index ->
                        val number = index + 1
                        val isAnswered = answers.containsKey(number)
                        val isMarked = number in marked
                        val container = when {
                            number == currentQuestion -> MaterialTheme.colorScheme.primary
                            isMarked -> MaterialTheme.colorScheme.tertiaryContainer
                            isAnswered -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val content = when {
                            number == currentQuestion -> MaterialTheme.colorScheme.onPrimary
                            isMarked -> MaterialTheme.colorScheme.onTertiaryContainer
                            isAnswered -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        androidx.compose.material3.FilledTonalButton(
                            onClick = { selectQuestion(number) },
                            enabled = !takingState.isSavingResult,
                            colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                containerColor = container,
                                contentColor = content,
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.semantics {
                                contentDescription = buildString {
                                    append("سؤال ${PersianDigits.format(number)}")
                                    append(if (number == currentQuestion) "، سؤال فعلی" else "")
                                    append(if (isAnswered) "، پاسخ داده شده" else "، بی‌پاسخ")
                                    append(if (isMarked) "، علامت‌دار" else "")
                                }
                            },
                        ) { Text(PersianDigits.format(number)) }
                    }
                }

                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("سؤال ${PersianDigits.format(currentQuestion)} از ${PersianDigits.format(sheet.questionCount)}", fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = {
                                    marked = if (currentQuestion in marked) marked - currentQuestion else marked + currentQuestion
                                    onDraftChanged(sheet.copy(answers = answers, marked = marked))
                                },
                                enabled = !takingState.isSavingResult,
                                modifier = Modifier.semantics {
                                    contentDescription = if (currentQuestion in marked) "حذف علامت سؤال ${PersianDigits.format(currentQuestion)}" else "علامت‌گذاری سؤال ${PersianDigits.format(currentQuestion)} برای بازگشت"
                                },
                            ) {
                                Text(if (currentQuestion in marked) "حذف علامت" else "علامت برای بازگشت")
                            }
                        }
                        (0..3).forEach { option ->
                            val selected = answers[currentQuestion] == option
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    val updated = ExamSheetOperations.setAnswer(
                                        updatedSheet,
                                        question = currentQuestion,
                                        answer = option,
                                    )
                                    answers = updated.answers
                                    marked = updated.marked
                                    onDraftChanged(updated)
                                },
                                enabled = !takingState.isSavingResult,
                                modifier = Modifier.fillMaxWidth().semantics {
                                    contentDescription = "گزینه ${PersianDigits.format(option + 1)} برای سؤال ${PersianDigits.format(currentQuestion)}${if (selected) "، انتخاب‌شده" else ""}"
                                },
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(
                                    text = listOf("گزینهٔ ۱", "گزینهٔ ۲", "گزینهٔ ۳", "گزینهٔ ۴")[option],
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        if (currentQuestion in answers) {
                            TextButton(
                                onClick = {
                                    val updated = ExamSheetOperations.setAnswer(
                                        updatedSheet,
                                        question = currentQuestion,
                                        answer = null,
                                        marked = currentQuestion in marked,
                                    )
                                    answers = updated.answers
                                    marked = updated.marked
                                    onDraftChanged(updated)
                                },
                                enabled = !takingState.isSavingResult,
                            ) { Text("پاک‌کردن پاسخ") }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = { selectQuestion(currentQuestion - 1) },
                        enabled = currentQuestion > 1 && !takingState.isSavingResult,
                    ) { Text("سؤال قبلی") }
                    TextButton(
                        onClick = { selectQuestion(currentQuestion + 1) },
                        enabled = currentQuestion < sheet.questionCount && !takingState.isSavingResult,
                    ) { Text("سؤال بعدی") }
                }
            }
        },
        confirmButton = {
            when {
                takingState.isSavingResult -> {
                    Button(onClick = {}, enabled = false) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.width(18.dp).height(18.dp),
                                strokeWidth = 2.dp,
                            )
                            Text("در حال ثبت نتیجه…")
                        }
                    }
                }
                takingState.isFinishing && takingState.remainingSeconds == 0 -> {
                    Button(onClick = { onFinish(updatedSheet) }) {
                        Text("تلاش دوباره برای ثبت نتیجه")
                    }
                }
                else -> {
                    Button(onClick = {
                        if (onBeginFinish()) showFinishConfirmation = true
                    }) { Text("پایان و ثبت نتیجه") }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !takingState.isSavingResult,
            ) { Text("ذخیره و خروج") }
        },
    )

    if (showFinishConfirmation) {
        DarsYarAlertDialog(
            onDismissRequest = {
                showFinishConfirmation = false
                onCancelFinish()
            },
            title = { Text("ثبت نهایی آزمون؟") },
            text = {
                Text(
                    "${answeredCount} پاسخ داده شده و ${unansweredCount} سؤال بی‌پاسخ باقی مانده است. پس از ثبت، نتیجه در تاریخچه ذخیره می‌شود.",
                )
            },
            confirmButton = {
                Button(onClick = {
                    showFinishConfirmation = false
                    onFinish(updatedSheet)
                }) { Text("ثبت نتیجه") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinishConfirmation = false
                    onCancelFinish()
                }) { Text("بازگشت به آزمون") }
            },
        )
    }
}


@Composable
internal fun AnswerKeyDialog(
    sheet: ExamSheet,
    onDismiss: () -> Unit,
    onSave: (ExamSheet, (Boolean) -> Unit) -> Unit,
) {
    var answerKey by remember(sheet.id) { mutableStateOf(sheet.answerKey) }
    var negativeMarking by remember(sheet.id) { mutableStateOf(sheet.negativeMarking) }
    var isSaving by remember(sheet.id) { mutableStateOf(false) }

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_answer_key_dialog"),
        scrollBodyContent = false,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                Text("کلید پاسخ")
                Text(sheet.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = negativeMarking, onCheckedChange = { negativeMarking = it }, enabled = !isSaving)
                    Text("اعمال نمرهٔ منفی (هر ۳ غلط = ۱ درست)")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${PersianDigits.format(answerKey.size)} از ${PersianDigits.format(sheet.questionCount)} سؤال دارای کلید پاسخ است.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = {
                            answerKey = ExamSheetOperations.clearAnswerKey(
                                sheet.copy(answerKey = answerKey),
                            ).answerKey
                        },
                        enabled = answerKey.isNotEmpty() && !isSaving,
                    ) {
                        Text("پاک‌کردن همه")
                    }
                }
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { answerKey.size.toFloat() / sheet.questionCount.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                    items(sheet.questionCount) { index ->
                        val question = index + 1
                        // Flutter's answer_key_editor_sheet.dart renders every
                        // question as a dense rounded row whose الف/ب/ج/د
                        // chips toggle: tapping the selected chip clears it.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.24f))
                                .border(
                                    0.8.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f),
                                    RoundedCornerShape(14.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "سؤال ${PersianDigits.format(question)}",
                                modifier = Modifier.width(64.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (0..3).forEach { option ->
                                    val selected = answerKey[question] == option
                                    Text(
                                        listOf("الف", "ب", "ج", "د")[option],
                                        modifier = Modifier
                                            .widthIn(min = 38.dp)
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.48f),
                                            )
                                            .border(
                                                if (selected) 1.3.dp else 0.8.dp,
                                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.62f),
                                                RoundedCornerShape(11.dp),
                                            )
                                            .clickable(enabled = !isSaving) {
                                                answerKey = ExamSheetOperations.setAnswerKeyOption(
                                                    sheet.copy(answerKey = answerKey),
                                                    question,
                                                    if (selected) null else option,
                                                ).answerKey
                                            }
                                            .semantics {
                                                contentDescription = "سؤال ${PersianDigits.format(question)}، گزینه ${listOf("الف", "ب", "ج", "د")[option]}"
                                                role = Role.Button
                                                if (selected) this.selected = true
                                            }
                                            .padding(horizontal = 10.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isSaving) {
                        isSaving = true
                        onSave(sheet.copy(answerKey = answerKey, negativeMarking = negativeMarking)) {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving,
            ) {
                if (isSaving) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(18.dp).height(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Text("در حال ذخیره…")
                    }
                } else {
                    Text("ذخیرهٔ کلید")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("انصراف") }
        },
    )
}


@Composable
private fun ExamPercentageCalculatorCard() {
    var correct by remember { mutableStateOf(PersianDigits.format(0)) }
    var wrong by remember { mutableStateOf(PersianDigits.format(0)) }
    var unanswered by remember { mutableStateOf(PersianDigits.format(0)) }

    fun parseCount(value: String): Int = PersianDigits.toLatinDigits(value).toIntOrNull() ?: 0

    fun sanitize(value: String): String = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(value).filter(Char::isDigit).take(3))

    val correctCount = parseCount(correct)
    val wrongCount = parseCount(wrong)
    val unansweredCount = parseCount(unanswered)
    val result = ExamPercentageCalculator.calculate(correctCount, wrongCount, unansweredCount)
    val valid = result.withoutPenalty != null

    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            // Header, hint, compact 88dp fields and icon-led result rows all
            // follow lib/exam_percentage_calculator.dart.
            Row(verticalAlignment = Alignment.CenterVertically) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Calculator,
                    size = 38.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "ماشین‌حساب درصد آزمون",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                "تعداد پاسخ‌های درست، غلط و بی‌پاسخ را وارد کن؛ مجموع باید حداکثر ۲۰۰ باشد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PercentageCountField("درست", correct, { correct = sanitize(it) }, Modifier.width(88.dp))
                PercentageCountField("غلط", wrong, { wrong = sanitize(it) }, Modifier.width(88.dp))
                PercentageCountField("بی‌پاسخ", unanswered, { unanswered = sanitize(it) }, Modifier.width(88.dp))
            }
            if (!valid) {
                Text(
                    "برای محاسبه، تعدادها را طوری وارد کن که مجموع بین ۱ تا ۲۰۰ باشد.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            PercentageResultRow(
                label = "بدون نمره منفی",
                value = result.withoutPenalty?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) } ?: "—",
                icon = DarsYarClayIcon.Check,
            )
            PercentageResultRow(
                label = "با نمره منفی (هر ۳ غلط = ۱ درست)",
                value = result.withPenalty?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) } ?: "—",
                icon = DarsYarClayIcon.Minus,
            )
        }
    }
}

@Composable
private fun PercentageCountField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        label = { Text(label) },
        singleLine = true,
    )
}

@Composable
private fun PercentageResultRow(label: String, value: String, icon: DarsYarClayIcon) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 22.dp,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
