package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.features.exams.domain.ExamDurationOperations
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddExamSheetPanel(
    onSave: (name: String, questionCount: Int, durationSeconds: Int, negativeMarking: Boolean, configureAnswerKey: Boolean, scheduledDate: String?) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf(PersianDigits.format(20)) }
    var hours by rememberSaveable { mutableStateOf(PersianDigits.format(0)) }
    var minutes by rememberSaveable { mutableStateOf(PersianDigits.format(30)) }
    var seconds by rememberSaveable { mutableStateOf(PersianDigits.format(0)) }
    var negativeMarking by rememberSaveable { mutableStateOf(false) }
    var configureAnswerKey by rememberSaveable { mutableStateOf(true) }
    var selectedDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    val parsedCount = PersianDigits.toLatinDigits(count).toIntOrNull()
    val parsedDuration = ExamDurationOperations.toSeconds(
        PersianDigits.toLatinDigits(hours).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(minutes).toIntOrNull() ?: -1,
        PersianDigits.toLatinDigits(seconds).toIntOrNull() ?: -1,
    )
    val canSave = name.isNotBlank() && parsedCount != null && parsedCount in 1..200 && parsedDuration != null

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
            Text("مشخصات آزمون", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(100) },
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
            Text("مدت آزمون", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                DurationField("ساعت", hours, { hours = it }, "darsyar_exam_duration_hours", Modifier.weight(1f))
                DurationField("دقیقه", minutes, { minutes = it }, "darsyar_exam_duration_minutes", Modifier.weight(1f))
                DurationField("ثانیه", seconds, { seconds = it }, "darsyar_exam_duration_seconds", Modifier.weight(1f))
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
                    ) { Text(PersianDigits.format(preset), style = MaterialTheme.typography.labelSmall) }
                }
            }
            Text(
                "زمان باید بین ۱ ثانیه تا ۲۴ ساعت باشد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = negativeMarking, onCheckedChange = { negativeMarking = it })
                Text("اعمال نمرهٔ منفی")
            }
            OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = configureAnswerKey,
                    onCheckedChange = { configureAnswerKey = it },
                    modifier = Modifier.semantics { contentDescription = "darsyar_exam_configure_answer_key" },
                )
                Text("ورود کلید پاسخ پس از ساخت")
            }
            Button(
                onClick = {
                    val scheduledDate = selectedDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    onSave(name, parsedCount ?: 0, parsedDuration ?: 0, negativeMarking, configureAnswerKey, scheduledDate)
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                    contentDescription = "darsyar_exam_save"
                    role = Role.Button
                },
            ) { Text("ساخت پاسخ‌برگ و شروع آزمون") }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("تأیید") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("انصراف") } },
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun DurationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    modifier: Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(PersianDigits.toPersianDigits(PersianDigits.toLatinDigits(it).filter(Char::isDigit).take(2))) },
        modifier = modifier.semantics { contentDescription = description },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        label = { Text(label) },
        singleLine = true,
    )
}
