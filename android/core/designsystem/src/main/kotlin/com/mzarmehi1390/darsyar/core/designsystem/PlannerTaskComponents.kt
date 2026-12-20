package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import java.time.LocalDate
import java.util.UUID

/**
 * One sculpted clay task row: a tactile check control, a color-coded 3D subject
 * visual, the title with a raised/recessed meta pills and compact edit/delete
 * actions. All callbacks, labels and completion behaviour stay unchanged.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerTaskCard(task: StudyTask, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val checkInteraction = remember { MutableInteractionSource() }
    val subjectArt = DarsYarSubjectResolver.resolve(task.subject)
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val doneProgress by animateFloatAsState(
        targetValue = if (task.done) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "task-done-progress",
    )
    val cardColor by animateColorAsState(
        targetValue = lerp(scheme.surfaceContainerLow, scheme.primaryContainer, doneProgress * 0.42f),
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "task-done-card-color",
    )
    val cardElevation by animateDpAsState(
        targetValue = if (task.done) 1.dp else DarsYarTokens.clayCardElevation,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "task-done-elevation",
    )
    val checkColor by animateColorAsState(
        targetValue = if (task.done) scheme.primaryContainer else scheme.surfaceContainerHigh,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "task-check-color",
    )
    val titleColor by animateColorAsState(
        targetValue = if (task.done) scheme.onSurfaceVariant else scheme.onSurface,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "task-title-color",
    )
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = cardColor,
        depth = DarsYarClayDepth.Raised,
        elevation = cardElevation,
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
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(DarsYarTokens.minimumTouchTarget)
                        .darsYarPressFeedback(checkInteraction, pressedScale = 0.92f)
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(24.dp),
                            containerColor = checkColor,
                            depth = if (task.done) DarsYarClayDepth.Raised else DarsYarClayDepth.Recessed,
                            elevation = if (task.done) 2.dp else 0.dp,
                            interactionSource = checkInteraction,
                            relief = 0.62f + 0.38f * doneProgress,
                        )
                        .clickable(
                            interactionSource = checkInteraction,
                            indication = null,
                            role = Role.Checkbox,
                            onClick = onToggle,
                        )
                        .semantics {
                            contentDescription = if (task.done) {
                                "علامت‌گذاری کار به‌عنوان انجام‌نشده"
                            } else {
                                "علامت‌گذاری کار به‌عنوان انجام‌شده"
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = doneProgress
                            val scale = 0.55f + 0.45f * doneProgress
                            scaleX = scale
                            scaleY = scale
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        DarsYarClayIcon(
                            icon = DarsYarClayIcon.Check,
                            contentDescription = null,
                            size = 30.dp,
                            tint = scheme.primary,
                            accent = scheme.secondary,
                        )
                    }
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = (1f - doneProgress).coerceIn(0f, 1f)
                            val scale = 1f - 0.3f * doneProgress
                            scaleX = scale
                            scaleY = scale
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .darsYarClaySurface(
                                    shape = RoundedCornerShape(10.dp),
                                    containerColor = scheme.surfaceContainerLowest,
                                    depth = DarsYarClayDepth.Recessed,
                                ),
                        )
                    }
                }
                DarsYarSubjectVisual(
                    subject = task.subject,
                    size = 46.dp,
                    art = subjectArt,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.done) TextDecoration.LineThrough else null,
                        color = titleColor,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                    ) {
                        TaskMetaPill(
                            icon = subjectArt.icon,
                            label = task.subject.ifBlank { "بدون درس مشخص" },
                        )
                        TaskMetaPill(
                            icon = DarsYarClayIcon.Planner,
                            label = task.dueDate?.let { "سررسید: ${formatTaskDueDate(it)}" } ?: "بدون تاریخ سررسید",
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarIconButton(description = "ویرایش کار ${task.title}", onClick = onEdit) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Edit,
                        contentDescription = null,
                        size = 24.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                DarsYarIconButton(description = "حذف کار ${task.title}", onClick = onDelete) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Delete,
                        contentDescription = null,
                        size = 24.dp,
                        tint = scheme.onSurfaceVariant,
                        accent = scheme.secondary,
                    )
                }
            }
        }
    }
}

/** Quiet recessed clay pill for a task's subject or due date. */
@Composable
private fun TaskMetaPill(icon: DarsYarClayIcon, label: String, modifier: Modifier = Modifier) {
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
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(15.dp),
                            containerColor = scheme.primaryContainer,
                            depth = DarsYarClayDepth.Raised,
                            elevation = DarsYarTokens.clayControlElevation,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Edit,
                        contentDescription = null,
                        size = 26.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                Text(
                    text = if (task == null) "کار جدید" else "ویرایش کار",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = "عنوان کار",
                )
                DarsYarClayTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = subject,
                    onValueChange = { subject = it.take(50) },
                    label = "درس (اختیاری)",
                )
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.primaryContainer.copy(alpha = 0.36f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DarsYarClayIcon(
                                icon = DarsYarClayIcon.Planner,
                                contentDescription = null,
                                size = 28.dp,
                                tint = scheme.primary,
                                accent = scheme.secondary,
                            )
                            Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                            Column(Modifier.weight(1f)) {
                                Text("تاریخ سررسید", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    dueDate?.let(::formatTaskDueDate) ?: "تاریخی انتخاب نشده",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = { showDatePicker = true }) { Text("انتخاب تاریخ") }
                            if (dueDate != null) TextButton(onClick = { dueDate = null }) { Text("پاک‌کردن") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیره",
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
            )
        },
        dismissButton = {
            DarsYarClayTextButton(text = "انصراف", onClick = onDismiss)
        },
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
