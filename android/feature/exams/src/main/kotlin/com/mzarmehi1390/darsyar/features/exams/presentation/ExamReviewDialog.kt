package com.mzarmehi1390.darsyar.features.exams.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReview
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewQuestion
import com.mzarmehi1390.darsyar.features.exams.domain.ExamReviewStatus
import kotlin.math.roundToInt

/** The four options as the exam screens name them. */
private val reviewOptionLetters = listOf("الف", "ب", "ج", "د")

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
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { contentDescription = "darsyar_exam_review_dialog" },
        // The question list scrolls on its own; the body must not scroll twice.
        scrollBodyContent = false,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Review,
                    size = 42.dp,
                    containerColor = scheme.tertiaryContainer,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = "بازبینی آزمون",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = review.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    review.completedAt?.let { completedAt ->
                        Text(
                            text = formatHistoryDate(completedAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.controlCornerRadius,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Text(
                        text = reviewSummary(review),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp)
                            .semantics { contentDescription = "darsyar_exam_review_summary" },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                }
                ReviewTableHeader()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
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
                DarsYarActionButton(
                    text = "آزمون دوباره",
                    onClick = onRetake,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_exam_retake"
                    },
                )
            }
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "بستن",
                onClick = onDismiss,
                contentColor = scheme.onSurfaceVariant,
            )
        },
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
    val scheme = MaterialTheme.colorScheme
    val muted = scheme.onSurfaceVariant
    val style = MaterialTheme.typography.labelSmall
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "سؤال",
            modifier = Modifier.weight(1f),
            style = style,
            color = muted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = "پاسخ تو",
            modifier = Modifier.weight(1f),
            style = style,
            color = muted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = "کلید",
            modifier = Modifier.weight(1f),
            style = style,
            color = muted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = "نتیجه",
            modifier = Modifier.weight(1f),
            style = style,
            color = muted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun ReviewQuestionRow(question: ExamReviewQuestion) {
    val scheme = MaterialTheme.colorScheme
    val statusColor = when (question.status) {
        ExamReviewStatus.Correct -> scheme.primary
        ExamReviewStatus.Wrong -> scheme.error
        ExamReviewStatus.Unanswered, ExamReviewStatus.AwaitingKey ->
            scheme.onSurfaceVariant
    }
    val containerColor = when (question.status) {
        ExamReviewStatus.Correct -> scheme.primaryContainer.copy(alpha = 0.34f)
        ExamReviewStatus.Wrong -> scheme.errorContainer.copy(alpha = 0.52f)
        ExamReviewStatus.Unanswered, ExamReviewStatus.AwaitingKey ->
            scheme.surfaceContainerHigh.copy(alpha = 0.42f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarClaySurface(
                shape = RoundedCornerShape(14.dp),
                containerColor = containerColor,
                borderColor = scheme.outlineVariant.copy(alpha = 0.36f),
                depth = DarsYarClayDepth.Flat,
                elevation = 0.dp,
            )
            .padding(horizontal = 8.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) {
                contentDescription =
                    "سؤال ${PersianDigits.format(question.number)}، ${reviewStatusLabel(question.status)}"
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "سؤال ${PersianDigits.format(question.number)}",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = reviewOptionLabel(question.answer),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = reviewOptionLabel(question.expected),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Text(
            text = reviewStatusLabel(question.status),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = statusColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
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
