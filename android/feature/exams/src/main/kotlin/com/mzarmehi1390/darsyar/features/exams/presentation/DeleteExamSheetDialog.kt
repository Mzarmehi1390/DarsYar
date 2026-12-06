package com.mzarmehi1390.darsyar.features.exams.presentation

import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet

@Composable
internal fun DeleteExamSheetDialog(
    sheet: ExamSheet,
    linkedHistoryCount: Int,
    isDeleting: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = { Text("حذف برگهٔ آزمون؟") },
        text = {
            Text(
                buildString {
                    append("«${sheet.name}» و پاسخ‌های ثبت‌شدهٔ آن حذف می‌شوند.")
                    if (linkedHistoryCount > 0) {
                        append("\n\nتعداد ${linkedHistoryCount} نتیجهٔ مرتبط نیز حذف خواهد شد.")
                    }
                    append("\n\nاین عملیات قابل بازگشت نیست.")
                },
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isDeleting) {
                if (isDeleting) {
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Text("در حال حذف…")
                    }
                } else {
                    Text("حذف دائمی", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text("انصراف") }
        },
    )
}
