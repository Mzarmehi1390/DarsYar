package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReview
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewQuestion
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewStatus
import kotlin.math.roundToInt

/** The four options as the exam screens name them. */
private val reviewOptionLetters = listOf("الف", "ب", "ج", "د")

private val reviewQuestionColumnWidth = 58.dp
private val reviewResultColumnWidth = 64.dp

/**
 * Read-back view of one finished attempt.
 *
 * Every question shows the option the user picked next to the recorded key, so a
 * finished exam can be reviewed instead of only showing its percentage. When the
 * sheet still exists, [onRetake] restarts the same exam.
 */
@Composable
internal fun ExamReviewDialog(
    review: ExamReview,
    onDismiss: () -> Unit,
    onRetake: (() -> Unit)? = null,
) {
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { contentDescription = "darsyar_exam_review_dialog" },
        // The question list scrolls on its own; the body must not scroll twice.
        scrollBodyContent = false,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing)) {
                Text("بازبینی آزمون")
                Text(
                    review.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                review.completedAt?.let { completedAt ->
                    Text(
                        formatHistoryDate(completedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                Text(
                    reviewSummary(review),
                    modifier = Modifier.semantics { contentDescription = "darsyar_exam_review_summary" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ReviewTableHeader()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                ) {
                    items(review.questions, key = { it.number }) { question ->
                        ReviewQuestionRow(question)
                    }
                }
            }
        },
        confirmButton = {
            if (onRetake != null) {
                Button(
                    onClick = onRetake,
                    modifier = Modifier.semantics { contentDescription = "darsyar_exam_retake" },
                ) {
                    Text("آزمون دوباره")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
    )
}

/** One line of totals, so the percentage has its counts next to it. */
private fun reviewSummary(review: ExamReview): String {
    val score = review.score
    val percentage = score.percentage
        ?.let { "${PersianDigits.format(it.roundToInt())}٪" }
        ?: "بدون درصد"
    return "درست ${PersianDigits.format(score.correct)} • غلط ${PersianDigits.format(score.wrong)} • " +
        "بی‌پاسخ ${PersianDigits.format(score.unanswered)} • $percentage"
}

@Composable
private fun ReviewTableHeader() {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.labelSmall
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("سؤال", modifier = Modifier.width(reviewQuestionColumnWidth), style = style, color = muted)
        Text("پاسخ تو", modifier = Modifier.weight(1f), style = style, color = muted)
        Text("کلید", modifier = Modifier.weight(1f), style = style, color = muted)
        Text(
            "نتیجه",
            modifier = Modifier.width(reviewResultColumnWidth),
            style = style,
            color = muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReviewQuestionRow(question: ExamReviewQuestion) {
    val shape = RoundedCornerShape(14.dp)
    val statusColor = when (question.status) {
        ExamReviewStatus.Correct -> MaterialTheme.colorScheme.primary
        ExamReviewStatus.Wrong -> MaterialTheme.colorScheme.error
        ExamReviewStatus.Unanswered, ExamReviewStatus.AwaitingKey ->
            MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.24f))
            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f), shape)
            .padding(horizontal = 10.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) {
                contentDescription =
                    "سؤال ${PersianDigits.format(question.number)}، ${reviewStatusLabel(question.status)}"
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "سؤال ${PersianDigits.format(question.number)}",
            modifier = Modifier.width(reviewQuestionColumnWidth),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            reviewOptionLabel(question.answer),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            reviewOptionLabel(question.expected),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            reviewStatusLabel(question.status),
            modifier = Modifier.width(reviewResultColumnWidth),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The chosen option's letter, or a dash when the question was left blank. */
private fun reviewOptionLabel(option: Int?): String =
    option?.let { reviewOptionLetters.getOrNull(it) } ?: "—"

private fun reviewStatusLabel(status: ExamReviewStatus): String = when (status) {
    ExamReviewStatus.Correct -> "درست"
    ExamReviewStatus.Wrong -> "غلط"
    ExamReviewStatus.Unanswered -> "بی‌پاسخ"
    ExamReviewStatus.AwaitingKey -> "بدون کلید"
}
