package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.features.exams.domain.ExamTakingState
import com.mzarmehi1390.darsyar.features.exams.domain.ExamSheetOperations
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet

@Composable
internal fun ExamTakingScreen(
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
    modifier: Modifier = Modifier,
) {
    var currentQuestion by remember(sheet.id) { mutableIntStateOf(takingState.currentQuestionNumber) }
    var answers by remember(sheet.id) { mutableStateOf(sheet.answers) }
    var marked by remember(sheet.id) { mutableStateOf(sheet.marked) }
    var showQuestionNavigator by remember(sheet.id) { mutableStateOf(false) }
    var showFinishConfirmation by remember { mutableStateOf(false) }

    val updatedSheet = sheet.copy(answers = answers, marked = marked)
    val answeredCount = answers.size
    val unansweredCount = (sheet.questionCount - answeredCount).coerceAtLeast(0)

    LaunchedEffect(takingState.currentQuestionNumber) {
        currentQuestion = takingState.currentQuestionNumber.coerceIn(1, sheet.questionCount)
    }
    LaunchedEffect(takingState.isFinishing, takingState.remainingSeconds) {
        if (takingState.isFinishing && takingState.remainingSeconds > 0) {
            showFinishConfirmation = true
        } else if (takingState.remainingSeconds == 0) {
            showFinishConfirmation = false
        }
    }

    fun selectQuestion(number: Int) {
        val selected = number.coerceIn(1, sheet.questionCount)
        currentQuestion = selected
        onQuestionSelected(selected)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, top = 8.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        ExamTakingHeader(
            sheet = sheet,
            currentQuestion = currentQuestion,
            answeredCount = answeredCount,
            takingState = takingState,
            showQuestionNavigator = showQuestionNavigator,
            onBack = onDismiss,
            onToggleQuestionNavigator = { showQuestionNavigator = !showQuestionNavigator },
            onToggleTimer = if (takingState.isTaking) onPause else onResume,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val navigatorWidth = (maxWidth * 0.34f).coerceIn(112.dp, 190.dp)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                if (showQuestionNavigator) {
                    QuestionNavigator(
                        sheet = updatedSheet,
                        currentQuestion = currentQuestion,
                        onQuestionSelected = ::selectQuestion,
                        modifier = Modifier
                            .width(navigatorWidth)
                            .fillMaxHeight(),
                    )
                }
                QuestionWorkspace(
                    sheet = updatedSheet,
                    currentQuestion = currentQuestion,
                    onQuestionSelected = ::selectQuestion,
                    onAnswerSelected = { option ->
                        val updated = ExamSheetOperations.toggleAnswer(
                            updatedSheet,
                            question = currentQuestion,
                            answer = option,
                        )
                        answers = updated.answers
                        marked = updated.marked
                        onDraftChanged(updated)
                    },
                    onToggleMarked = {
                        marked = if (currentQuestion in marked) marked - currentQuestion else marked + currentQuestion
                        onDraftChanged(sheet.copy(answers = answers, marked = marked))
                    },
                    onPrevious = { if (currentQuestion > 1) selectQuestion(currentQuestion - 1) },
                    onNext = {
                        if (currentQuestion < sheet.questionCount) {
                            selectQuestion(currentQuestion + 1)
                        } else if (onBeginFinish()) {
                            showFinishConfirmation = true
                        }
                    },
                    onFinish = {
                        if (onBeginFinish()) showFinishConfirmation = true
                    },
                    isSavingResult = takingState.isSavingResult,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }

    if (showFinishConfirmation) {
        DarsYarAlertDialog(
            onDismissRequest = {
                showFinishConfirmation = false
                onCancelFinish()
            },
            title = { Text("پایان آزمون؟") },
            text = {
                Text(
                    "${PersianDigits.format(answeredCount)} پاسخ داده شده و ${PersianDigits.format(unansweredCount)} سؤال بی‌پاسخ باقی مانده است. پس از ثبت، نتیجه در تاریخچه ذخیره می‌شود.",
                )
            },
            confirmButton = {
                Button(onClick = {
                    showFinishConfirmation = false
                    onFinish(updatedSheet)
                }) { Text("پایان و ثبت نتیجه") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFinishConfirmation = false
                    onCancelFinish()
                }) { Text("ادامه آزمون") }
            },
        )
    }
}

@Composable
private fun ExamTakingHeader(
    sheet: ExamSheet,
    currentQuestion: Int,
    answeredCount: Int,
    takingState: ExamTakingState,
    showQuestionNavigator: Boolean,
    onBack: () -> Unit,
    onToggleQuestionNavigator: () -> Unit,
    onToggleTimer: () -> Unit,
) {
    val totalSeconds = takingState.remainingSeconds.coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DarsYarIconButton(description = "بازگشت به پاسخ‌برگ", onClick = onBack) {
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                }
                Text(
                    text = sheet.name,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                    maxLines = 1,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Text(
                        text = "%02d:%02d".format(minutes, seconds),
                        modifier = Modifier.semantics { contentDescription = "darsyar_exam_timer" },
                        color = if (totalSeconds <= 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        // Flutter's badge uses tabular figures, so the clock
                        // keeps one width while the seconds change.
                        style = TextStyle(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarIconButton(
                    description = "فهرست سؤال‌ها",
                    onClick = onToggleQuestionNavigator,
                ) {
                    Icon(
                        Icons.Rounded.FormatListNumbered,
                        contentDescription = null,
                        tint = if (showQuestionNavigator) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(6.dp))
                DarsYarIconButton(
                    description = if (takingState.isTaking) "توقف موقت آزمون" else "ادامه آزمون",
                    onClick = onToggleTimer,
                ) {
                    Icon(
                        if (takingState.isTaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { answeredCount.toFloat() / sheet.questionCount.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = "پیشرفت پاسخ‌گویی: ${PersianDigits.format(answeredCount)} از ${PersianDigits.format(sheet.questionCount)} سؤال"
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "پاسخ داده‌شده: ${PersianDigits.format(answeredCount)} از ${PersianDigits.format(sheet.questionCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "سؤال ${PersianDigits.format(currentQuestion)} از ${PersianDigits.format(sheet.questionCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * The review-marker palette, shared by the question navigator and the workspace
 * so a marked question reads the same in both places. Theme-driven (the blue
 * container pair) so it stays consistent with the brand palette in both modes.
 */
@Composable
private fun examMarkerColors(): Pair<Color, Color> =
    MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer

@Composable
private fun QuestionNavigator(
    sheet: ExamSheet,
    currentQuestion: Int,
    onQuestionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val (markerBackground, markerForeground) = examMarkerColors()
    DarsYarSurface(
        modifier = modifier,
        cornerRadius = 18.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp, 8.dp, 8.dp, darsYarPageBottomClearance()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(sheet.questionCount) { index ->
                val number = index + 1
                val isCurrent = number == currentQuestion
                val isMarked = number in sheet.marked
                val isAnswered = number in sheet.answers
                val background = when {
                    isMarked -> markerBackground
                    isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.22f else 0.13f)
                    isAnswered -> MaterialTheme.colorScheme.surfaceContainerHighest
                    else -> MaterialTheme.colorScheme.surface
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(background)
                        .clickable { onQuestionSelected(number) }
                        .padding(horizontal = 8.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "سؤال ${PersianDigits.format(number)}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent || isMarked) FontWeight.Bold else FontWeight.Normal,
                        color = if (isMarked) markerForeground else MaterialTheme.colorScheme.onSurface,
                    )
                    if (isMarked) {
                        Icon(Icons.Rounded.Flag, contentDescription = "علامت‌دار", modifier = Modifier.size(15.dp), tint = markerForeground)
                    } else if (isAnswered) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ‌داده‌شده", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionWorkspace(
    sheet: ExamSheet,
    currentQuestion: Int,
    onQuestionSelected: (Int) -> Unit,
    onAnswerSelected: (Int) -> Unit,
    onToggleMarked: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    isSavingResult: Boolean,
    modifier: Modifier = Modifier,
) {
    val selectedAnswer = sheet.answers[currentQuestion]
    val isMarked = currentQuestion in sheet.marked
    val (_, markerForeground) = examMarkerColors()
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LazyColumn(
        modifier = modifier.testTag("darsyar_exam_taking_workspace"),
        contentPadding = PaddingValues(start = 2.dp, top = 8.dp, end = 2.dp, bottom = darsYarPageBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        item {
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Flutter puts a 38dp tinted icon well beside the title.
                        Box(
                            modifier = Modifier
                                .size(DarsYarTokens.headerIconWellSize)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = if (dark) 0.22f else 0.12f,
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "سؤال ${PersianDigits.format(currentQuestion)}",
                            modifier = Modifier.weight(1f),
                            style = TextStyle(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        if (isMarked) {
                            Icon(Icons.Rounded.Flag, contentDescription = "علامت مرور", tint = markerForeground)
                        }
                    }
                    Text("گزینه پاسخ را انتخاب کن؛ برای برداشتن انتخاب، دوباره بزن", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val (markerBackground, markerText) = examMarkerColors()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        (0..3).forEach { option ->
                            // Flutter's DarsYarGlassChoiceChip takes the review
                            // marker palette when selected, not the primary tint.
                            FilterChip(
                                selected = selectedAnswer == option,
                                onClick = { onAnswerSelected(option) },
                                label = {
                                    Text(
                                        "گزینه ${PersianDigits.format(option + 1)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                enabled = !isSavingResult,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.48f),
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = markerBackground,
                                    selectedLabelColor = markerText,
                                ),
                                modifier = Modifier.semantics {
                                    contentDescription = "سؤال ${PersianDigits.format(currentQuestion)}، گزینه ${PersianDigits.format(option + 1)}${if (selectedAnswer == option) "، انتخاب‌شده؛ برای برداشتن دوباره بزن" else ""}"
                                },
                            )
                        }
                    }
                    TextButton(onClick = onToggleMarked, enabled = !isSavingResult) {
                        Icon(
                            imageVector = if (isMarked) Icons.Rounded.Flag else Icons.Rounded.OutlinedFlag,
                            contentDescription = null,
                            tint = if (isMarked) markerForeground else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMarked) "حذف علامت مرور" else "علامت برای مرور")
                    }
                }
            }
        }
        item {
            // Flutter stacks the previous/next pair once the question pane is
            // too narrow for two side-by-side buttons.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 340.dp
                if (stacked) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        FilledTonalButton(
                            onClick = onPrevious,
                            enabled = currentQuestion > 1 && !isSavingResult,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("قبلی") }
                        Button(
                            onClick = onNext,
                            enabled = !isSavingResult,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(if (currentQuestion == sheet.questionCount) "پایان آزمون" else "بعدی") }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        FilledTonalButton(
                            onClick = onPrevious,
                            enabled = currentQuestion > 1 && !isSavingResult,
                            modifier = Modifier.weight(1f),
                        ) { Text("قبلی") }
                        Button(
                            onClick = onNext,
                            enabled = !isSavingResult,
                            modifier = Modifier.weight(1f),
                        ) { Text(if (currentQuestion == sheet.questionCount) "پایان آزمون" else "بعدی") }
                    }
                }
            }
        }
        item {
            // Flutter centers the transparent finish button.
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(
                    onClick = onFinish,
                    enabled = !isSavingResult,
                ) { Text("ثبت پایان آزمون") }
            }
        }
        if (isSavingResult) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("در حال ثبت نتیجه…")
                }
            }
        }
    }
}
