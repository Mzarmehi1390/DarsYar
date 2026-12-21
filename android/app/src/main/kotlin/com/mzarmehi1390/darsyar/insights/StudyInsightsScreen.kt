package com.mzarmehi1390.darsyar.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectVisual
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun StudyInsightsScreen(
    viewModel: StudyInsightsViewModel,
    onBack: () -> Unit,
) {
    val data by viewModel.uiState.collectAsStateWithLifecycle()
    var rangeName by rememberSaveable { mutableStateOf(InsightsRange.Week.name) }
    val range = InsightsRange.entries.firstOrNull { it.name == rangeName } ?: InsightsRange.Week
    val today = LocalDate.now()
    val insights = remember(
        data.records,
        data.tasks,
        data.examResults,
        data.weeklyGoalMinutes,
        range,
        today,
    ) {
        StudyInsightsEngine.calculate(
            records = data.records,
            tasks = data.tasks,
            examResults = data.examResults,
            range = range,
            today = today,
            weeklyGoalMinutes = data.weeklyGoalMinutes,
        )
    }
    val flashcardMastery = remember(data.flashcardDecks, data.flashcards, today) {
        FlashcardMasteryEngine.calculate(
            decks = data.flashcardDecks,
            cards = data.flashcards,
            today = today,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = DarsYarTokens.pageHorizontalPadding,
                vertical = DarsYarTokens.pageVerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        InsightsTopBar(onBack = onBack)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            items(InsightsRange.entries, key = { it.name }) { option ->
                DarsYarClayChip(
                    label = option.label(),
                    selected = range == option,
                    onClick = { rangeName = option.name },
                    semanticLabel = "بازهٔ ${option.label()}",
                )
            }
        }
        when {
            data.isLoading -> DarsYarLoadingPanel(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            data.errorMessage != null -> InsightsErrorState(
                message = data.errorMessage.orEmpty(),
                modifier = Modifier.weight(1f),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("darsyar_study_insights"),
                contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                item(key = "flashcard-mastery") {
                    FlashcardMasteryCard(mastery = flashcardMastery)
                }
                if (!insights.hasHistory) {
                    item(key = "history-empty") {
                        InsightsEmptyState(
                            hasWeeklyGoal = insights.weeklyGoalMinutes != null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    item(key = "summary") { InsightsSummaryCard(insights = insights) }
                    if (insights.subjects.isNotEmpty()) {
                        item(key = "subjects") { SubjectBreakdownCard(insights = insights) }
                        if (insights.weeks.isNotEmpty()) {
                            item(key = "weeks") { WeeklyBreakdownCard(insights = insights) }
                        }
                    } else {
                        item(key = "study-empty") {
                            InsightsCalmSectionCard(
                                title = "مطالعه در این بازه",
                                message = "در این بازه هنوز مطالعه‌ای ثبت نشده است.",
                                icon = DarsYarClayIcon.FocusTimer,
                            )
                        }
                    }
                    if (insights.examScores.isNotEmpty()) {
                        item(key = "exam-trend") { ExamTrendCard(insights = insights) }
                    } else {
                        item(key = "exam-empty") {
                            InsightsCalmSectionCard(
                                title = "روند نتایج آزمون",
                                message = "در این بازه نتیجهٔ آزمونی با درصد ثبت نشده است.",
                                icon = DarsYarClayIcon.Exams,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardMasteryCard(mastery: FlashcardMastery) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("darsyar_flashcard_mastery")
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = DarsYarClayIcon.Flashcards,
                title = "تسلط بر فلش‌کارت‌ها",
                subtitle = "پیشرفت کارت‌ها و دسته‌های نیازمند مرور",
                containerColor = scheme.tertiaryContainer,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                SummaryMetricTile(
                    label = "دسته‌های فلش‌کارت",
                    value = PersianDigits.format(mastery.deckCount),
                    detail = if (mastery.deckCount == 0) "هنوز دسته‌ای نساخته‌ای" else "همهٔ دسته‌ها",
                    modifier = Modifier.weight(1f),
                )
                SummaryMetricTile(
                    label = "دسته‌های نیازمند مرور",
                    value = PersianDigits.format(mastery.dueDeckCount),
                    detail = "امروز یا عقب‌افتاده",
                    modifier = Modifier.weight(1f),
                )
            }
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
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
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Text(
                            text = "کارت‌های بلد هستم",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${PersianDigits.format(mastery.knownCardCount)} از " +
                                PersianDigits.format(mastery.totalCardCount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = scheme.primary,
                            maxLines = 2,
                            textAlign = TextAlign.End,
                        )
                    }
                    if (mastery.totalCardCount > 0) {
                        DarsYarClayProgress(
                            progress = mastery.knownFraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = "کارت‌های بلد هستم: " +
                                        "${PersianDigits.format(mastery.knownCardCount)} از " +
                                        PersianDigits.format(mastery.totalCardCount)
                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                        mastery.knownFraction,
                                        0f..1f,
                                    )
                                },
                            height = 10.dp,
                            containerColor = scheme.surfaceContainerHighest,
                            contentColor = scheme.tertiary,
                        )
                    } else {
                        Text(
                            text = "هنوز کارتی در دسته‌ها نیست.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsTopBar(onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(28.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.primary.copy(alpha = 0.20f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarBackAction(onBack)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Text(
                    text = "بینش مطالعه",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "خلاصهٔ مطالعه، وظایف و آزمون‌ها",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Insights,
                size = 44.dp,
                containerColor = scheme.secondaryContainer,
            )
        }
    }
}

@Composable
private fun InsightsSummaryCard(insights: StudyInsights) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 30.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Floating,
        elevation = DarsYarTokens.clayFloatingElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = DarsYarClayIcon.Insights,
                title = "خلاصهٔ مطالعه",
                subtitle = "بازهٔ ${insights.range.label()}",
                containerColor = scheme.primaryContainer,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                SummaryMetricTile(
                    label = "مجموع مطالعه",
                    value = formatStudyMinutes(insights.totalStudyMinutes),
                    detail = insights.range.label(),
                    modifier = Modifier.weight(1f),
                )
                SummaryMetricTile(
                    label = "وظایف انجام‌شده",
                    value = "${PersianDigits.format(insights.completedTaskCount)} از " +
                        PersianDigits.format(insights.totalTaskCount),
                    detail = if (insights.hasTasks) {
                        "${PersianDigits.format(insights.taskCompletionPercent)}٪ تکمیل"
                    } else {
                        "بدون وظیفه"
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Recessed,
                elevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DarsYarTokens.compactCardContentPadding),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    if (insights.weeklyGoalMinutes == null) {
                        Text(
                            text = "هدف هفتگی تنظیم نشده است.",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "این هفته ${PersianDigits.format(insights.weeklyStudiedMinutes)} دقیقه مطالعه شده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        ) {
                            Text(
                                text = "پیشرفت هدف هفتگی",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${PersianDigits.format(insights.weeklyGoalPercent)}٪",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.primary,
                                maxLines = 2,
                            )
                        }
                        DarsYarClayProgress(
                            progress = insights.weeklyGoalProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = "پیشرفت هدف هفتگی"
                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                        insights.weeklyGoalProgress,
                                        0f..1f,
                                    )
                                },
                            height = 10.dp,
                        )
                        Text(
                            text = "${PersianDigits.format(insights.weeklyStudiedMinutes)} دقیقه از " +
                                "${PersianDigits.format(insights.weeklyGoalMinutes)} دقیقه در این هفته",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier,
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
        depth = DarsYarClayDepth.Recessed,
        elevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SubjectBreakdownCard(insights: StudyInsights) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = DarsYarClayIcon.SubjectGeneral,
                title = "مطالعه به تفکیک درس",
                subtitle = "مجموع ${formatStudyMinutes(insights.totalStudyMinutes)} در ${insights.range.label()}",
                containerColor = scheme.secondaryContainer,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                insights.subjects.forEach { subject ->
                    SubjectInsightRow(subject)
                }
            }
        }
    }
}

@Composable
private fun SubjectInsightRow(subject: SubjectStudyInsight) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarSubjectVisual(
            subject = subject.subject,
            size = 40.dp,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            ) {
                Text(
                    text = subject.subject,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${PersianDigits.format(subject.minutes)} دقیقه",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                )
            }
            DarsYarClayProgress(
                progress = subject.barFraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "${subject.subject}: " +
                            "${PersianDigits.format(subject.minutes)} دقیقه، " +
                            "${PersianDigits.format(subject.sharePercent)} درصد"
                        progressBarRangeInfo = ProgressBarRangeInfo(subject.barFraction, 0f..1f)
                    },
                height = 10.dp,
                containerColor = scheme.surfaceContainerHighest,
                contentColor = scheme.primary,
            )
            Text(
                text = "${PersianDigits.format(subject.sharePercent)}٪ از مطالعهٔ این بازه",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeeklyBreakdownCard(insights: StudyInsights) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = DarsYarClayIcon.Planner,
                title = "مطالعه به تفکیک هفته",
                subtitle = "روند ${PersianDigits.format(insights.weeks.size)} هفتهٔ اخیر در این بازه",
                containerColor = scheme.secondaryContainer,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                insights.weeks.forEach { week ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.smallContentSpacing,
                            ),
                        ) {
                            Text(
                                text = "هفتهٔ ${formatJalaliDate(week.weekStart)}",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${PersianDigits.format(week.minutes)} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.secondary,
                                maxLines = 2,
                                textAlign = TextAlign.End,
                            )
                        }
                        DarsYarClayProgress(
                            progress = week.barFraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = "هفتهٔ ${formatJalaliDate(week.weekStart)}: " +
                                        "${PersianDigits.format(week.minutes)} دقیقه"
                                    progressBarRangeInfo = ProgressBarRangeInfo(week.barFraction, 0f..1f)
                                },
                            height = 9.dp,
                            containerColor = scheme.surfaceContainerHighest,
                            contentColor = scheme.secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamTrendCard(insights: StudyInsights) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = DarsYarClayIcon.Exams,
                title = "روند نتایج آزمون",
                subtitle = "آخرین ${PersianDigits.format(insights.examScores.size)} نتیجه در ${insights.range.label()}",
                containerColor = scheme.tertiaryContainer,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                insights.examScores.forEach { exam ->
                    ExamScoreRow(exam)
                }
            }
        }
    }
}

