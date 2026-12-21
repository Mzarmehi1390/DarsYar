package com.mzarmehi1390.darsyar.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectResolver
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectVisual
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val searchFilters = listOf(
    SearchFilter.All to "همه",
    SearchFilter.Tasks to "وظایف",
    SearchFilter.Sessions to "جلسه‌ها",
    SearchFilter.ExamSheets to "آزمون‌ها",
    SearchFilter.ExamResults to "نتایج",
    SearchFilter.Flashcards to "فلش‌کارت‌ها",
)

@Composable
fun GlobalSearchScreen(
    viewModel: GlobalSearchViewModel,
    onBack: () -> Unit,
    onOpenTask: (String) -> Unit,
    onOpenPlannerDate: (String) -> Unit,
    onOpenExamSheet: (String) -> Unit,
    onOpenExamResult: (String) -> Unit,
    onOpenFlashcardDeck: (String) -> Unit,
) {
    val data by viewModel.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf(SearchFilter.All.name) }
    val filter = SearchFilter.entries.firstOrNull { it.name == filterName } ?: SearchFilter.All
    val results = remember(
        data.tasks,
        data.sessions,
        data.examSheets,
        data.examResults,
        data.flashcardDecks,
        data.flashcards,
        query,
        filter,
    ) {
        GlobalSearchEngine.search(
            query = query,
            filter = filter,
            tasks = data.tasks,
            sessions = data.sessions,
            examSheets = data.examSheets,
            examResults = data.examResults,
            flashcardDecks = data.flashcardDecks,
            flashcards = data.flashcards,
        )
    }
    val flashcardDeckSubjects = remember(data.flashcardDecks) {
        data.flashcardDecks.associate { deck -> deck.id to deck.subject }
    }
    val recentQueries = data.recentQueries

    LaunchedEffect(query) {
        if (query.isBlank()) return@LaunchedEffect
        delay(800)
        viewModel.recordSearch(query)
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
        SearchTopBar(
            query = query,
            onQueryChange = { query = it },
            onSearchSubmitted = { viewModel.recordSearch(query) },
            resultCount = results.totalCount,
            onBack = onBack,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            items(searchFilters, key = { it.first.name }) { (filterOption, label) ->
                DarsYarClayChip(
                    label = label,
                    selected = filter == filterOption,
                    onClick = { filterName = filterOption.name },
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .testTag("darsyar_global_search_results"),
            contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
        ) {
            when {
                data.isLoading -> item(key = "loading") {
                    DarsYarLoadingPanel(
                        Modifier.fillMaxWidth().padding(top = DarsYarTokens.cardContentPadding),
                    )
                }
                data.errorMessage != null -> item(key = "error") {
                    SearchErrorCard(data.errorMessage.orEmpty())
                }
                query.isBlank() -> if (recentQueries.isNotEmpty()) {
                    item(key = "recent-searches") {
                        RecentSearchesCard(
                            queries = recentQueries,
                            onSelect = { recent ->
                                query = recent
                                viewModel.recordSearch(recent)
                            },
                            onRemove = viewModel::removeRecentSearch,
                            onClearAll = viewModel::clearRecentSearches,
                        )
                    }
                } else {
                    item(key = "prompt") {
                        SearchEmptyState(
                            title = "چه چیزی را جست‌وجو می‌کنی؟",
                            subtitle = "عنوان، درس، نام آزمون یا تاریخ را بنویس.",
                        )
                    }
                }
                results.totalCount == 0 -> item(key = "empty") {
                    SearchEmptyState(
                        title = "چیزی پیدا نشد",
                        subtitle = "عبارت دیگری را امتحان کن یا فیلتر را تغییر بده.",
                    )
                }
                else -> {
                    if (results.tasks.isNotEmpty()) {
                        item(key = "tasks-heading") {
                            DarsYarSectionHeader(
                                title = "وظایف",
                                detail = "${PersianDigits.format(results.tasks.size)} نتیجه",
                            )
                        }
                        items(results.tasks, key = { "task-${it.id}" }) { task ->
                            val subjectArt = DarsYarSubjectResolver.resolve(task.subject)
                            SearchResultCard(
                                title = task.title,
                                meta = listOf(
                                    subjectArt.icon to task.subject.ifBlank { "بدون درس مشخص" },
                                    DarsYarClayIcon.Planner to (task.dueDate?.let {
                                        "سررسید: ${formatSearchDateKey(it)}"
                                    } ?: "بدون تاریخ سررسید"),
                                ),
                                leading = {
                                    DarsYarSubjectVisual(
                                        subject = task.subject,
                                        size = 44.dp,
                                        art = subjectArt,
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenTask(task.id)
                                },
                            )
                        }
                    }
                    if (results.sessions.isNotEmpty()) {
                        item(key = "sessions-heading") {
                            DarsYarSectionHeader(
                                title = "جلسه‌ها",
                                detail = "${PersianDigits.format(results.sessions.size)} نتیجه",
                            )
                        }
                        items(results.sessions, key = { "session-${it.id}" }) { session ->
                            val subjectArt = DarsYarSubjectResolver.resolve(session.subject)
                            val dateLabel = session.scheduledDate?.let(::formatSearchDateKey)
                                ?: weekdayLabel(session.weekday)
                            SearchResultCard(
                                title = session.title,
                                meta = listOf(
                                    subjectArt.icon to session.subject.ifBlank { "بدون درس مشخص" },
                                    DarsYarClayIcon.Planner to dateLabel,
                                    DarsYarClayIcon.FocusTimer to formatSearchTime(session.startMinutes),
                                ),
                                leading = {
                                    DarsYarSubjectVisual(
                                        subject = session.subject,
                                        size = 44.dp,
                                        art = subjectArt,
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenPlannerDate(plannerTargetDateIso(session))
                                },
                            )
                        }
                    }
                    if (results.examSheets.isNotEmpty()) {
                        item(key = "sheets-heading") {
                            DarsYarSectionHeader(
                                title = "آزمون‌ها",
                                detail = "${PersianDigits.format(results.examSheets.size)} نتیجه",
                            )
                        }
                        items(results.examSheets, key = { "sheet-${it.id}" }) { sheet ->
                            SearchResultCard(
                                title = sheet.name,
                                meta = listOf(
                                    DarsYarClayIcon.Exams to
                                        "${PersianDigits.format(sheet.questionCount)} سؤال",
                                    DarsYarClayIcon.Planner to examSheetScheduleLabel(sheet),
                                ),
                                leading = {
                                    DarsYarClayIconWell(
                                        icon = DarsYarClayIcon.Exams,
                                        size = 44.dp,
                                        containerColor = if (sheet.isCompleted) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        },
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenExamSheet(sheet.id)
                                },
                            )
                        }
                    }
                    if (results.examResults.isNotEmpty()) {
                        item(key = "results-heading") {
                            DarsYarSectionHeader(
                                title = "نتایج",
                                detail = "${PersianDigits.format(results.examResults.size)} نتیجه",
                            )
                        }
                        items(results.examResults, key = { "result-${it.id}" }) { result ->
                            SearchResultCard(
                                title = result.examName,
                                meta = listOf(
                                    DarsYarClayIcon.Progress to examResultPercentageLabel(result),
                                    DarsYarClayIcon.Planner to formatSearchInstant(result.completedAt),
                                ),
                                leading = {
                                    DarsYarClayIconWell(
                                        icon = DarsYarClayIcon.Review,
                                        size = 44.dp,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenExamResult(result.id)
                                },
                            )
                        }
                    }
                    if (results.flashcardDecks.isNotEmpty()) {
                        item(key = "decks-heading") {
                            DarsYarSectionHeader(
                                title = "دسته‌های فلش‌کارت",
                                detail = "${PersianDigits.format(results.flashcardDecks.size)} نتیجه",
                            )
                        }
                        items(results.flashcardDecks, key = { "deck-${it.id}" }) { deck ->
                            val subjectArt = DarsYarSubjectResolver.resolve(deck.subject)
                            SearchResultCard(
                                title = deck.subject,
                                meta = listOf(
                                    subjectArt.icon to "دستهٔ فلش‌کارت",
                                    DarsYarClayIcon.Reminder to deckReviewLabel(deck),
                                ),
                                leading = {
                                    DarsYarSubjectVisual(
                                        subject = deck.subject,
                                        size = 44.dp,
                                        art = subjectArt,
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenFlashcardDeck(deck.id)
                                },
                            )
                        }
                    }
                    if (results.flashcards.isNotEmpty()) {
                        item(key = "flashcards-heading") {
                            DarsYarSectionHeader(
                                title = "کارت‌های فلش‌کارت",
                                detail = "${PersianDigits.format(results.flashcards.size)} نتیجه",
                            )
                        }
                        items(results.flashcards, key = { "card-${it.id}" }) { card ->
                            val deckSubject = flashcardDeckSubjects[card.deckId].orEmpty()
                            val subjectArt = DarsYarSubjectResolver.resolve(deckSubject)
                            SearchResultCard(
                                title = card.question,
                                meta = listOf(
                                    subjectArt.icon to deckSubject.ifBlank { "دستهٔ نامشخص" },
                                    DarsYarClayIcon.Flashcards to if (card.known) {
                                        "بلدم"
                                    } else {
                                        "برای مرور"
                                    },
                                ),
                                leading = {
                                    DarsYarSubjectVisual(
                                        subject = deckSubject,
                                        size = 44.dp,
                                        art = subjectArt,
                                    )
                                },
                                onClick = {
                                    viewModel.recordSearch(query)
                                    onOpenFlashcardDeck(card.deckId)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmitted: () -> Unit,
    resultCount: Int,
    onBack: () -> Unit,
) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarBackAction(onBack)
                Text(
                    text = "جست‌وجو",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(999.dp),
                            containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                            depth = DarsYarClayDepth.Recessed,
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "${PersianDigits.format(resultCount)} نتیجه",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.primary,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            DarsYarClayTextField(
                value = query,
                onValueChange = onQueryChange,
                label = "جست‌وجوی سراسری",
                placeholder = "عنوان، درس، آزمون یا تاریخ...",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmitted() }),
                leadingIcon = {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Search,
                        contentDescription = null,
                        size = 24.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                },
            )
        }
    }
}

@Composable
private fun RecentSearchesCard(
    queries: List<String>,
    onSelect: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearAll: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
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
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Search,
                    size = 38.dp,
                    containerColor = scheme.secondaryContainer,
                )
                Text(
                    text = "جست‌وجوهای اخیر",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                DarsYarClayTextButton(
                    text = "پاک کردن همه",
                    onClick = onClearAll,
                )
            }
            queries.forEach { recent ->
                RecentSearchRow(
                    query = recent,
                    onClick = { onSelect(recent) },
                    onRemove = { onRemove(recent) },
                )
            }
        }
    }
}

@Composable
private fun RecentSearchRow(
    query: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarPressFeedback(interactionSource, pressedScale = 0.98f)
            .darsYarClaySurface(
                shape = RoundedCornerShape(20.dp),
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
                depth = DarsYarClayDepth.Recessed,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
    ) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Search,
            contentDescription = null,
            size = 20.dp,
            tint = scheme.primary,
            accent = scheme.secondary,
        )
        Text(
            text = query,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = scheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        DarsYarIconButton(
            description = "حذف جست‌وجوی $query",
            onClick = onRemove,
        ) {
            DarsYarClayIcon(
                icon = DarsYarClayIcon.Minus,
                contentDescription = null,
                size = 18.dp,
                tint = scheme.onSurfaceVariant,
                accent = scheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchResultCard(
    title: String,
    meta: List<Pair<DarsYarClayIcon, String>>,
    leading: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarPressFeedback(interactionSource, pressedScale = 0.98f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {},
        cornerRadius = 24.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            leading()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                ) {
                    meta.forEach { (icon, label) ->
                        SearchMetaPill(icon = icon, label = label)
                    }
                }
            }
            SearchTrailingChevron()
        }
    }
}

@Composable
private fun SearchMetaPill(icon: DarsYarClayIcon, label: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = scheme.surfaceContainerHigh,
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DarsYarClayIcon(
            icon = icon,
            contentDescription = null,
            size = 15.dp,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun SearchTrailingChevron() {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(32.dp)
            .darsYarClaySurface(
                shape = RoundedCornerShape(16.dp),
                containerColor = scheme.surfaceContainerHigh,
                depth = DarsYarClayDepth.Raised,
                elevation = 1.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SearchEmptyState(title: String, subtitle: String) {
    val scheme = MaterialTheme.colorScheme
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
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(36.dp),
                        containerColor = scheme.secondaryContainer.copy(alpha = 0.72f),
                        depth = DarsYarClayDepth.Recessed,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Search,
                    contentDescription = null,
                    size = 84.dp,
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SearchErrorCard(message: String) {
    val scheme = MaterialTheme.colorScheme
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

private fun formatSearchDateKey(value: String): String = runCatching {
    JalaliDate.fromGregorian(LocalDate.parse(value)).toDisplayString()
}.getOrDefault(value).let(PersianDigits::toPersianDigits)

private fun formatSearchInstant(value: String): String {
    val local = ExamHistoryDateTime.parseInstant(value)
        ?.atZone(ZoneId.systemDefault())
        ?: return value
    val date = JalaliDate.fromGregorian(local.toLocalDate()).toDisplayString()
    val time = "%02d:%02d".format(local.hour, local.minute)
    return PersianDigits.toPersianDigits("$date $time")
}

private fun formatSearchTime(minutes: Int): String =
    PersianDigits.toPersianDigits("%02d:%02d".format(minutes / 60, minutes % 60))

private fun weekdayLabel(weekday: Int): String = weekdayNames.getOrElse(weekday) { "روز نامشخص" }

private fun plannerTargetDateIso(session: StudySession): String {
    val scheduled = PlannerCalendar.parseDateKey(session.scheduledDate)
    if (scheduled != null) return PlannerCalendar.dateKey(scheduled)
    val weekday = session.weekday.takeIf { it in 0..6 } ?: 0
    return PlannerCalendar.dateKey(
        PlannerCalendar.dateForWeekday(
            PlannerCalendar.startOfWeek(LocalDate.now()),
            weekday,
        ),
    )
}

private fun examSheetScheduleLabel(sheet: ExamSheet): String {
    val scheduledDate = sheet.scheduledDate
    return when {
        scheduledDate != null -> "زمان‌بندی: ${formatSearchDateKey(scheduledDate)}"
        sheet.isCompleted -> "آزمون پایان‌یافته"
        else -> "بدون زمان‌بندی"
    }
}

private fun examResultPercentageLabel(result: ExamResult): String =
    result.percentage?.let { percentage ->
        "درصد: ${PersianDigits.toPersianDigits("${percentage.roundToInt()}٪")}"
    } ?: "بدون کلید"

private fun deckReviewLabel(deck: FlashcardDeck): String =
    deck.reviewDate?.let { "مرور: ${formatSearchDateKey(it)}" } ?: "بدون زمان‌بندی مرور"

private val weekdayNames = listOf(
    "یکشنبه",
    "دوشنبه",
    "سه‌شنبه",
    "چهارشنبه",
    "پنجشنبه",
    "جمعه",
    "شنبه",
)
