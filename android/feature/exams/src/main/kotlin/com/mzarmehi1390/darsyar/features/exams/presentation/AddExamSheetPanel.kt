package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.features.exams.domain.ExamDurationOperations
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import java.time.Instant
import java.time.ZoneOffset

/**
 * Mirrors lib/features/exams/presentation/exam_setup_panel.dart: an inline
 * «مشخصات آزمون» card with a compact duration card, an optional pre-entry
 * answer key and a negative-marking switch, instead of raw h/m/s fields.
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "darsyar_exam_creation_form" },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
        ) {
            Text(
                "مشخصات آزمون",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                label = { Text("نام آزمون") },
                placeholder = { Text("مثلاً آزمون فصل اول ریاضی") },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "darsyar_exam_name" },
                singleLine = true,
            )
            OutlinedTextField(
                value = count,
                onValueChange = { count = PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(3)) },
                label = { Text("تعداد سؤال (۱ تا ۲۰۰)") },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "darsyar_exam_question_count" },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            // Duration card: a timer well, the big HH:MM:SS read-out and one
            // «تغییر زمان» action, like exam_setup_panel.dart.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.48f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        RoundedCornerShape(18.dp),
                    )
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "مدت آزمون",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        formatExamClock(durationSeconds),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    )
                }
                Button(
                    onClick = { showDurationDialog = true },
                    modifier = Modifier
                        .width(112.dp)
                        .height(42.dp)
                        .semantics { contentDescription = "darsyar_exam_change_duration" },
                ) { Text("تغییر زمان") }
            }
            // Optional answer key entry before creation, as in Flutter.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("کلید پاسخ اختیاری", fontWeight = FontWeight.Bold)
                    Text(
                        if (draftAnswerKey.isEmpty()) "هنوز کلیدی ثبت نشده"
                        else "کلید ${PersianDigits.format(draftAnswerKey.size)} سؤال وارد شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = { showAnswerKeyEditor = true },
                    modifier = Modifier
                        .width(112.dp)
                        .height(40.dp)
                        .semantics { contentDescription = "darsyar_exam_answer_key_entry" },
                ) { Text("ورود کلید") }
            }
            // Negative marking is a labelled switch row, not a bare checkbox.
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("محاسبه با نمره منفی", fontWeight = FontWeight.Bold)
                    Text(
                        "هر سه پاسخ غلط، معادل یک پاسخ درست کسر می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = negativeMarking,
                    onCheckedChange = { negativeMarking = it },
                    modifier = Modifier.semantics { contentDescription = "darsyar_exam_negative_marking" },
                )
            }
            // Native addition kept from previous builds: an optional exam date.
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        "تاریخ آزمون: ${formatScheduledExamDate(date)}"
                    } ?: "افزودن تاریخ آزمون (اختیاری)",
                )
            }
            if (selectedDateMillis != null) {
                TextButton(onClick = { selectedDateMillis = null }) { Text("حذف تاریخ") }
            }
            Button(
                onClick = {
                    val scheduledDate = selectedDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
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
                    .height(52.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "darsyar_exam_save"
                        role = Role.Button
                    },
            ) {
                Text(
                    "ساخت پاسخ‌برگ و شروع آزمون",
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                )
            }
            Text(
                "ثبت کلید پاسخ اختیاری است و می‌توانی بعد از آزمون آن را وارد کنی.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("تأیید") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("انصراف") }
            },
        ) { DatePicker(state = datePickerState) }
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

/** Hours:minutes:seconds read-out with padded two-digit fields. */
private fun formatExamClock(durationSeconds: Int): String {
    val hours = durationSeconds / 3600
    val minutes = (durationSeconds % 3600) / 60
    val seconds = durationSeconds % 60
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

/** Small h/m/s editor with preset chips, like exam_duration_dialog.dart. */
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

    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مدت آزمون") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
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
                Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                    listOf(15, 30, 45, 60, 90, 120).forEach { preset ->
                        TextButton(
                            onClick = {
                                hours = PersianDigits.format(preset / 60)
                                minutes = PersianDigits.format(preset % 60)
                                seconds = PersianDigits.format(0)
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text(PersianDigits.format(preset), style = MaterialTheme.typography.labelSmall) }
                    }
                }
                Text(
                    "زمان باید بین ۱ ثانیه تا ۲۴ ساعت باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsedDuration?.let(onConfirm) },
                enabled = parsedDuration != null && parsedDuration in 1..MAX_DURATION_SECONDS,
            ) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

private const val MAX_NAME_LENGTH = 60
private const val MAX_QUESTION_COUNT = 200
private const val MAX_DURATION_SECONDS = 24 * 60 * 60
