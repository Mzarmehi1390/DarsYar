package com.mzarmehi1390.darsyar.features.exams.presentation

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarHeaderActions
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSegmentedControl
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSnackbarHost
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.JalaliDatePickerDialog
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.exams.domain.AnswerKeyPasteParser
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryAnalytics
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistorySummary
import com.mzarmehi1390.darsyar.features.exams.domain.ExamPercentageCalculator
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamSheetOperations
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ExamsScreen(
    viewModel: ExamViewModel,
    onSettings: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    openSheetId: String? = null,
    openResultId: String? = null,
    onOpenSheetHandled: () -> Unit = {},
    onOpenResultHandled: () -> Unit = {},
) {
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

    LaunchedEffect(openSheetId, state.isLoading, state.sheets) {
        val sheetId = openSheetId ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect
        selectedExamSection = 1
        val sheet = state.sheets.firstOrNull { it.id == sheetId }
        if (sheet != null) {
            if (sheet.isCompleted) reviewingSheet = sheet else answerKeySheet = sheet
        }
        onOpenSheetHandled()
    }

    LaunchedEffect(openResultId, state.isLoading, state.results) {
        val resultId = openResultId ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect
        selectedExamSection = 1
        val result = state.results.firstOrNull { it.id == resultId }
        if (result != null) reviewingResult = result
        onOpenResultHandled()
    }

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
            snackbarHost = {
                DarsYarSnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier.padding(bottom = darsYarPageBottomClearance()),
                )
            },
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
                title = "پاسخ‌برگ آزمون",
                subtitle = "آزمون‌ها، کلید پاسخ و نتایج",
                clayIcon = DarsYarClayIcon.Exams,
                trailing = if (onSearch != null || onSettings != null) {
                    { DarsYarHeaderActions(onSearch = onSearch, onSettings = onSettings) }
                } else {
                    null
                },
            )
            state.errorMessage?.let { message -> ExamErrorCard(message = message) }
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
                    contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                ) {
                    item {
                        if (selectedExamSection == 0) {
                            activeSheet?.let { activeSheet ->
                                ActiveExamCard(
                                    sheetName = activeSheet.name,
                                    onResume = {
                                        viewModel.startExam(activeSheet.id) { result ->
                                            if (result == ExamActionResult.Success) {
                                                takingSheet = state.sheets.firstOrNull {
                                                    it.id == activeSheet.id
                                                } ?: activeSheet
                                            } else {
                                                scope.launch {
                                                    snackbar.showSnackbar(result.toMessage())
                                                }
                                            }
                                        }
                                    },
                                )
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
                                            if (result == ExamActionResult.Success) {
                                                selectedExamSection = 1
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        1 -> {
                            item { DarsYarSectionTitle("پاسخ‌برگ‌های ذخیره‌شده") }
                            if (state.sheets.isEmpty()) {
                                item {
                                    ExamEmptyCard(
                                        message = "هنوز آزمونی نساخته‌ای — از بخش ساخت آزمون جدید، اولین پاسخ‌برگت را ایجاد کن.",
                                        icon = DarsYarClayIcon.Exams,
                                    )
                                }
                            } else {
                                items(savedSheets, key = { it.id }) { sheet ->
                                    val latestResult = orderedResults.firstOrNull { it.examId == sheet.id }
                                    SavedExamCard(
                                        sheet = sheet,
                                        latestResult = latestResult,
                                        isActive = state.activeExamId == sheet.id,
                                        menuExpanded = savedSheetMenuId == sheet.id,
                                        canDelete = state.sheets.size > 1,
                                        onToggleMenu = {
                                            savedSheetMenuId =
                                                if (savedSheetMenuId == sheet.id) null else sheet.id
                                        },
                                        onDismissMenu = { savedSheetMenuId = null },
                                        onRename = {
                                            savedSheetMenuId = null
                                            renameSheet = sheet
                                        },
                                        onSchedule = {
                                            savedSheetMenuId = null
                                            scheduleSheet = sheet
                                        },
                                        onEditAnswerKey = {
                                            savedSheetMenuId = null
                                            answerKeySheet = sheet
                                        },
                                        onComplete = {
                                            savedSheetMenuId = null
                                            viewModel.completeExam(sheet.id) { result ->
                                                scope.launch {
                                                    snackbar.showSnackbar(result.toMessage())
                                                }
                                            }
                                        },
                                        onDelete = {
                                            savedSheetMenuId = null
                                            deleteSheet = sheet
                                        },
                                        onStart = {
                                            viewModel.startExam(sheet.id) { result ->
                                                if (result == ExamActionResult.Success) {
                                                    takingSheet = state.sheets.firstOrNull {
                                                        it.id == sheet.id
                                                    } ?: sheet
                                                } else {
                                                    scope.launch {
                                                        snackbar.showSnackbar(result.toMessage())
                                                    }
                                                }
                                            }
                                        },
                                        onReview = { reviewingSheet = sheet },
                                        onRetake = { restartExam(sheet) },
                                    )
                                }
                            }
                            item { DarsYarSectionTitle("نتایج آزمون‌ها") }
                            if (state.results.isNotEmpty()) {
                                item(key = "exam-history-summary") {
                                    ExamHistorySummaryCard(historySummary)
                                }
                            }
                            if (state.results.isEmpty()) {
                                item {
                                    ExamEmptyCard(
                                        message = "پس از ثبت نتیجه، کارنامه‌ها در این بخش نمایش داده می‌شوند.",
                                    )
                                }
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
                                } else {
                                    result.toMessage()
                                },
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
                            } else {
                                action.toMessage()
                            },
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
                                if (result == ExamActionResult.Success) {
                                    "نام آزمون و نتایج مرتبط به‌روزرسانی شدند"
                                } else {
                                    result.toMessage()
                                },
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
private fun ActiveExamCard(
    sheetName: String,
    onResume: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .semantics { contentDescription = "darsyar_active_exam_card" }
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
                    icon = DarsYarClayIcon.Exams,
                    size = 44.dp,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.62f),
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = "آزمون فعال",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = sheetName,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = "پاسخ‌های ثبت‌شده محفوظ‌اند؛ می‌توانی ادامه بدهی.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onPrimaryContainer.copy(alpha = 0.82f),
            )
            DarsYarActionButton(
                text = "بازگشت به آزمون",
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_active_exam_resume" },
            )
        }
    }
}

@Composable
private fun SavedExamCard(
    sheet: ExamSheet,
    latestResult: ExamResult?,
    isActive: Boolean,
    menuExpanded: Boolean,
    canDelete: Boolean,
    onToggleMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onRename: () -> Unit,
    onSchedule: () -> Unit,
    onEditAnswerKey: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onStart: () -> Unit,
    onReview: () -> Unit,
    onRetake: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val completed = sheet.isCompleted
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .semantics { contentDescription = "darsyar_exam_saved_card_${sheet.id}" }
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(28.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = if (completed) {
                    scheme.primary.copy(alpha = 0.22f)
                } else {
                    scheme.outlineVariant.copy(alpha = 0.42f)
                },
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayCardElevation,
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
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Exams,
                    size = 42.dp,
                    containerColor = if (completed) {
                        scheme.primaryContainer
                    } else {
                        scheme.tertiaryContainer
                    },
                )
                Text(
                    text = sheet.name,
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            contentDescription = "darsyar_exam_saved_sheet_${sheet.name}"
                        },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
                // One overflow menu instead of five buttons, as in Flutter's saved_exam_card.dart.
                Box {
                    DarsYarIconButton(
                        description = "مدیریت آزمون ${sheet.name}",
                        onClick = onToggleMenu,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = onDismissMenu,
                    ) {
                        DropdownMenuItem(
                            text = { Text("تغییر نام") },
                            leadingIcon = {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.Edit,
                                    contentDescription = null,
                                    size = 22.dp,
                                )
                            },
                            onClick = onRename,
                        )
                        // A finished exam is not scheduled again; it is reviewed or taken again instead.
                        if (!completed) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (sheet.scheduledDate == null) "زمان‌بندی" else "ویرایش تاریخ",
                                    )
                                },
                                leadingIcon = {
                                    DarsYarClayIcon(
                                        icon = DarsYarClayIcon.Planner,
                                        contentDescription = null,
                                        size = 22.dp,
                                    )
                                },
                                onClick = onSchedule,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("ویرایش کلید پاسخ") },
                            leadingIcon = {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.Key,
                                    contentDescription = null,
                                    size = 22.dp,
                                )
                            },
                            onClick = onEditAnswerKey,
                        )
                        if (!completed) {
                            DropdownMenuItem(
                                text = { Text("ثبت نتیجه") },
                                leadingIcon = {
                                    DarsYarClayIcon(
                                        icon = DarsYarClayIcon.Exams,
                                        contentDescription = null,
                                        size = 22.dp,
                                    )
                                },
                                onClick = onComplete,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("حذف آزمون", color = scheme.error) },
                            enabled = canDelete,
                            leadingIcon = {
                                DarsYarClayIcon(
                                    icon = DarsYarClayIcon.Delete,
                                    contentDescription = null,
                                    size = 22.dp,
                                    tint = scheme.error,
                                    accent = scheme.error,
                                )
                            },
                            onClick = onDelete,
                        )
                    }
                }
            }
            Text(
                text = "${PersianDigits.format(sheet.questionCount)} سؤال  •  " +
                    "${formatExamDuration(sheet.durationSeconds)}  •  " +
                    "${PersianDigits.format(sheet.answers.size)} پاسخ",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            // A finished attempt shows its result instead of a schedule.
            if (!completed) {
                sheet.scheduledDate?.let { date ->
                    ExamMetaPill(
                        icon = DarsYarClayIcon.Planner,
                        label = "زمان‌بندی: ${formatScheduledExamDate(date)}",
                        containerColor = scheme.primaryContainer.copy(alpha = 0.42f),
                        contentColor = scheme.onPrimaryContainer,
                    )
                }
            }
            if (completed) {
                Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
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
                            text = "آزمون پایان یافته",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    latestResult?.percentage?.let { percentage ->
                        val percentageText = PersianDigits.toPersianDigits(
                            "${percentage.roundToInt()}٪",
                        )
                        Text(
                            text = "آخرین نتیجه $percentageText",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                // A finished exam can be read back question by question, or taken again with the same key.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    ExamClayIconActionButton(
                        text = "بازبینی",
                        icon = DarsYarClayIcon.Review,
                        primary = true,
                        onClick = onReview,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "darsyar_exam_review_${sheet.id}" },
                    )
                    ExamClayIconActionButton(
                        text = "آزمون دوباره",
                        icon = DarsYarClayIcon.Retake,
                        primary = false,
                        onClick = onRetake,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "darsyar_exam_retake_${sheet.id}" },
                    )
                }
            } else {
                DarsYarActionButton(
                    text = savedExamActionLabel(
                        isActive = isActive,
                        hasAnswers = sheet.answers.isNotEmpty(),
                    ),
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = if (isActive) {
                                "darsyar_exam_resume"
                            } else {
                                "darsyar_exam_start"
                            }
                        },
                )
            }
        }
    }
}

