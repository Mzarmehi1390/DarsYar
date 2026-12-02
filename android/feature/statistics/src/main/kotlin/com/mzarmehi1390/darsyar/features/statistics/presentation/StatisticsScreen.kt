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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mzarmehi1390.darsyar.core.graphics.AmbientGlassScene
import com.mzarmehi1390.darsyar.core.graphics.GlassMaterialSpec
import com.mzarmehi1390.darsyar.core.graphics.AmbientGlassSurface
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.features.statistics.domain.DailyStudyTotal
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceAnalytics
import com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceRecord
import com.mzarmehi1390.darsyar.features.statistics.domain.StudyStatistics
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun StatisticsScreen(
    sessions: List<StudySession>,
    tasks: List<StudyTask>,
    examResults: List<ExamPerformanceRecord> = emptyList(),
    today: LocalDate = LocalDate.now(),
) {
    val statistics = remember(sessions, tasks, today) {
        StudyStatistics.calculate(sessions, tasks, today)
    }
    val examSummary = remember(examResults) {
        ExamPerformanceAnalytics.summarize(examResults)
    }
    val colors = MaterialTheme.colorScheme
    AmbientGlassScene(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AmbientGlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("آمار مطالعه", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("گزارش عملکرد هفتهٔ جاری", color = colors.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("زمان برنامه‌ریزی", statistics.totalPlannedMinutes.toHourMinuteLabel(), Modifier.weight(1f))
            MetricCard("زمان مطالعه‌شده", statistics.totalCompletedMinutes.toHourMinuteLabel(), Modifier.weight(1f))
        }
        AmbientGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        spec = GlassMaterialSpec(tintAlpha = 0.11f, refractionStrength = 0.15f, specularIntensity = 0.10f, cornerRadiusDp = 24f),
        tintColor = colors.primary.copy(alpha = 0.24f),
        fallbackColor = colors.surfaceContainerHigh,
    ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("روند هفتگی مطالعه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot(colors.primary.copy(alpha = 0.35f), "برنامه‌ریزی‌شده")
                    LegendDot(colors.tertiary, "تکمیل‌شده")
                }
                Canvas(Modifier.fillMaxWidth().height(184.dp)) {
                    drawWeeklyBars(statistics.dailyTotals, colors.primary.copy(alpha = 0.22f), colors.tertiary, colors.outlineVariant)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    statistics.dailyTotals.forEach { day ->
                        Text(day.date.dayOfWeek.persianShortName(), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
        AmbientGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        spec = GlassMaterialSpec(tintAlpha = 0.11f, refractionStrength = 0.15f, specularIntensity = 0.10f, cornerRadiusDp = 24f),
        tintColor = colors.tertiary.copy(alpha = 0.24f),
        fallbackColor = colors.surfaceContainerHigh,
    ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("پیشرفت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                ProgressLine("تکمیل جلسات", statistics.completion, "${PersianDigits.format(statistics.totalCompletedMinutes)} از ${PersianDigits.format(statistics.totalPlannedMinutes)} دقیقه")
                ProgressLine("انجام وظایف", statistics.taskCompletion, "${PersianDigits.format(statistics.completedTaskCount)} از ${PersianDigits.format(statistics.totalTaskCount)} وظیفه")
            }
        }
        ExamPerformanceCard(examSummary)
        Text(
            "آمار مطالعه از جلسات و وظایف ذخیره‌شده و آمار آزمون از نتایج دارای درصد معتبر محاسبه می‌شود.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
    }
}

@Composable
private fun ExamPerformanceCard(summary: com.mzarmehi1390.darsyar.features.statistics.domain.ExamPerformanceSummary) {
    val colors = MaterialTheme.colorScheme
    AmbientGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        spec = GlassMaterialSpec(tintAlpha = 0.11f, refractionStrength = 0.15f, specularIntensity = 0.10f, cornerRadiusDp = 24f),
        tintColor = colors.primary.copy(alpha = 0.24f),
        fallbackColor = colors.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("عملکرد آزمون‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (summary.scoredAttemptCount == 0) {
                Text("هنوز نتیجهٔ دارای درصد برای نمایش آمار ثبت نشده است.", color = colors.onSurfaceVariant)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamMetric("میانگین", summary.averagePercentage, Modifier.weight(1f))
                    ExamMetric("بهترین", summary.bestPercentage, Modifier.weight(1f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    AmbientGlassSurface(
        modifier = modifier,
        spec = GlassMaterialSpec(tintAlpha = 0.10f, refractionStrength = 0.13f, specularIntensity = 0.09f, cornerRadiusDp = 20f),
        tintColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
        fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.size(9.dp)) { drawCircle(color = color, radius = size.minDimension / 2) }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgressLine(label: String, value: Double, detail: String) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontWeight = FontWeight.Medium)
            Text("${PersianDigits.format((value * 100).toInt())}٪", color = progressColor, fontWeight = FontWeight.Bold)
        }
        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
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
    val maxValue = dailyTotals.maxOfOrNull(DailyStudyTotal::plannedMinutes)?.coerceAtLeast(1) ?: 1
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
        val completedHeight = chartHeight * day.completedMinutes / maxValue.toFloat()
        drawRoundRect(plannedColor, Offset(centerX - barWidth / 2, baseline - plannedHeight), Size(barWidth, plannedHeight.coerceAtLeast(0f)), CornerRadius(barWidth / 2))
        drawRoundRect(completedColor, Offset(centerX - barWidth / 2, baseline - completedHeight), Size(barWidth, completedHeight.coerceAtLeast(0f)), CornerRadius(barWidth / 2))
    }
}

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
