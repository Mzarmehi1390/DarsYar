package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import java.time.LocalDate
import java.util.UUID

/**
 * One task row, shaped like Flutter's `StudyTaskTile`: a round check control, an
 * accent marker, the title, icon meta pills, and two compact icon actions.
 */
@Composable
fun PlannerTaskCard(task: StudyTask, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = if (task.done) {
            accent.copy(alpha = 0.06f)
        } else {
            MaterialTheme.colorScheme.surface
        },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (task.done) {
                                accent.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        )
                        .clickable(indication = null, role = Role.Checkbox, onClick = onToggle)
                        .semantics {
                            contentDescription = if (task.done) {
                                "علامت‌گذاری کار به‌عنوان انجام‌نشده"
                            } else {
                                "علامت‌گذاری کار به‌عنوان انجام‌شده"
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (task.done) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Box(
                    Modifier
                        .width(3.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (task.done) accent.copy(alpha = 0.55f) else accent),
                )
                Text(
                    task.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
            }
            // The pills start under the title, as in Flutter's tile.
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 44.dp),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TaskMetaPill(
                    icon = Icons.Rounded.MenuBook,
                    label = task.subject.ifBlank { "بدون درس مشخص" },
                    modifier = Modifier.weight(1f, fill = false),
                )
                TaskMetaPill(
                    icon = Icons.Rounded.Event,
                    label = task.dueDate?.let { "سررسید: ${formatTaskDueDate(it)}" } ?: "بدون تاریخ سررسید",
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarIconButton(description = "ویرایش کار ${task.title}", onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                DarsYarIconButton(description = "حذف کار ${task.title}", onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/** Quiet icon-and-label pill for a task's subject or due date. */
@Composable
private fun TaskMetaPill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp),
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TaskEditorDialog(task: StudyTask?, initialDueDate: LocalDate, onDismiss: () -> Unit, onSave: (StudyTask) -> Unit) {
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var subject by remember(task?.id) { mutableStateOf(task?.subject.orEmpty()) }
    var dueDate by remember(task?.id, initialDueDate) { mutableStateOf<String?>(task?.dueDate ?: initialDueDate.toString()) }
    var showDatePicker by remember { mutableStateOf(false) }
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "کار جدید" else "ویرایش کار") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("عنوان کار") },
                    singleLine = true,
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = subject,
                    onValueChange = { subject = it.take(50) },
                    label = { Text("درس (اختیاری)") },
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("تاریخ سررسید", style = MaterialTheme.typography.labelLarge)
                        Text(
                            dueDate?.let(::formatTaskDueDate) ?: "تاریخی انتخاب نشده",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { showDatePicker = true }) { Text("انتخاب تاریخ") }
                    if (dueDate != null) TextButton(onClick = { dueDate = null }) { Text("پاک‌کردن") }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        StudyTask(
                            id = task?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            subject = subject.trim(),
                            done = task?.done ?: false,
                            dueDate = dueDate,
                        ),
                    )
                },
                enabled = title.isNotBlank(),
            ) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialIsoDate = dueDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selected ->
                dueDate = selected
                showDatePicker = false
            },
        )
    }
}

private fun formatTaskDueDate(value: String): String =
    PersianDigits.toPersianDigits(JalaliDate.formatIsoDateKey(value))