@Composable
private fun EditExamScheduleDialog(
    sheet: ExamSheet,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
) {
    var selectedIsoDate by remember(sheet.id, sheet.scheduledDate) {
        mutableStateOf(sheet.scheduledDate)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            ExamDialogTitle(
                icon = DarsYarClayIcon.Planner,
                title = "زمان‌بندی آزمون",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                Text(
                    text = sheet.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                        ) {
                            Text(
                                text = "تاریخ آزمون",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                            )
                            Text(
                                text = selectedIsoDate?.let(::formatScheduledExamDate) ?: "بدون تاریخ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                DarsYarClayTextButton(
                    text = "انتخاب تاریخ",
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (selectedIsoDate != null && sheet.scheduledDate != null) {
                    DarsYarClayTextButton(
                        text = "حذف تاریخ",
                        onClick = { onSave(null) },
                        modifier = Modifier.fillMaxWidth(),
                        contentColor = scheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیره",
                onClick = { onSave(selectedIsoDate) },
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
    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialIsoDate = selectedIsoDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selected ->
                selectedIsoDate = selected
                showDatePicker = false
            },
        )
    }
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
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            ExamDialogTitle(
                icon = DarsYarClayIcon.Edit,
                title = "تغییر نام پاسخ‌برگ",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    modifier = Modifier.fillMaxWidth(),
                    label = "نام آزمون",
                    singleLine = true,
                )
                Text(
                    text = "نام جدید در نتایج مرتبط نیز هماهنگ می‌شود",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیرهٔ نام",
                onClick = { onSave(normalizedName) },
                enabled = normalizedName.isNotEmpty() && normalizedName != sheet.name,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamHistoryResultCard(
    result: ExamResult,
    onReview: () -> Unit,
    onEditAnswerKey: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val hasScore = result.percentage != null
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
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Exams,
                    size = 44.dp,
                    containerColor = scheme.primaryContainer,
                )
                Text(
                    text = result.examName,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Box(
                    modifier = Modifier
                        .widthIn(min = 64.dp)
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(999.dp),
                            containerColor = if (hasScore) {
                                scheme.primaryContainer
                            } else {
                                scheme.surfaceContainerHigh
                            },
                            depth = DarsYarClayDepth.Raised,
                            elevation = 1.dp,
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = result.percentage
                            ?.let { PersianDigits.toPersianDigits("${it.roundToInt()}٪") }
                            ?: "بدون کلید",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = if (hasScore) {
                            scheme.onPrimaryContainer
                        } else {
                            scheme.onSurfaceVariant
                        },
                        maxLines = 2,
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                ExamMetaPill(
                    icon = DarsYarClayIcon.Planner,
                    label = formatHistoryDate(result.completedAt),
                )
                ExamMetaPill(
                    icon = DarsYarClayIcon.Exams,
                    label = "${PersianDigits.format(result.questionCount)} سؤال",
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                ExamMetaPill(
                    icon = DarsYarClayIcon.Check,
                    label = "درست: ${PersianDigits.format(result.correct)}",
                )
                ExamMetaPill(
                    icon = DarsYarClayIcon.Cross,
                    label = "غلط: ${PersianDigits.format(result.wrong)}",
                )
                ExamMetaPill(
                    icon = DarsYarClayIcon.Minus,
                    label = "بی‌پاسخ: ${PersianDigits.format(result.unanswered)}",
                )
            }
            ExamClayIconActionButton(
                text = "بازبینی پاسخ‌ها",
                icon = DarsYarClayIcon.Review,
                primary = false,
                onClick = onReview,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "darsyar_exam_review_result_${result.id}"
                    },
            )
            // Flutter only offers key entry for results without a score.
            if (!hasScore) {
                ExamClayIconActionButton(
                    text = "ثبت کلید و محاسبه درصد",
                    icon = DarsYarClayIcon.Key,
                    primary = false,
                    onClick = onEditAnswerKey,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ExamHistorySummaryCard(summary: ExamHistorySummary) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = scheme.tertiaryContainer,
                borderColor = scheme.tertiary.copy(alpha = 0.26f),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Progress,
                    size = 44.dp,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.62f),
                    tint = scheme.tertiary,
                    accent = scheme.primary,
                )
                Text(
                    text = "خلاصهٔ عملکرد",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onTertiaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                HistoryMetric(
                    label = "تعداد آزمون",
                    value = summary.attemptCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                HistoryMetric(
                    label = "میانگین درصد",
                    value = summary.averagePercentage
                        ?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) }
                        ?: "—",
                    modifier = Modifier.weight(1f),
                )
                HistoryMetric(
                    label = "بهترین درصد",
                    value = summary.bestPercentage
                        ?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) }
                        ?: "—",
                    modifier = Modifier.weight(1f),
                )
            }
            if (summary.recentTrend.isNotEmpty()) {
                Text(
                    text = "روند ۷ نتیجهٔ قابل محاسبه",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onTertiaryContainer,
                    fontWeight = FontWeight.Bold,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                ) {
                    summary.recentTrend.forEachIndexed { index, value ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.regularContentSpacing,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                modifier = Modifier.widthIn(min = 22.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onTertiaryContainer.copy(alpha = 0.78f),
                            )
                            DarsYarClayProgress(
                                progress = (value / 100.0).coerceIn(0.0, 1.0).toFloat(),
                                modifier = Modifier.weight(1f),
                                height = 12.dp,
                                containerColor = scheme.onTertiaryContainer.copy(alpha = 0.16f),
                                contentColor = scheme.primary,
                            )
                            Text(
                                text = "${value.toInt()}٪",
                                modifier = Modifier.widthIn(min = 46.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onTertiaryContainer,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
            if (summary.scoredAttemptCount < summary.attemptCount) {
                Text(
                    text = "${summary.attemptCount - summary.scoredAttemptCount} نتیجه بدون کلید پاسخ، از میانگین کنار گذاشته شده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onTertiaryContainer.copy(alpha = 0.82f),
                )
            }
        }
    }
}

@Composable
private fun HistoryMetric(
    label: String,
    value: String,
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
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onTertiaryContainer.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AnswerKeyDialog(
    sheet: ExamSheet,
    onDismiss: () -> Unit,
    onSave: (ExamSheet, (Boolean) -> Unit) -> Unit,
) {
    var answerKey by remember(sheet.id) { mutableStateOf(sheet.answerKey) }
    var negativeMarking by remember(sheet.id) { mutableStateOf(sheet.negativeMarking) }
    var isSaving by remember(sheet.id) { mutableStateOf(false) }
    var pasteMessage by remember(sheet.id) { mutableStateOf<String?>(null) }
    var pasteIsError by remember(sheet.id) { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val optionLabels = listOf("الف", "ب", "ج", "د")
    val context = LocalContext.current
    val clipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    }

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_answer_key_dialog"),
        scrollBodyContent = false,
        title = {
            ExamDialogTitle(
                icon = DarsYarClayIcon.Key,
                title = "کلید پاسخ",
                subtitle = sheet.name,
                containerColor = scheme.tertiaryContainer,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                ExamSwitchRow(
                    title = "اعمال نمرهٔ منفی (هر ۳ غلط = ۱ درست)",
                    checked = negativeMarking,
                    onCheckedChange = { negativeMarking = it },
                    enabled = !isSaving,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${PersianDigits.format(answerKey.size)} از " +
                            "${PersianDigits.format(sheet.questionCount)} سؤال دارای کلید پاسخ است.",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    DarsYarClayTextButton(
                        text = "پاک‌کردن همه",
                        onClick = {
                            answerKey = ExamSheetOperations.clearAnswerKey(
                                sheet.copy(answerKey = answerKey),
                            ).answerKey
                            pasteMessage = null
                            pasteIsError = false
                        },
                        enabled = answerKey.isNotEmpty() && !isSaving,
                    )
                }
                DarsYarClayProgress(
                    progress = answerKey.size.toFloat() / sheet.questionCount.coerceAtLeast(1),
                    height = 10.dp,
                    containerColor = scheme.surfaceContainerHigh,
                    contentColor = scheme.primary,
                )
                ExamClayIconActionButton(
                    text = "چسباندن کلید",
                    icon = DarsYarClayIcon.Key,
                    primary = false,
                    onClick = {
                        val pastedText = runCatching {
                            clipboard?.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                .orEmpty()
                        }.getOrDefault("")
                        if (pastedText.isBlank()) {
                            pasteIsError = true
                            pasteMessage = "کلیپ‌بورد خالی است؛ ابتدا کلید را کپی کن."
                        } else {
                            val parsed = AnswerKeyPasteParser.parse(
                                raw = pastedText,
                                questionCount = sheet.questionCount,
                            )
                            if (!parsed.hasAnswers) {
                                pasteIsError = true
                                pasteMessage = "کلید معتبری پیدا نشد؛ نمونه: ۱-الف ۲-ب ۳-ج"
                            } else {
                                answerKey = ExamSheetOperations.replaceAnswerKey(
                                    sheet.copy(answerKey = answerKey),
                                    answerKey + parsed.answers,
                                ).answerKey
                                pasteIsError = false
                                pasteMessage = buildString {
                                    append(
                                        "${PersianDigits.format(parsed.answers.size)} سؤال از کلید پر شد",
                                    )
                                    if (parsed.ignoredEntries > 0) {
                                        append(
                                            "؛ ${PersianDigits.format(parsed.ignoredEntries)} " +
                                                "مورد نامعتبر نادیده گرفته شد.",
                                        )
                                    } else {
                                        append(".")
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_answer_key_paste" },
                )
                pasteMessage?.let { message ->
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = DarsYarTokens.controlCornerRadius,
                        containerColor = if (pasteIsError) {
                            scheme.errorContainer
                        } else {
                            scheme.primaryContainer.copy(alpha = 0.36f)
                        },
                        depth = DarsYarClayDepth.Raised,
                        elevation = DarsYarTokens.clayControlElevation,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.smallContentSpacing,
                            ),
                        ) {
                            DarsYarClayIconWell(
                                icon = if (pasteIsError) {
                                    DarsYarClayIcon.Cross
                                } else {
                                    DarsYarClayIcon.Check
                                },
                                size = 34.dp,
                                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                                tint = if (pasteIsError) scheme.error else scheme.primary,
                                accent = if (pasteIsError) scheme.error else scheme.secondary,
                            )
                            Text(
                                text = message,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = if (pasteIsError) {
                                    scheme.onErrorContainer
                                } else {
                                    scheme.onSurface
                                },
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                ) {
                    items(sheet.questionCount) { index ->
                        val question = index + 1
                        // Every question is a dense clay row whose الف/ب/ج/د
                        // chips toggle: tapping the selected chip clears it.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .darsYarClaySurface(
                                    shape = RoundedCornerShape(14.dp),
                                    containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.42f),
                                    borderColor = scheme.outlineVariant.copy(alpha = 0.34f),
                                    depth = DarsYarClayDepth.Flat,
                                    elevation = 0.dp,
                                )
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        ) {
                            Text(
                                text = "سؤال ${PersianDigits.format(question)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                            )
                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                (0..3).forEach { option ->
                                    val selected = answerKey[question] == option
                                    ExamCompactChoiceChip(
                                        label = optionLabels[option],
                                        selected = selected,
                                        onClick = {
                                            answerKey = ExamSheetOperations.setAnswerKeyOption(
                                                sheet.copy(answerKey = answerKey),
                                                question,
                                                if (selected) null else option,
                                            ).answerKey
                                            pasteMessage = null
                                            pasteIsError = false
                                        },
                                        enabled = !isSaving,
                                        semanticLabel = "سؤال ${PersianDigits.format(question)}، " +
                                            "گزینه ${optionLabels[option]}",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ذخیره…" else "ذخیرهٔ کلید",
                onClick = {
                    if (!isSaving) {
                        isSaving = true
                        onSave(sheet.copy(answerKey = answerKey, negativeMarking = negativeMarking)) {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                enabled = !isSaving,
                contentColor = scheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun ExamPercentageCalculatorCard() {
    var correct by remember { mutableStateOf(PersianDigits.format(0)) }
    var wrong by remember { mutableStateOf(PersianDigits.format(0)) }
    var unanswered by remember { mutableStateOf(PersianDigits.format(0)) }

    fun parseCount(value: String): Int = PersianDigits.toLatinDigits(value).toIntOrNull() ?: 0

    fun sanitize(value: String): String = PersianDigits.toPersianDigits(
        PersianDigits.toLatinDigits(value).filter(Char::isDigit).take(3),
    )

    val correctCount = parseCount(correct)
    val wrongCount = parseCount(wrong)
    val unansweredCount = parseCount(unanswered)
    val result = ExamPercentageCalculator.calculate(correctCount, wrongCount, unansweredCount)
    val valid = result.withoutPenalty != null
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
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Calculator,
                    size = 42.dp,
                    containerColor = scheme.tertiaryContainer,
                )
                Text(
                    text = "ماشین‌حساب درصد آزمون",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = "تعداد پاسخ‌های درست، غلط و بی‌پاسخ را وارد کن؛ مجموع باید حداکثر ۲۰۰ باشد.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 320.dp || fontScale >= 1.5f
                if (stacked) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        PercentageCountField(
                            label = "درست",
                            value = correct,
                            onValueChange = { correct = sanitize(it) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        PercentageCountField(
                            label = "غلط",
                            value = wrong,
                            onValueChange = { wrong = sanitize(it) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        PercentageCountField(
                            label = "بی‌پاسخ",
                            value = unanswered,
                            onValueChange = { unanswered = sanitize(it) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        PercentageCountField(
                            label = "درست",
                            value = correct,
                            onValueChange = { correct = sanitize(it) },
                            modifier = Modifier.weight(1f),
                        )
                        PercentageCountField(
                            label = "غلط",
                            value = wrong,
                            onValueChange = { wrong = sanitize(it) },
                            modifier = Modifier.weight(1f),
                        )
                        PercentageCountField(
                            label = "بی‌پاسخ",
                            value = unanswered,
                            onValueChange = { unanswered = sanitize(it) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            if (!valid) {
                Text(
                    text = "برای محاسبه، تعدادها را طوری وارد کن که مجموع بین ۱ تا ۲۰۰ باشد.",
                    color = scheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                )
            }
            PercentageResultRow(
                label = "بدون نمره منفی",
                value = result.withoutPenalty
                    ?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) }
                    ?: "—",
                icon = DarsYarClayIcon.Check,
            )
            PercentageResultRow(
                label = "با نمره منفی (هر ۳ غلط = ۱ درست)",
                value = result.withPenalty
                    ?.let { PersianDigits.toPersianDigits("%.1f٪".format(it)) }
                    ?: "—",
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
    DarsYarClayTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
}

@Composable
private fun PercentageResultRow(label: String, value: String, icon: DarsYarClayIcon) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = DarsYarTokens.controlCornerRadius,
        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
        depth = DarsYarClayDepth.Recessed,
        elevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = icon,
                size = 36.dp,
                containerColor = if (icon == DarsYarClayIcon.Check) {
                    scheme.secondaryContainer
                } else {
                    scheme.tertiaryContainer
                },
            )
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.primary,
                textAlign = TextAlign.End,
            )
        }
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

internal fun savedExamActionLabel(isActive: Boolean, hasAnswers: Boolean): String = when {
    isActive -> "بازگشت به آزمون"
    hasAnswers -> "ادامه آزمون"
    else -> "شروع آزمون"
}
