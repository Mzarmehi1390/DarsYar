package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.exams.domain.ExamSheetOperations
import com.mzarmehi1390.darsyar.features.exams.domain.ExamTakingState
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
            .padding(
                start = DarsYarTokens.pageHorizontalPadding,
                top = DarsYarTokens.pageVerticalPadding,
                end = DarsYarTokens.pageHorizontalPadding,
            ),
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
                        marked = if (currentQuestion in marked) {
                            marked - currentQuestion
                        } else {
                            marked + currentQuestion
                        }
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
            title = {
                ExamDialogTitle(
                    icon = DarsYarClayIcon.Flag,
                    title = "پایان آزمون؟",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
            },
            text = {
                Text(
                    "${PersianDigits.format(answeredCount)} پاسخ داده شده و ${PersianDigits.format(unansweredCount)} سؤال بی‌پاسخ باقی مانده است. پس از ثبت، نتیجه در تاریخچه ذخیره می‌شود.",
                )
            },
            confirmButton = {
                DarsYarActionButton(
                    text = "پایان و ثبت نتیجه",
                    onClick = {
                        showFinishConfirmation = false
                        onFinish(updatedSheet)
                    },
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "ادامه آزمون",
                    onClick = {
                        showFinishConfirmation = false
                        onCancelFinish()
                    },
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
    val scheme = MaterialTheme.colorScheme
    val totalSeconds = takingState.remainingSeconds.coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val urgent = totalSeconds <= 60
    val answeredProgress = answeredCount.toFloat() / sheet.questionCount.coerceAtLeast(1)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(28.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.tertiary.copy(alpha = 0.22f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                DarsYarIconButton(description = "بازگشت به پاسخ‌برگ", onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = sheet.name,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                )
                DarsYarIconButton(
                    description = "فهرست سؤال‌ها",
                    onClick = onToggleQuestionNavigator,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Tasks,
                        contentDescription = null,
                        size = 24.dp,
                        tint = if (showQuestionNavigator) scheme.primary else scheme.onSurfaceVariant,
                    )
                }
                DarsYarIconButton(
                    description = if (takingState.isTaking) "توقف موقت آزمون" else "ادامه آزمون",
                    onClick = onToggleTimer,
                ) {
                    Icon(
                        imageVector = if (takingState.isTaking) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = null,
                        tint = scheme.primary,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(999.dp),
                            containerColor = if (urgent) {
                                scheme.errorContainer
                            } else {
                                scheme.surfaceContainerLowest.copy(alpha = 0.72f)
                            },
                            depth = DarsYarClayDepth.Recessed,
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.FocusTimer,
                        contentDescription = null,
                        size = 22.dp,
                        tint = if (urgent) scheme.error else scheme.primary,
                    )
                    Text(
                        text = "%02d:%02d".format(minutes, seconds),
                        modifier = Modifier.semantics { contentDescription = "darsyar_exam_timer" },
                        color = if (urgent) scheme.error else scheme.primary,
                        // Tabular figures keep one width while the seconds change.
                        style = TextStyle(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
            DarsYarClayProgress(
                progress = answeredProgress,
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = "پیشرفت پاسخ‌گویی: " +
                        "${PersianDigits.format(answeredCount)} از " +
                        "${PersianDigits.format(sheet.questionCount)} سؤال"
                },
                height = 12.dp,
                containerColor = scheme.surfaceContainerHigh,
                contentColor = scheme.primary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "پاسخ داده‌شده: ${PersianDigits.format(answeredCount)} از ${PersianDigits.format(sheet.questionCount)}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Text(
                    text = "سؤال ${PersianDigits.format(currentQuestion)} از ${PersianDigits.format(sheet.questionCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                )
            }
        }
    }
}

/**
 * The review-marker palette, shared by the question navigator and the workspace
 * so a marked question reads the same in both places.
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
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val (markerBackground, markerForeground) = examMarkerColors()
    DarsYarSurface(
        modifier = modifier,
        cornerRadius = 22.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 8.dp,
                top = 8.dp,
                end = 8.dp,
                bottom = darsYarPageBottomClearance(),
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(sheet.questionCount) { index ->
                val number = index + 1
                val isCurrent = number == currentQuestion
                val isMarked = number in sheet.marked
                val isAnswered = number in sheet.answers
                val targetBackground = when {
                    isMarked -> markerBackground
                    isCurrent -> scheme.primary.copy(alpha = if (dark) 0.22f else 0.13f)
                    isAnswered -> scheme.surfaceContainerHigh
                    else -> scheme.surfaceContainerLowest
                }
                val background by animateColorAsState(
                    targetValue = targetBackground,
                    animationSpec = if (animationsEnabled) {
                        DarsYarMotion.selectionSpec()
                    } else {
                        snap()
                    },
                    label = "exam-navigator-color",
                )
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .darsYarPressFeedback(interactionSource, pressedScale = 0.97f)
                        .darsYarSurfaceBackground(
                            shape = RoundedCornerShape(14.dp),
                            containerColor = background,
                            borderColor = if (isCurrent) {
                                scheme.primary.copy(alpha = 0.34f)
                            } else {
                                scheme.outlineVariant.copy(alpha = 0.24f)
                            },
                            depth = if (isCurrent || isMarked) {
                                DarsYarClayDepth.Raised
                            } else {
                                DarsYarClayDepth.Flat
                            },
                            elevation = if (isCurrent || isMarked) 1.dp else 0.dp,
                            interactionSource = interactionSource,
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = { onQuestionSelected(number) },
                        )
                        .padding(horizontal = 8.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "سؤال ${PersianDigits.format(number)}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent || isMarked) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        color = if (isMarked) markerForeground else scheme.onSurface,
                        maxLines = 2,
                    )
                    if (isMarked) {
                        DarsYarClayIcon(
                            icon = DarsYarClayIcon.Flag,
                            contentDescription = "علامت‌دار",
                            size = 18.dp,
                        )
                    } else if (isAnswered) {
                        DarsYarClayIcon(
                            icon = DarsYarClayIcon.Check,
                            contentDescription = "پاسخ‌داده‌شده",
                            size = 17.dp,
                        )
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
    onAnswerSelected: (Int) -> Unit,
    onToggleMarked: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    isSavingResult: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val selectedAnswer = sheet.answers[currentQuestion]
    val isMarked = currentQuestion in sheet.marked
    val (markerBackground, markerForeground) = examMarkerColors()

    LazyColumn(
        modifier = modifier.testTag("darsyar_exam_taking_workspace"),
        contentPadding = PaddingValues(
            start = 2.dp,
            top = 8.dp,
            end = 2.dp,
            bottom = darsYarPageBottomClearance(),
        ),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        item {
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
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
                        horizontalArrangement = Arrangement.spacedBy(
                            DarsYarTokens.compactContentSpacing,
                        ),
                    ) {
                        DarsYarClayIconWell(
                            icon = DarsYarClayIcon.Exams,
                            size = DarsYarTokens.headerIconWellSize,
                            containerColor = scheme.tertiaryContainer,
                        )
                        Text(
                            text = "سؤال ${PersianDigits.format(currentQuestion)}",
                            modifier = Modifier.weight(1f),
                            style = TextStyle(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isMarked) {
                            DarsYarClayIcon(
                                icon = DarsYarClayIcon.Flag,
                                contentDescription = "علامت مرور",
                                size = 24.dp,
                            )
                        }
                    }
                    Text(
                        text = "گزینه پاسخ را انتخاب کن؛ برای برداشتن انتخاب، دوباره بزن",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        (0..3).forEach { option ->
                            DarsYarClayChip(
                                label = "گزینه ${PersianDigits.format(option + 1)}",
                                selected = selectedAnswer == option,
                                onClick = { onAnswerSelected(option) },
                                enabled = !isSavingResult,
                                semanticLabel = "سؤال ${PersianDigits.format(currentQuestion)}، " +
                                    "گزینه ${PersianDigits.format(option + 1)}" +
                                    if (selectedAnswer == option) {
                                        "، انتخاب‌شده؛ برای برداشتن دوباره بزن"
                                    } else {
                                        ""
                                    },
                            )
                        }
                    }
                    ExamClayIconActionButton(
                        text = if (isMarked) "حذف علامت مرور" else "علامت برای مرور",
                        icon = DarsYarClayIcon.Flag,
                        primary = false,
                        enabled = !isSavingResult,
                        containerColor = if (isMarked) {
                            markerBackground
                        } else {
                            scheme.surfaceContainerHigh
                        },
                        contentColor = if (isMarked) markerForeground else scheme.onSurfaceVariant,
                        onClick = onToggleMarked,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item {
            // Stack the previous/next pair once the question pane is too narrow.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 340.dp
                if (stacked) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(
                            DarsYarTokens.compactContentSpacing,
                        ),
                    ) {
                        DarsYarActionButton(
                            text = "قبلی",
                            onClick = onPrevious,
                            enabled = currentQuestion > 1 && !isSavingResult,
                            primary = false,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        DarsYarActionButton(
                            text = if (currentQuestion == sheet.questionCount) {
                                "پایان آزمون"
                            } else {
                                "بعدی"
                            },
                            onClick = onNext,
                            enabled = !isSavingResult,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            DarsYarTokens.compactContentSpacing,
                        ),
                    ) {
                        DarsYarActionButton(
                            text = "قبلی",
                            onClick = onPrevious,
                            enabled = currentQuestion > 1 && !isSavingResult,
                            primary = false,
                            modifier = Modifier.weight(1f),
                        )
                        DarsYarActionButton(
                            text = if (currentQuestion == sheet.questionCount) {
                                "پایان آزمون"
                            } else {
                                "بعدی"
                            },
                            onClick = onNext,
                            enabled = !isSavingResult,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        item {
            DarsYarClayTextButton(
                text = "ثبت پایان آزمون",
                onClick = onFinish,
                enabled = !isSavingResult,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (isSavingResult) {
            item {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.controlCornerRadius,
                    containerColor = scheme.surfaceContainerLow,
                    depth = DarsYarClayDepth.Flat,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "در حال ثبت نتیجه…",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
