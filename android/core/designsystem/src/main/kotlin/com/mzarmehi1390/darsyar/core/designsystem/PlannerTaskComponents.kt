package com.mzarmehi1390.darsyar.core.designsystem

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.TaskTags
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
fun PlannerTaskCard(
    task: StudyTask,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRescheduleTomorrow: (() -> Unit)? = null,
    onRescheduleNextWeek: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val checkInteraction = remember { MutableInteractionSource() }
    val subjectArt = DarsYarSubjectResolver.resolve(task.subject)
    var showRescheduleMenu by remember(task.id) { mutableStateOf(false) }
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val doneProgress by animateFloatAsState(
        targetValue = if (task.done) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.springSpec() else snap(),
        label = "task-done-progress",
    )
    val isHighPriority = task.priority == TaskPriority.High && !task.done
    val baseCardColor = if (isHighPriority) {
        lerp(scheme.surfaceContainerLow, scheme.errorContainer, 0.30f)
    } else {
        scheme.surfaceContainerLow
    }
    val cardColor by animateColorAsState(
        targetValue = lerp(baseCardColor, scheme.primaryContainer, doneProgress * 0.42f),
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "task-done-card-color",
    )
    val cardElevation by animateDpAsState(
        targetValue = when {
            task.done -> 1.dp
            isHighPriority -> DarsYarTokens.clayFloatingElevation
            else -> DarsYarTokens.clayCardElevation
        },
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
                        val reminderDaysBefore = task.reminderDaysBefore
                        if (reminderDaysBefore != null) {
                            TaskMetaPill(
                                icon = DarsYarClayIcon.Reminder,
                                label = "یادآور: ${TaskReminder.label(reminderDaysBefore)}",
                            )
                        }
                        if (task.priority != TaskPriority.Normal) {
                            TaskMetaPill(
                                icon = DarsYarClayIcon.Flag,
                                label = "اولویت ${task.priority.label}",
                            )
                        }
                        task.tags.forEach { tag ->
                            TaskMetaPill(
                                icon = DarsYarClayIcon.Tasks,
                                label = tag,
                            )
                        }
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
                if (onRescheduleTomorrow != null || onRescheduleNextWeek != null) {
                    Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                    Box {
                        DarsYarIconButton(
                            description = "تغییر سررسید کار ${task.title}",
                            onClick = { showRescheduleMenu = true },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showRescheduleMenu,
                            onDismissRequest = { showRescheduleMenu = false },
                        ) {
                            if (onRescheduleTomorrow != null) {
                                DropdownMenuItem(
                                    text = { Text("فردا") },
                                    leadingIcon = {
                                        DarsYarClayIcon(
                                            icon = DarsYarClayIcon.Planner,
                                            contentDescription = null,
                                            size = 22.dp,
                                        )
                                    },
                                    onClick = {
                                        showRescheduleMenu = false
                                        onRescheduleTomorrow()
                                    },
                                )
                            }
                            if (onRescheduleNextWeek != null) {
                                DropdownMenuItem(
                                    text = { Text("هفتهٔ بعد") },
                                    leadingIcon = {
                                        DarsYarClayIcon(
                                            icon = DarsYarClayIcon.Planner,
                                            contentDescription = null,
                                            size = 22.dp,
                                        )
                                    },
                                    onClick = {
                                        showRescheduleMenu = false
                                        onRescheduleNextWeek()
                                    },
                                )
                            }
                        }
                    }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskEditorDialog(
    task: StudyTask?,
    initialDueDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (StudyTask) -> Unit,
    isSaving: Boolean = false,
    saveErrorMessage: String? = null,
) {
    val context = LocalContext.current
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var subject by remember(task?.id) { mutableStateOf(task?.subject.orEmpty()) }
    var dueDate by remember(task?.id, initialDueDate) { mutableStateOf<String?>(task?.dueDate ?: initialDueDate.toString()) }
    var priority by remember(task?.id) { mutableStateOf(task?.priority ?: TaskPriority.Normal) }
    var tagsInput by remember(task?.id) {
        mutableStateOf(task?.tags?.joinToString("، ").orEmpty())
    }
    var reminderDaysBefore by remember(task?.id) { mutableStateOf(task?.reminderDaysBefore) }
    var reminderMinuteOfDay by remember(task?.id) {
        mutableStateOf(
            TaskReminder.sanitizeMinuteOfDay(
                task?.reminderMinuteOfDay ?: TaskReminder.DEFAULT_MINUTE_OF_DAY,
            ),
        )
    }
    var reminderError by remember(task?.id) { mutableStateOf<String?>(null) }
    var pendingReminderDays by remember(task?.id) { mutableStateOf<Int?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showReminderTimePicker by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val pending = pendingReminderDays
        pendingReminderDays = null
        if (granted) {
            reminderError = null
            if (pending != null) reminderDaysBefore = pending
        } else {
            reminderError = "برای فعال‌کردن یادآور، اجازهٔ نمایش اعلان را بده."
        }
    }

    fun selectReminder(days: Int?) {
        if (isSaving) return
        reminderError = null
        if (days == null) {
            reminderDaysBefore = null
            return
        }
        if (dueDate == null) {
            reminderError = "برای یادآور، ابتدا تاریخ سررسید را انتخاب کن."
            return
        }
        if (reminderDaysBefore == null && !canPostTaskReminder(context)) {
            pendingReminderDays = days
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            reminderDaysBefore = days
        }
    }

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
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
                DarsYarClayTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = tagsInput,
                    onValueChange = { tagsInput = it.take(140) },
                    label = "برچسب‌ها (اختیاری)",
                    placeholder = "مثلاً مرور، مهم؛ با ویرگول جدا کن",
                    singleLine = true,
                )
                Text(
                    text = "برچسب‌ها فقط برای فیلتر کردن کارها در برنامه‌ریز استفاده می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.tertiaryContainer.copy(alpha = 0.36f),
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
                                DarsYarTokens.smallContentSpacing,
                            ),
                        ) {
                            DarsYarClayIcon(
                                icon = DarsYarClayIcon.Flag,
                                contentDescription = null,
                                size = 28.dp,
                                tint = scheme.primary,
                                accent = scheme.secondary,
                            )
                            Column(Modifier.weight(1f)) {
                                Text("اولویت کار", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "کارهای با اولویت بالا در برنامه‌ریز و داشبورد برجسته‌تر دیده می‌شوند.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        ) {
                            TaskPriority.entries.forEach { option ->
                                DarsYarClayChip(
                                    label = option.label,
                                    selected = priority == option,
                                    onClick = { if (!isSaving) priority = option },
                                    enabled = !isSaving,
                                    semanticLabel = "اولویت ${option.label}",
                                )
                            }
                        }
                    }
                }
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
                            if (dueDate != null) {
                                TextButton(
                                    onClick = {
                                        dueDate = null
                                        reminderDaysBefore = null
                                        reminderError = null
                                    },
                                ) { Text("پاک‌کردن") }
                            }
                        }
                    }
                }
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.secondaryContainer.copy(alpha = 0.36f),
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
                                DarsYarTokens.smallContentSpacing,
                            ),
                        ) {
                            DarsYarClayIcon(
                                icon = DarsYarClayIcon.Reminder,
                                contentDescription = null,
                                size = 28.dp,
                                tint = scheme.primary,
                                accent = scheme.secondary,
                            )
                            Column(Modifier.weight(1f)) {
                                Text("یادآور قبل از سررسید", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = when {
                                        dueDate == null ->
                                            "برای یادآور، ابتدا تاریخ سررسید را انتخاب کن."
                                        reminderDaysBefore == null -> "یادآور این کار خاموش است."
                                        else ->
                                            "ساعت ${TaskReminder.timeLabel(reminderMinuteOfDay)}، " +
                                                "${TaskReminder.label(reminderDaysBefore)} از سررسید"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        ) {
                            DarsYarClayChip(
                                label = TaskReminder.label(null),
                                selected = reminderDaysBefore == null,
                                onClick = { selectReminder(null) },
                                enabled = !isSaving,
                                semanticLabel = "بدون یادآور",
                            )
                            TaskReminder.leadDayChoices.forEach { days ->
                                DarsYarClayChip(
                                    label = TaskReminder.label(days),
                                    selected = reminderDaysBefore == days,
                                    onClick = { selectReminder(days) },
                                    enabled = !isSaving && dueDate != null,
                                    semanticLabel = "یادآور ${TaskReminder.label(days)} قبل از سررسید",
                                )
                            }
                        }
                        if (reminderDaysBefore != null && dueDate != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("ساعت یادآور", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        TaskReminder.timeLabel(reminderMinuteOfDay),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(
                                    onClick = { showReminderTimePicker = true },
                                    enabled = !isSaving,
                                ) {
                                    Text("انتخاب ساعت")
                                }
                            }
                        }
                    }
                }
                val visibleError = reminderError ?: saveErrorMessage
                if (isSaving) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                        Text(
                            text = "در حال ذخیرهٔ کار…",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                } else if (visibleError != null) {
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = DarsYarTokens.controlCornerRadius,
                        containerColor = scheme.errorContainer,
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
                                icon = DarsYarClayIcon.Cross,
                                size = 34.dp,
                                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                                tint = scheme.error,
                                accent = scheme.error,
                            )
                            Text(
                                text = visibleError,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ذخیره…" else "ذخیره",
                onClick = {
                    if (!isSaving) {
                        onSave(
                            StudyTask(
                                id = task?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                subject = subject.trim(),
                                done = task?.done ?: false,
                                dueDate = dueDate,
                                reminderDaysBefore = reminderDaysBefore.takeIf { dueDate != null },
                                priority = priority,
                                tags = TaskTags.normalize(tagsInput),
                                reminderMinuteOfDay = TaskReminder.sanitizeMinuteOfDay(reminderMinuteOfDay),
                            ),
                        )
                    }
                },
                enabled = title.isNotBlank() && !isSaving,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                enabled = !isSaving,
            )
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
    if (showReminderTimePicker) {
        TaskReminderTimePickerDialog(
            initialMinuteOfDay = reminderMinuteOfDay,
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { selected ->
                reminderMinuteOfDay = TaskReminder.sanitizeMinuteOfDay(selected)
                showReminderTimePicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskReminderTimePickerDialog(
    initialMinuteOfDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialMinuteOfDay / 60,
        initialMinute = initialMinuteOfDay % 60,
        is24Hour = true,
    )
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        scrollBodyContent = false,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Reminder,
                    contentDescription = null,
                    size = 26.dp,
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
                Text(
                    text = "ساعت یادآور",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (maxWidth < 264.dp) {
                    TimeInput(state = timePickerState, modifier = Modifier.fillMaxWidth())
                } else {
                    TimePicker(state = timePickerState)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیرهٔ ساعت",
                onClick = { onConfirm(timePickerState.hour * 60 + timePickerState.minute) },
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

private fun formatTaskDueDate(value: String): String =
    PersianDigits.toPersianDigits(JalaliDate.formatIsoDateKey(value))

private fun canPostTaskReminder(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
