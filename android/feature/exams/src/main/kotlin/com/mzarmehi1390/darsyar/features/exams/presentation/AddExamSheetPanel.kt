package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.JalaliDatePickerDialog
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.exams.domain.ExamDurationOperations
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Inline «مشخصات آزمون» clay studio for a new answer sheet: name, question
 * count, duration, optional pre-entered key, negative marking, date and the
 * create action. Every field, validation rule and saved value stays unchanged.
 */
@Composable
internal fun AddExamSheetPanel(
    onSave: (
        name: String,
        questionCount: Int,
        durationSeconds: Int,
        negativeMarking: Boolean,
        scheduledDate: String?,
        answerKey: Map<Int, Int>,
    ) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf(PersianDigits.format(20)) }
    var durationSeconds by rememberSaveable { mutableStateOf(30 * 60) }
    var negativeMarking by rememberSaveable { mutableStateOf(false) }
    var draftAnswerKey by remember { mutableStateOf(emptyMap<Int, Int>()) }
    var selectedDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showDurationDialog by remember { mutableStateOf(false) }
    var showAnswerKeyEditor by remember { mutableStateOf(false) }

    val parsedCount = PersianDigits.toLatinDigits(count).toIntOrNull()
    val canSave = name.isNotBlank() &&
        parsedCount != null && parsedCount in 1..MAX_QUESTION_COUNT &&
        durationSeconds in 1..MAX_DURATION_SECONDS

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "darsyar_exam_creation_form" }
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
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
                    icon = DarsYarClayIcon.Exams,
                    size = 44.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
                Text(
                    text = "مشخصات آزمون",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                )
            }
            DarsYarClayTextField(
                value = name,
                onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                label = "نام آزمون",
                placeholder = "مثلاً آزمون فصل اول ریاضی",
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_exam_name" },
                singleLine = true,
            )
            DarsYarClayTextField(
                value = count,
                onValueChange = {
                    count = PersianDigits.toPersianDigits(
                        PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(3),
                    )
                },
                label = "تعداد سؤال (۱ تا ۲۰۰)",
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_exam_question_count" },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            // Duration card: a recessed timer slab with a big tabular read-out
            // and one clay «تغییر زمان» action.
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.68f),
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
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        DarsYarClayIconWell(
                            icon = DarsYarClayIcon.FocusTimer,
                            size = 44.dp,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "مدت آزمون",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatExamClock(durationSeconds),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                    DarsYarActionButton(
                        text = "تغییر زمان",
                        onClick = { showDurationDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "darsyar_exam_change_duration" },
                    )
                }
            }
            // Optional pre-entry answer key.
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Raised,
                elevation = DarsYarTokens.clayControlElevation,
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
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                    ) {
                        DarsYarClayIconWell(
                            icon = DarsYarClayIcon.Key,
                            size = 38.dp,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                        ) {
                            Text(
                                text = "کلید پاسخ اختیاری",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (draftAnswerKey.isEmpty()) {
                                    "هنوز کلیدی ثبت نشده"
                                } else {
                                    "کلید ${PersianDigits.format(draftAnswerKey.size)} سؤال وارد شده"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    ExamClayIconActionButton(
                        text = "ورود کلید",
                        icon = DarsYarClayIcon.Key,
                        primary = false,
                        onClick = { showAnswerKeyEditor = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "darsyar_exam_answer_key_entry" },
                    )
                }
            }
            // Negative marking is a tactile labelled switch row, not a bare checkbox.
            ExamSwitchRow(
                title = "محاسبه با نمره منفی",
                subtitle = "هر سه پاسخ غلط، معادل یک پاسخ درست کسر می‌شود.",
                checked = negativeMarking,
                onCheckedChange = { negativeMarking = it },
                semanticDescription = "darsyar_exam_negative_marking",
            )
            // Optional exam date, kept from previous native builds.
            ExamClayIconActionButton(
                text = selectedDateMillis?.let { millis ->
                    "تاریخ آزمون: ${formatScheduledExamDate(millisToIsoDate(millis))}"
                } ?: "افزودن تاریخ آزمون (اختیاری)",
                icon = DarsYarClayIcon.Planner,
                primary = false,
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
            if (selectedDateMillis != null) {
                DarsYarClayTextButton(
                    text = "حذف تاریخ",
                    onClick = { selectedDateMillis = null },
                    modifier = Modifier.fillMaxWidth(),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DarsYarActionButton(
                text = "ساخت پاسخ‌برگ و شروع آزمون",
                onClick = {
                    val scheduledDate = selectedDateMillis?.let { millis ->
                        millisToIsoDate(millis)
                    }
                    onSave(
                        name,
                        parsedCount ?: 0,
                        durationSeconds,
                        negativeMarking,
                        scheduledDate,
                        draftAnswerKey,
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "darsyar_exam_save"
                        role = Role.Button
                    },
            )
            Text(
                text = "ثبت کلید پاسخ اختیاری است و می‌توانی بعد از آزمون آن را وارد کنی.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialIsoDate = selectedDateMillis?.let(::millisToIsoDate),
            onDismiss = { showDatePicker = false },
            onDateSelected = { isoDate ->
                selectedDateMillis = isoDateToMillis(isoDate)
                showDatePicker = false
            },
        )
    }

    if (showDurationDialog) {
        ExamDurationDialog(
            initialSeconds = durationSeconds,
            onDismiss = { showDurationDialog = false },
            onConfirm = {
                durationSeconds = it
                showDurationDialog = false
            },
        )
    }

    if (showAnswerKeyEditor) {
        AnswerKeyDialog(
            sheet = ExamSheet(
                id = "draft-answer-key",
                name = name.ifBlank { "آزمون" },
                questionCount = (parsedCount ?: 20).coerceIn(1, MAX_QUESTION_COUNT),
                durationSeconds = durationSeconds,
                negativeMarking = negativeMarking,
                answerKey = draftAnswerKey,
            ),
            onDismiss = { showAnswerKeyEditor = false },
            onSave = { updated, onComplete ->
                draftAnswerKey = updated.answerKey
                onComplete(true)
                showAnswerKeyEditor = false
            },
        )
    }
}

private fun millisToIsoDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

private fun isoDateToMillis(value: String): Long? = runCatching {
    LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}.getOrNull()

/** Hours:minutes:seconds read-out with padded two-digit fields. */
private fun formatExamClock(durationSeconds: Int): String {
    val hours = durationSeconds / 3600
    val minutes = (durationSeconds % 3600) / 60
    val seconds = durationSeconds % 60
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

/** Clay h/m/s editor with preset chips, preserving the original bounds. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamDurationDialog(
    initialSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var hours by rememberSaveable { mutableStateOf(PersianDigits.format(initialSeconds / 3600)) }
    var minutes by rememberSaveable { mutableStateOf(PersianDigits.format((initialSeconds % 3600) / 60)) }
    var seconds by rememberSaveable { mutableStateOf(PersianDigits.format(initialSeconds % 60)) }
    val parsedDuration = ExamDurationOperations.toSeconds(
        PersianDigits.toLatinDigits(hours).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(minutes).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(seconds).toIntOrNull() ?: -1,
    )
    val fontScale = LocalDensity.current.fontScale
    val validDuration = parsedDuration != null && parsedDuration in 1..MAX_DURATION_SECONDS

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            ExamDialogTitle(
                icon = DarsYarClayIcon.FocusTimer,
                title = "مدت آزمون",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val stacked = maxWidth < 280.dp || fontScale >= 1.5f
                    if (stacked) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.compactContentSpacing,
                            ),
                        ) {
                            ExamDurationField(
                                label = "ساعت",
                                description = "darsyar_exam_duration_hours",
                                value = hours,
                                onValueChange = { hours = it },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            ExamDurationField(
                                label = "دقیقه",
                                description = "darsyar_exam_duration_minutes",
                                value = minutes,
                                onValueChange = { minutes = it },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            ExamDurationField(
                                label = "ثانیه",
                                description = "darsyar_exam_duration_seconds",
                                value = seconds,
                                onValueChange = { seconds = it },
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
                            ExamDurationField(
                                label = "ساعت",
                                description = "darsyar_exam_duration_hours",
                                value = hours,
                                onValueChange = { hours = it },
                                modifier = Modifier.weight(1f),
                            )
                            ExamDurationField(
                                label = "دقیقه",
                                description = "darsyar_exam_duration_minutes",
                                value = minutes,
                                onValueChange = { minutes = it },
                                modifier = Modifier.weight(1f),
                            )
                            ExamDurationField(
                                label = "ثانیه",
                                description = "darsyar_exam_duration_seconds",
                                value = seconds,
                                onValueChange = { seconds = it },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    listOf(15, 30, 45, 60, 90, 120).forEach { preset ->
                        DarsYarClayChip(
                            label = PersianDigits.format(preset),
                            selected = parsedDuration == preset * 60,
                            onClick = {
                                hours = PersianDigits.format(preset / 60)
                                minutes = PersianDigits.format(preset % 60)
                                seconds = PersianDigits.format(0)
                            },
                        )
                    }
                }
                Text(
                    text = "زمان باید بین ۱ ثانیه تا ۲۴ ساعت باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "تأیید",
                onClick = { parsedDuration?.let(onConfirm) },
                enabled = validDuration,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(text = "انصراف", onClick = onDismiss)
        },
    )
}

@Composable
private fun ExamDurationField(
    label: String,
    description: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DarsYarClayTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(
                PersianDigits.toPersianDigits(
                    PersianDigits.toLatinDigits(raw).filter(Char::isDigit).take(2),
                ),
            )
        },
        label = label,
        modifier = modifier.semantics { contentDescription = description },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
}

private const val MAX_NAME_LENGTH = 60
private const val MAX_QUESTION_COUNT = 200
private const val MAX_DURATION_SECONDS = 24 * 60 * 60
