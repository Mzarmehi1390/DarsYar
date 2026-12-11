package com.mzarmehi1390.darsyar.features.statistics.presentation


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSettingsAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.features.statistics.domain.DailyStudyTotal
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceAnalytics
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceRecord
import com.mzarmehi1390.darsyar.features.statistics.domain.StudyStatistics
import com.mzarmehi1390.darsyar.features.statistics.domain.StudyRecordSummary
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun StatisticsScreen(
    sessions: List<StudySession>,
    tasks: List<StudyTask>,
    examResults: List<ExamPerformanceRecord> = emptyList(),
    studyRecords: List<StudyRecordSummary> = emptyList(),
    today: LocalDate = LocalDate.now(),
    onBack: () -> Unit = {},
    onSettings: (() -> Unit)? = null,
) {
    val statistics = remember(sessions, tasks, studyRecords, today) {
        StudyStatistics.calculate(sessions, tasks, today, studyRecords)
    }
    val examSummary = remember(examResults) {
        ExamPerformanceAnalytics.summarize(examResults)
    }
    val colors = MaterialTheme.colorScheme
    // Keep expensive list ordering out of ordinary recompositions of the statistics page.
    val subjectTotals = remember(statistics.subjectStudySeconds) {
        statistics.subjectStudySeconds.toList().sortedByDescending { it.second }
    }
    val recentRecords = remember(studyRecords) {
        studyRecords.sortedByDescending { it.startedAtEpochMillis }.take(12)
    }
    val weeklyChartDescription = remember(statistics.dailyTotals) {
        statistics.dailyTotals.joinToString(
            prefix = "نمودار هفتگی مطالعه. ",
            separator = "؛ ",
        ) { day ->
            "${day.date.dayOfWeek.persianShortName()}: " +
                "برنامه‌ریزی‌شده ${PersianDigits.format(day.plannedMinutes)} دقیقه، " +
                "مطالعهٔ واقعی ${PersianDigits.format(day.actualMinutes)} دقیقه"
        }
    }
Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = DarsYarTokens.pageHorizontalPadding, vertical = DarsYarTokens.pageVerticalPadding).padding(bottom = darsYarPageBottomClearance()),
    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
) {
    DarsYarPageHeader(
        title = "آمار مطالعه",
        subtitle = "گزارش عملکرد هفتهٔ جاری",
        icon = Icons.Rounded.Insights,
        leading = { DarsYarBackAction(onBack) },
        trailing = onSettings?.let { action -> { DarsYarSettingsAction(action) } },
    )
    Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing), modifier = Modifier.fillMaxWidth()) {
        MetricCard("زمان برنامه‌ریزی", statistics.totalPlannedMinutes.toHourMinuteLabel(), Icons.Rounded.Schedule, Modifier.weight(1f))
        MetricCard("زمان مطالعه‌شده", statistics.totalActualStudySeconds.toStudyDurationLabel(), Icons.Rounded.Timer, Modifier.weight(1f))
    }
    DarsYarSurface(
    modifier = Modifier.fillMaxWidth(),
    containerColor = colors.surfaceContainerHigh,
) {
        Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.formFieldSpacing)) {
            DarsYarSectionTitle("روند هفتگی مطالعه")
            Row(horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing)) {
                LegendDot(colors.primary.copy(alpha = 0.35f), "برنامه‌ریزی‌شده")
                LegendDot(colors.tertiary, "مطالعهٔ واقعی")
            }
            Canvas(Modifier.fillMaxWidth().height(152.dp).semantics { contentDescription = weeklyChartDescription }) {
                drawWeeklyBars(statistics.dailyTotals, colors.primary.copy(alpha = 0.22f), colors.tertiary, colors.outlineVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                statistics.dailyTotals.forEach { day ->
                    Text(day.date.dayOfWeek.persianShortName(), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
    DarsYarSurface(
    modifier = Modifier.fillMaxWidth(),
    containerColor = colors.surfaceContainerHigh,
) {
        Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
            DarsYarSectionTitle("پیشرفت")
            ProgressLine("تکمیل جلسات", statistics.completion, "${PersianDigits.format(statistics.totalCompletedMinutes)} از ${PersianDigits.format(statistics.totalPlannedMinutes)} دقیقه")
            ProgressLine("انجام وظایف", statistics.taskCompletion, "${PersianDigits.format(statistics.completedTaskCount)} از ${PersianDigits.format(statistics.totalTaskCount)} وظیفه")
        }
    }
    if (statistics.subjectStudySeconds.isNotEmpty()) {
        DarsYarSurface(modifier = Modifier.fillMaxWidth(), containerColor = colors.surfaceContainerHigh) {
            Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing)) {
                DarsYarSectionTitle("زمان مطالعه به تفکیک درس")
                subjectTotals.forEach { (subject, seconds) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(subject, color = colors.onSurface)
                        Text(seconds.toStudyDurationLabel(), color = colors.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
    DarsYarSurface(modifier = Modifier.fillMaxWidth(), containerColor = colors.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
            DarsYarSectionTitle("تاریخچهٔ مطالعه")
            if (recentRecords.isEmpty()) Text("هنوز سابقه‌ای از تایمر مطالعه ثبت نشده است.", color = colors.onSurfaceVariant)
            else recentRecords.forEach { record ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing)) {
                        Text(record.subject.ifBlank { "عمومی" }, fontWeight = FontWeight.Medium)
                        val date = JalaliDate.formatIsoDateKey(record.dateKey)
                        val time = if (record.startedAtEpochMillis > 0L) Instant.ofEpochMilli(record.startedAtEpochMillis)
                            .atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm")) else ""
                        Text(PersianDigits.toPersianDigits(listOf(date, time).filter(String::isNotBlank).joinToString(" · ")),
                            style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    Text(record.durationSeconds.toLong().toStudyDurationLabel(), color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    ExamPerformanceCard(examSummary)
    Text(
        "زمان مطالعه‌شده از سوابق واقعی تایمر محاسبه می‌شود و از جلسات برنامه‌ریزی‌شده جداست.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )
}

}

@Composable
private fun ExamPerformanceCard(summary: com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceSummary) {
    val colors = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        containerColor = colors.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing)) {
            DarsYarSectionTitle("عملکرد آزمون‌ها")
            if (summary.scoredAttemptCount == 0) {
                Text("هنوز نتیجهٔ دارای درصد برای نمایش آمار ثبت نشده است.", color = colors.onSurfaceVariant)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
                    ExamMetric("میانگین", summary.averagePercentage, Modifier.weight(1f))
                    ExamMetric("بهترین", summary.bestPercentage, Modifier.weight(1f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
                        Text("تعداد نتایج", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                        Text(
                            PersianDigits.format(summary.attemptCount),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                        )
                    }
                }
                Text(
                    "${PersianDigits.format(summary.scoredAttemptCount)} نتیجه از ${PersianDigits.format(summary.attemptCount)} آزمون دارای درصد معتبر است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExamMetric(label: String, percentage: Double?, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            percentage?.let { "${PersianDigits.format(it.roundToInt())}٪" } ?: "—",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun MetricCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    DarsYarSurface(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(DarsYarTokens.cardContentPadding), verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
        Canvas(Modifier.size(9.dp)) { drawCircle(color = color, radius = size.minDimension / 2) }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgressLine(label: String, value: Double, detail: String) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontWeight = FontWeight.Medium)
            Text("${PersianDigits.format((value * 100).toInt())}٪", color = progressColor, fontWeight = FontWeight.Bold)
        }
        Canvas(
            Modifier.fillMaxWidth().height(8.dp).semantics {
                contentDescription = "$label: ${PersianDigits.format((value * 100).roundToInt().coerceIn(0, 100))} درصد؛ $detail"
            },
        ) {
            drawRoundRect(color = trackColor, cornerRadius = CornerRadius(size.height / 2))
            drawRoundRect(
                color = progressColor,
                size = Size(size.width * value.toFloat().coerceIn(0f, 1f), size.height),
                cornerRadius = CornerRadius(size.height / 2),
            )
        }
        Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun DrawScope.drawWeeklyBars(
    dailyTotals: List<DailyStudyTotal>,
    plannedColor: androidx.compose.ui.graphics.Color,
    completedColor: androidx.compose.ui.graphics.Color,
    gridColor: androidx.compose.ui.graphics.Color,
) {
    val maxValue = dailyTotals.maxOfOrNull { maxOf(it.plannedMinutes, it.actualMinutes) }?.coerceAtLeast(1) ?: 1
    val baseline = size.height - 8.dp.toPx()
    val chartHeight = baseline - 8.dp.toPx()
    repeat(3) { line ->
        val y = baseline - chartHeight * (line + 1) / 3f
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
    }
    val slotWidth = size.width / 7f
    val barWidth = slotWidth * 0.28f
    dailyTotals.forEachIndexed { index, day ->
        val centerX = size.width - slotWidth * (index + 0.5f)
        val plannedHeight = chartHeight * day.plannedMinutes / maxValue.toFloat()
        val completedHeight = chartHeight * day.actualMinutes / maxValue.toFloat()
        drawRoundRect(plannedColor, Offset(centerX - barWidth / 2, baseline - plannedHeight), Size(barWidth, plannedHeight.coerceAtLeast(0f)), CornerRadius(barWidth / 2))
        drawRoundRect(completedColor, Offset(centerX - barWidth / 2, baseline - completedHeight), Size(barWidth, completedHeight.coerceAtLeast(0f)), CornerRadius(barWidth / 2))
    }
}

private fun Long.toStudyDurationLabel(): String =
    if (this < 60L) PersianDigits.format(this.toInt()) + " ثانیه"
    else (this / 60L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt().toHourMinuteLabel() + if (this % 60L == 0L) "" else " و " + PersianDigits.format((this % 60L).toInt()) + " ثانیه"

private fun Int.toHourMinuteLabel(): String =
    if (this < 60) "${PersianDigits.format(this)} دقیقه" else "${PersianDigits.format(this / 60)} ساعت و ${PersianDigits.format(this % 60)} دقیقه"

private fun java.time.DayOfWeek.persianShortName(): String = when (this) {
    java.time.DayOfWeek.SATURDAY -> "ش"
    java.time.DayOfWeek.SUNDAY -> "ی"
    java.time.DayOfWeek.MONDAY -> "د"
    java.time.DayOfWeek.TUESDAY -> "س"
    java.time.DayOfWeek.WEDNESDAY -> "چ"
    java.time.DayOfWeek.THURSDAY -> "پ"
    java.time.DayOfWeek.FRIDAY -> "ج"
}