@Composable
private fun ExamScoreRow(exam: ExamScoreInsight) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = DarsYarTokens.compactCardCornerRadius,
        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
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
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Exams,
                    size = 34.dp,
                    containerColor = scheme.tertiaryContainer.copy(alpha = 0.72f),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = exam.examName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatExamDate(exam.completedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${PersianDigits.format(exam.percentage.roundToInt())}٪",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.primary,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                )
            }
            DarsYarClayProgress(
                progress = exam.barFraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "${exam.examName}: " +
                            "${PersianDigits.format(exam.percentage.roundToInt())} درصد"
                        progressBarRangeInfo = ProgressBarRangeInfo(exam.barFraction, 0f..1f)
                    },
                height = 8.dp,
                containerColor = scheme.surfaceContainerHighest,
                contentColor = scheme.tertiary,
            )
        }
    }
}

@Composable
private fun InsightsCalmSectionCard(
    title: String,
    message: String,
    icon: DarsYarClayIcon,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            InsightsCardHeader(
                icon = icon,
                title = title,
                subtitle = null,
                containerColor = scheme.secondaryContainer,
            )
            Text(
                text = message,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun InsightsCardHeader(
    icon: DarsYarClayIcon,
    title: String,
    subtitle: String?,
    containerColor: androidx.compose.ui.graphics.Color,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = icon,
            size = 42.dp,
            containerColor = containerColor,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun InsightsEmptyState(
    hasWeeklyGoal: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarSurface(
            modifier = Modifier
                .fillMaxWidth()
                .darsYarEnterMotion(fromOffsetY = 12.dp, fromScale = 0.97f),
            cornerRadius = 28.dp,
            containerColor = scheme.surfaceContainerLow,
            depth = DarsYarClayDepth.Raised,
            elevation = DarsYarTokens.clayCardElevation,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .darsYarSurfaceBackground(
                            shape = RoundedCornerShape(36.dp),
                            containerColor = scheme.secondaryContainer.copy(alpha = 0.72f),
                            depth = DarsYarClayDepth.Recessed,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Insights,
                        contentDescription = null,
                        size = 84.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                Text(
                    text = "هنوز بینشی برای نمایش نیست",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "با ثبت اولین جلسهٔ مطالعه یا آزمون، خلاصهٔ پیشرفتت اینجا شکل می‌گیرد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (!hasWeeklyGoal) {
                    Text(
                        text = "هدف هفتگی تنظیم نشده است.",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightsErrorState(
    message: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = DarsYarTokens.compactCardCornerRadius,
            containerColor = scheme.errorContainer,
            depth = DarsYarClayDepth.Raised,
            elevation = DarsYarTokens.clayControlElevation,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DarsYarTokens.cardContentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Flag,
                    size = 38.dp,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                    tint = scheme.error,
                    accent = scheme.error,
                )
                Text(
                    text = message,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onErrorContainer,
                )
            }
        }
    }
}

private fun InsightsRange.label(): String = when (this) {
    InsightsRange.Week -> "این هفته"
    InsightsRange.Month -> "این ماه"
    InsightsRange.AllTime -> "همهٔ زمان‌ها"
}

private fun formatStudyMinutes(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val hours = safe / 60
    val remaining = safe % 60
    return when {
        hours == 0 -> "${PersianDigits.format(remaining)} دقیقه"
        remaining == 0 -> "${PersianDigits.format(hours)} ساعت"
        else -> "${PersianDigits.format(hours)} ساعت و " +
            "${PersianDigits.format(remaining)} دقیقه"
    }
}

private fun formatJalaliDate(date: LocalDate): String =
    PersianDigits.toPersianDigits(JalaliDate.fromGregorian(date).toDisplayString())

private fun formatExamDate(value: String): String {
    val date = ExamHistoryDateTime.parseInstant(value)
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDate()
        ?: return "بدون تاریخ"
    return "تاریخ: ${formatJalaliDate(date)}"
}
