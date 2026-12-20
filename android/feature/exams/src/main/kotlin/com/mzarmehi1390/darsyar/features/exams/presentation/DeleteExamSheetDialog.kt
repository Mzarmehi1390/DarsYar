package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet

@Composable
internal fun DeleteExamSheetDialog(
    sheet: ExamSheet,
    linkedHistoryCount: Int,
    isDeleting: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = {
            ExamDialogTitle(
                icon = DarsYarClayIcon.Delete,
                title = "حذف برگهٔ آزمون؟",
                containerColor = scheme.errorContainer,
                tint = scheme.error,
                accent = scheme.error,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.errorContainer.copy(alpha = 0.72f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Text(
                        text = buildString {
                            append("«${sheet.name}» و پاسخ‌های ثبت‌شدهٔ آن حذف می‌شوند.")
                            if (linkedHistoryCount > 0) {
                                append("\n\nتعداد $linkedHistoryCount نتیجهٔ مرتبط نیز حذف خواهد شد.")
                            }
                            append("\n\nاین عملیات قابل بازگشت نیست.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        color = scheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            DarsYarClayTextButton(
                text = if (isDeleting) "در حال حذف…" else "حذف دائمی",
                enabled = !isDeleting,
                contentColor = scheme.error,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                enabled = !isDeleting,
                contentColor = scheme.onSurfaceVariant,
                onClick = onDismiss,
            )
        },
    )
}
