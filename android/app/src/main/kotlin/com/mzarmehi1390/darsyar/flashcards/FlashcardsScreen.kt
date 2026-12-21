package com.mzarmehi1390.darsyar.flashcards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayChip
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayProgress
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarIconButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarLoadingPanel
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSubjectVisual
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardBulkEntry
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardBulkParser
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardDeckProgress
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardOperations
import java.time.LocalDate

@Composable
fun FlashcardsScreen(
    viewModel: FlashcardsViewModel,
    onBack: () -> Unit,
    openDeckId: String? = null,
    onOpenDeckHandled: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDeckId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDeck = state.decks.firstOrNull { it.id == selectedDeckId }
    var showNewDeckDialog by rememberSaveable { mutableStateOf(false) }
    var showAddCardDialog by rememberSaveable { mutableStateOf(false) }
    var showBulkAddCardsDialog by rememberSaveable { mutableStateOf(false) }
    var renamingDeck by remember { mutableStateOf<FlashcardDeck?>(null) }
    var deletingDeck by remember { mutableStateOf<FlashcardDeck?>(null) }
    var schedulingDeck by remember { mutableStateOf<FlashcardDeck?>(null) }
    var editingCard by remember { mutableStateOf<Flashcard?>(null) }
    var deletingCard by remember { mutableStateOf<Flashcard?>(null) }
    var reviewIndex by rememberSaveable(selectedDeckId) { mutableStateOf(0) }
    var revealed by rememberSaveable(selectedDeckId, reviewIndex) { mutableStateOf(false) }
    var isAnswering by remember(selectedDeckId) { mutableStateOf(false) }
    var answerError by remember(selectedDeckId) { mutableStateOf<String?>(null) }
    val deckCards = remember(state.cards, selectedDeckId) {
        selectedDeckId?.let { FlashcardOperations.cardsForDeck(state.cards, it) } ?: emptyList()
    }
    val deckProgress = remember(state.cards, selectedDeckId) {
        selectedDeckId?.let { FlashcardOperations.progress(it, state.cards) }
            ?: FlashcardDeckProgress()
    }

    LaunchedEffect(state.decks, selectedDeckId, state.isLoading) {
        if (selectedDeckId != null && selectedDeck == null && !state.isLoading) {
            selectedDeckId = null
            reviewIndex = 0
            revealed = false
            answerError = null
            isAnswering = false
        }
    }

    LaunchedEffect(openDeckId, state.decks, state.isLoading) {
        val requested = openDeckId ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect
        if (state.decks.any { it.id == requested }) {
            selectedDeckId = requested
            reviewIndex = 0
            revealed = false
            answerError = null
            isAnswering = false
        }
        onOpenDeckHandled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("darsyar_flashcards_screen")
            .padding(
                horizontal = DarsYarTokens.pageHorizontalPadding,
                vertical = DarsYarTokens.pageVerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        FlashcardsTopBar(
            onBack = {
                if (selectedDeck != null) {
                    selectedDeckId = null
                    answerError = null
                    isAnswering = false
                } else {
                    onBack()
                }
            },
        )
        when {
            state.isLoading -> DarsYarLoadingPanel(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            state.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                FlashcardsFeedback(
                    message = state.errorMessage.orEmpty(),
                    isError = true,
                )
            }
            selectedDeck != null -> FlashcardsDeckContent(
                deck = selectedDeck,
                cards = deckCards,
                progress = deckProgress,
                reviewIndex = reviewIndex.coerceAtMost(deckCards.size),
                revealed = revealed,
                isAnswering = isAnswering,
                answerError = answerError,
                onReveal = {
                    revealed = true
                    answerError = null
                },
                onAnswer = { known ->
                    val card = deckCards.getOrNull(reviewIndex)
                    if (card != null && !isAnswering) {
                        isAnswering = true
                        answerError = null
                        viewModel.setCardKnown(card, known) { result ->
                            isAnswering = false
                            if (result is FlashcardActionResult.Success) {
                                reviewIndex += 1
                                revealed = false
                            } else {
                                answerError = result.messageOrNull() ?: "ذخیرهٔ پاسخ ناموفق بود"
                            }
                        }
                    }
                },
                onReviewAgain = {
                    reviewIndex = 0
                    revealed = false
                    answerError = null
                    isAnswering = false
                },
                onBackToDecks = {
                    selectedDeckId = null
                    answerError = null
                    isAnswering = false
                },
                onAddCard = { showAddCardDialog = true },
                onAddBulkCards = { showBulkAddCardsDialog = true },
                onEditDeck = { renamingDeck = selectedDeck },
                onDeleteDeck = { deletingDeck = selectedDeck },
                onScheduleReview = { schedulingDeck = selectedDeck },
                onEditCard = { editingCard = it },
                onDeleteCard = { deletingCard = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            state.decks.isEmpty() -> LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("darsyar_flashcards_empty"),
                contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                item(key = "flashcards-empty") {
                    FlashcardsCalmState(
                        icon = DarsYarClayIcon.Flashcards,
                        title = "هنوز دسته‌ای نساختی",
                        subtitle = "اولین دستهٔ فلش‌کارت را با درس و چند کارت بساز.",
                        primaryButtonText = "ساخت دسته",
                        onPrimary = { showNewDeckDialog = true },
                        primaryDescription = "darsyar_flashcard_create_first_deck",
                        secondaryButtonText = null,
                        onSecondary = null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            else -> FlashcardsDeckList(
                decks = state.decks,
                cards = state.cards,
                onCreateDeck = { showNewDeckDialog = true },
                onOpenDeck = { deck ->
                    selectedDeckId = deck.id
                    reviewIndex = 0
                    revealed = false
                    isAnswering = false
                    answerError = null
                },
                onRenameDeck = { renamingDeck = it },
                onDeleteDeck = { deletingDeck = it },
                onScheduleReview = { schedulingDeck = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }

    if (showNewDeckDialog) {
        NewFlashcardDeckDialog(
            onDismiss = { showNewDeckDialog = false },
            onSave = { subject, onComplete ->
                viewModel.createDeck(subject) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    if (showAddCardDialog && selectedDeck != null) {
        AddFlashcardDialog(
            onDismiss = { showAddCardDialog = false },
            onSave = { question, answer, onComplete ->
                viewModel.addCard(selectedDeck.id, question, answer) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    if (showBulkAddCardsDialog && selectedDeck != null) {
        BulkAddFlashcardsDialog(
            deck = selectedDeck,
            onDismiss = { showBulkAddCardsDialog = false },
            onSave = { entries, onComplete ->
                viewModel.addCards(selectedDeck.id, entries) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    renamingDeck?.let { deck ->
        RenameFlashcardDeckDialog(
            deck = deck,
            onDismiss = { renamingDeck = null },
            onSave = { subject, onComplete ->
                viewModel.renameDeck(deck, subject) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    deletingDeck?.let { deck ->
        DeleteFlashcardDeckDialog(
            deck = deck,
            onDismiss = { deletingDeck = null },
            onConfirm = { onComplete ->
                viewModel.deleteDeck(deck.id) { result ->
                    if (result is FlashcardActionResult.Success && selectedDeckId == deck.id) {
                        selectedDeckId = null
                        reviewIndex = 0
                        revealed = false
                        answerError = null
                        isAnswering = false
                    }
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    schedulingDeck?.let { deck ->
        ScheduleDeckReviewDialog(
            deck = deck,
            onDismiss = { schedulingDeck = null },
            onSchedule = { date, onComplete ->
                viewModel.scheduleDeckReview(deck, date) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    editingCard?.let { card ->
        EditFlashcardDialog(
            card = card,
            onDismiss = { editingCard = null },
            onSave = { question, answer, onComplete ->
                viewModel.updateCard(card, question, answer) { result ->
                    onComplete(result.messageOrNull())
                }
            },
        )
    }

    deletingCard?.let { card ->
        DeleteFlashcardDialog(
            card = card,
            onDismiss = { deletingCard = null },
            onConfirm = { onComplete ->
                viewModel.deleteCard(card.id) { result ->
                    if (result is FlashcardActionResult.Success) {
                        val remaining = deckCards.count { it.id != card.id }
                        reviewIndex = if (remaining <= 0) {
                            0
                        } else {
                            reviewIndex.coerceAtMost(remaining - 1)
                        }
                        revealed = false
                    }
                    onComplete(result.messageOrNull())
                }
            },
        )
    }
}

@Composable
private fun FlashcardsTopBar(onBack: () -> Unit) {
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
                    text = "فلش‌کارت‌ها",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "مرور کارت‌های درسی",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Flashcards,
                size = 44.dp,
                containerColor = scheme.tertiaryContainer,
            )
        }
    }
}

@Composable
private fun FlashcardsDeckList(
    decks: List<FlashcardDeck>,
    cards: List<Flashcard>,
    onCreateDeck: () -> Unit,
    onOpenDeck: (FlashcardDeck) -> Unit,
    onRenameDeck: (FlashcardDeck) -> Unit,
    onDeleteDeck: (FlashcardDeck) -> Unit,
    onScheduleReview: (FlashcardDeck) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.testTag("darsyar_flashcard_decks"),
        contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
    ) {
        item(key = "new-deck") {
            DarsYarActionButton(
                text = "دستهٔ جدید",
                onClick = onCreateDeck,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_new_deck" },
            )
        }
        items(decks, key = { it.id }) { deck ->
            val progress = FlashcardOperations.progress(deck.id, cards)
            FlashcardDeckCard(
                deck = deck,
                progress = progress,
                onClick = { onOpenDeck(deck) },
                onRename = { onRenameDeck(deck) },
                onDelete = { onDeleteDeck(deck) },
                onScheduleReview = { onScheduleReview(deck) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlashcardDeckCard(
    deck: FlashcardDeck,
    progress: FlashcardDeckProgress,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onScheduleReview: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f),
        cornerRadius = 28.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.compactCardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .darsYarPressFeedback(interactionSource, pressedScale = 0.98f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics { contentDescription = "دستهٔ ${deck.subject}" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarSubjectVisual(
                    subject = deck.subject,
                    size = 52.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = deck.subject,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (progress.hasCards) {
                            "${PersianDigits.format(progress.totalCount)} کارت · " +
                                "${PersianDigits.format(progress.knownCount)} بلدم"
                        } else {
                            "هنوز کارتی ندارد"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            DarsYarClayProgress(
                progress = progress.fraction,
                height = 10.dp,
                containerColor = scheme.surfaceContainerHigh,
                contentColor = if (progress.allKnown) scheme.primary else scheme.secondary,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                DeckReviewPill(deck = deck)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarIconButton(
                    description = "زمان‌بندی مرور دستهٔ ${deck.subject}",
                    onClick = onScheduleReview,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Reminder,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                DarsYarIconButton(
                    description = "تغییر نام دستهٔ ${deck.subject}",
                    onClick = onRename,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Edit,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                DarsYarIconButton(
                    description = "حذف دستهٔ ${deck.subject}",
                    onClick = onDelete,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Delete,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.onSurfaceVariant,
                        accent = scheme.secondary,
                    )
                }
            }
        }
    }
}

/**
 * Calm review schedule marker: quiet glass pill for future dates and a soft
 * tertiary glass pill once the deck's review day is today or past.
 */
@Composable
private fun DeckReviewPill(deck: FlashcardDeck, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val today = LocalDate.now()
    val reviewDate = FlashcardOperations.reviewDate(deck)
    val due = FlashcardOperations.isReviewDue(deck, today)
    val isToday = due && deck.reviewDate == today.toString()
    val label = when {
        reviewDate == null -> "بدون زمان‌بندی مرور"
        isToday -> "نوبت مرور امروز"
        due -> "نوبت مرور رسیده"
        else -> "مرور: ${formatFlashcardReviewDate(reviewDate)}"
    }
    Row(
        modifier = modifier
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = if (due) {
                    scheme.tertiaryContainer.copy(alpha = 0.72f)
                } else {
                    scheme.surfaceContainerHigh
                },
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DarsYarClayIcon(
            icon = DarsYarClayIcon.Reminder,
            contentDescription = null,
            size = 16.dp,
            tint = if (due) scheme.tertiary else scheme.primary,
            accent = scheme.secondary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FlashcardsDeckContent(
    deck: FlashcardDeck,
    cards: List<Flashcard>,
    progress: FlashcardDeckProgress,
    reviewIndex: Int,
    revealed: Boolean,
    isAnswering: Boolean,
    answerError: String?,
    onReveal: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onReviewAgain: () -> Unit,
    onBackToDecks: () -> Unit,
    onAddCard: () -> Unit,
    onAddBulkCards: () -> Unit,
    onEditDeck: () -> Unit,
    onDeleteDeck: () -> Unit,
    onScheduleReview: () -> Unit,
    onEditCard: (Flashcard) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.testTag("darsyar_flashcard_review"),
        contentPadding = PaddingValues(bottom = darsYarPageBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
    ) {
        item(key = "deck-header") {
            FlashcardDeckHeader(
                deck = deck,
                progress = progress,
                onAddCard = onAddCard,
                onAddBulkCards = onAddBulkCards,
                onEditDeck = onEditDeck,
                onDeleteDeck = onDeleteDeck,
                onScheduleReview = onScheduleReview,
            )
        }
        when {
            cards.isEmpty() -> item(key = "deck-empty") {
                FlashcardsCalmState(
                    icon = DarsYarClayIcon.Flashcards,
                    title = "این دسته هنوز کارتی ندارد",
                    subtitle = "برای شروع مرور، اولین کارت را با پرسش و پاسخ اضافه کن.",
                    primaryButtonText = "افزودن کارت",
                    onPrimary = onAddCard,
                    primaryDescription = "darsyar_flashcard_empty_add_card",
                    secondaryButtonText = "بازگشت به دسته‌ها",
                    onSecondary = onBackToDecks,
                    secondaryDescription = "darsyar_flashcard_empty_back",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("darsyar_flashcard_deck_empty"),
                )
            }
            reviewIndex in cards.indices -> {
                val card = cards[reviewIndex]
                item(key = "review-${card.id}") {
                    key(card.id) {
                        FlashcardReviewCard(
                            card = card,
                            index = reviewIndex,
                            total = cards.size,
                            revealed = revealed,
                            isAnswering = isAnswering,
                            answerError = answerError,
                            onReveal = onReveal,
                            onAnswer = onAnswer,
                            onEditCard = { onEditCard(card) },
                            onDeleteCard = { onDeleteCard(card) },
                        )
                    }
                }
            }
            else -> item(key = "review-done") {
                FlashcardReviewDone(
                    progress = progress,
                    onReviewAgain = onReviewAgain,
                    onBackToDecks = onBackToDecks,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlashcardDeckHeader(
    deck: FlashcardDeck,
    progress: FlashcardDeckProgress,
    onAddCard: () -> Unit,
    onAddBulkCards: () -> Unit,
    onEditDeck: () -> Unit,
    onDeleteDeck: () -> Unit,
    onScheduleReview: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 30.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Floating,
        elevation = DarsYarTokens.clayFloatingElevation,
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
                DarsYarSubjectVisual(
                    subject = deck.subject,
                    size = 48.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = deck.subject,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (progress.hasCards) {
                            "${PersianDigits.format(progress.knownCount)} از " +
                                "${PersianDigits.format(progress.totalCount)} کارت را بلدی"
                        } else {
                            "هنوز کارتی ندارد"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            DarsYarClayProgress(
                progress = progress.fraction,
                height = 10.dp,
                containerColor = scheme.surfaceContainerHigh,
                contentColor = if (progress.allKnown) scheme.primary else scheme.secondary,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                DeckReviewPill(deck = deck)
            }
            DarsYarActionButton(
                text = "افزودن کارت",
                onClick = onAddCard,
                primary = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_add_card" },
            )
            DarsYarActionButton(
                text = "افزودن گروهی",
                onClick = onAddBulkCards,
                primary = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_bulk_add_cards" },
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.tightContentSpacing),
            ) {
                DarsYarClayTextButton(
                    text = "زمان‌بندی مرور",
                    onClick = onScheduleReview,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_flashcard_schedule_deck"
                    },
                )
                DarsYarClayTextButton(
                    text = "تغییر نام",
                    onClick = onEditDeck,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_flashcard_rename_deck"
                    },
                )
                DarsYarClayTextButton(
                    text = "حذف دسته",
                    onClick = onDeleteDeck,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_flashcard_delete_deck"
                    },
                )
            }
        }
    }
}

@Composable
private fun FlashcardReviewCard(
    card: Flashcard,
    index: Int,
    total: Int,
    revealed: Boolean,
    isAnswering: Boolean,
    answerError: String?,
    onReveal: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onEditCard: () -> Unit,
    onDeleteCard: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.985f),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Flashcards,
                    size = 42.dp,
                    containerColor = scheme.tertiaryContainer,
                )
                Text(
                    text = "کارت ${PersianDigits.format(index + 1)} از " +
                        PersianDigits.format(total),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                DarsYarIconButton(
                    description = "ویرایش کارت ${PersianDigits.format(index + 1)}",
                    onClick = onEditCard,
                    enabled = !isAnswering,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Edit,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.primary,
                        accent = scheme.secondary,
                    )
                }
                DarsYarIconButton(
                    description = "حذف کارت ${PersianDigits.format(index + 1)}",
                    onClick = onDeleteCard,
                    enabled = !isAnswering,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Delete,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.onSurfaceVariant,
                        accent = scheme.secondary,
                    )
                }
            }
            FlashcardTextPanel(
                label = "پرسش",
                text = card.question,
                labelColor = scheme.primary,
            )
            if (!revealed) {
                DarsYarActionButton(
                    text = "نشان دادن پاسخ",
                    onClick = onReveal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = "darsyar_flashcard_reveal" },
                )
            } else {
                FlashcardTextPanel(
                    label = "پاسخ",
                    text = card.answer,
                    labelColor = scheme.secondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        DarsYarTokens.compactContentSpacing,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DarsYarClayChip(
                        label = "بلدم",
                        selected = false,
                        onClick = { onAnswer(true) },
                        modifier = Modifier.weight(1f),
                        enabled = !isAnswering,
                        semanticLabel = "بلدم",
                    )
                    DarsYarClayChip(
                        label = "دوباره",
                        selected = false,
                        onClick = { onAnswer(false) },
                        modifier = Modifier.weight(1f),
                        enabled = !isAnswering,
                        semanticLabel = "دوباره",
                    )
                }
                if (isAnswering) {
                    Text(
                        text = "در حال ذخیره…",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            answerError?.let { message ->
                FlashcardsFeedback(message = message, isError = true)
            }
        }
    }
}

@Composable
private fun FlashcardTextPanel(
    label: String,
    text: String,
    labelColor: androidx.compose.ui.graphics.Color,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
        depth = DarsYarClayDepth.Recessed,
        elevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = labelColor,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = scheme.onSurface,
            )
        }
    }
}

@Composable
private fun FlashcardReviewDone(
    progress: FlashcardDeckProgress,
    onReviewAgain: () -> Unit,
    onBackToDecks: () -> Unit,
) {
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
                .padding(horizontal = 18.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            FlashcardIconWell()
            Text(
                text = "مرور این دسته تمام شد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (progress.allKnown) {
                    "همهٔ ${PersianDigits.format(progress.totalCount)} کارت را بلدی."
                } else {
                    "${PersianDigits.format(progress.knownCount)} از " +
                        "${PersianDigits.format(progress.totalCount)} کارت را بلدی؛ " +
                        "کارت‌های «دوباره» را دوباره مرور کن."
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            DarsYarClayProgress(
                progress = progress.fraction,
                height = 10.dp,
                containerColor = scheme.surfaceContainerHigh,
                contentColor = if (progress.allKnown) scheme.primary else scheme.secondary,
            )
            DarsYarActionButton(
                text = "مرور دوباره",
                onClick = onReviewAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_review_again" },
            )
            DarsYarClayTextButton(
                text = "بازگشت به دسته‌ها",
                onClick = onBackToDecks,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_back_to_decks" },
            )
        }
    }
}

@Composable
private fun FlashcardsCalmState(
    icon: DarsYarClayIcon,
    title: String,
    subtitle: String,
    primaryButtonText: String,
    onPrimary: () -> Unit,
    primaryDescription: String,
    secondaryButtonText: String?,
    onSecondary: (() -> Unit)?,
    modifier: Modifier = Modifier,
    secondaryDescription: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier,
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
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(36.dp),
                            containerColor = scheme.secondaryContainer.copy(alpha = 0.72f),
                            depth = DarsYarClayDepth.Recessed,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    DarsYarClayIcon(
                        icon = icon,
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                DarsYarActionButton(
                    text = primaryButtonText,
                    onClick = onPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = primaryDescription },
                )
                if (secondaryButtonText != null && onSecondary != null) {
                    DarsYarClayTextButton(
                        text = secondaryButtonText,
                        onClick = onSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (secondaryDescription != null) {
                                    Modifier.semantics {
                                        contentDescription = secondaryDescription
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardIconWell() {
    val scheme = MaterialTheme.colorScheme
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
            icon = DarsYarClayIcon.Flashcards,
            contentDescription = null,
            size = 84.dp,
            tint = scheme.primary,
            accent = scheme.secondary,
        )
    }
}

@Composable
private fun FlashcardsFeedback(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = DarsYarTokens.controlCornerRadius,
        containerColor = if (isError) {
            scheme.errorContainer
        } else {
            scheme.primaryContainer.copy(alpha = 0.36f)
        },
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayControlElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = if (isError) DarsYarClayIcon.Cross else DarsYarClayIcon.Check,
                size = 34.dp,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                tint = if (isError) scheme.error else scheme.primary,
                accent = if (isError) scheme.error else scheme.secondary,
            )
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isError) scheme.onErrorContainer else scheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FlashcardsDialogTitle(
    icon: DarsYarClayIcon,
    title: String,
    subtitle: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = icon,
            size = 42.dp,
            containerColor = scheme.tertiaryContainer,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let { line ->
                Text(
                    text = line,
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
private fun NewFlashcardDeckDialog(
    onDismiss: () -> Unit,
    onSave: (String, (String?) -> Unit) -> Unit,
) {
    var subject by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme
    val canSave = subject.trim().isNotBlank() && !isSaving

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_new_deck_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Flashcards,
                title = "دستهٔ جدید",
                subtitle = "ساخت دسته بر اساس درس",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = subject,
                    onValueChange = {
                        subject = it.take(FlashcardOperations.MAX_SUBJECT_LENGTH)
                    },
                    label = "درس دسته",
                    placeholder = "مثلاً ریاضی",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_deck_subject" },
                    enabled = !isSaving,
                    singleLine = true,
                )
                Text(
                    text = "کارت‌های این دسته با آیکون همان درس نمایش داده می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ساخت…" else "ساخت دسته",
                onClick = {
                    if (canSave) {
                        isSaving = true
                        errorMessage = null
                        onSave(subject) { error ->
                            isSaving = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_save_deck"
                },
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
}

@Composable
private fun AddFlashcardDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, (String?) -> Unit) -> Unit,
) {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme
    val canSave = question.trim().isNotBlank() &&
        answer.trim().isNotBlank() &&
        !isSaving

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_add_card_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Flashcards,
                title = "کارت جدید",
                subtitle = "پرسش و پاسخ را وارد کن",
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = question,
                    onValueChange = {
                        question = it.take(FlashcardOperations.MAX_CARD_TEXT_LENGTH)
                    },
                    label = "پرسش",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_question" },
                    enabled = !isSaving,
                    singleLine = false,
                )
                DarsYarClayTextField(
                    value = answer,
                    onValueChange = {
                        answer = it.take(FlashcardOperations.MAX_CARD_TEXT_LENGTH)
                    },
                    label = "پاسخ",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_answer" },
                    enabled = !isSaving,
                    singleLine = false,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ذخیره…" else "ذخیرهٔ کارت",
                onClick = {
                    if (canSave) {
                        isSaving = true
                        errorMessage = null
                        onSave(question, answer) { error ->
                            isSaving = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_save_card"
                },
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
}

@Composable
private fun BulkAddFlashcardsDialog(
    deck: FlashcardDeck,
    onDismiss: () -> Unit,
    onSave: (List<FlashcardBulkEntry>, (String?) -> Unit) -> Unit,
) {
    var rawText by rememberSaveable(deck.id) { mutableStateOf("") }
    var isPreviewing by rememberSaveable(deck.id) { mutableStateOf(false) }
    var removedLineNumbers by rememberSaveable(deck.id) {
        mutableStateOf<List<Int>>(emptyList())
    }
    var isSaving by rememberSaveable(deck.id) { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme
    val parsedEntries = remember(rawText) { FlashcardBulkParser.parse(rawText) }
    val entries = remember(parsedEntries, removedLineNumbers) {
        parsedEntries.filterNot { it.lineNumber in removedLineNumbers }
    }
    val canPreview = rawText.isNotBlank() && !isSaving
    val canSave = entries.isNotEmpty() && !isSaving

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_bulk_add_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Flashcards,
                title = "ورود گروهی کارت‌ها",
                subtitle = "برای دستهٔ ${deck.subject}",
            )
        },
        text = {
            if (isPreviewing) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = DarsYarTokens.dialogBodyMaxHeight)
                        .testTag("darsyar_flashcard_bulk_preview"),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    item(key = "bulk-preview-summary") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        ) {
                            Text(
                                text = "${PersianDigits.format(entries.size)} کارت آمادهٔ افزودن است.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = "خط‌های خالی یا نامعتبر نادیده گرفته شده‌اند. کارت‌های تکراری جداگانه حفظ می‌شوند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                            if (entries.isEmpty()) {
                                Text(
                                    text = if (parsedEntries.isEmpty()) {
                                        "کارت معتبری پیدا نشد؛ متن را ویرایش کن و دوباره پیش‌نمایش بگیر."
                                    } else {
                                        "همهٔ کارت‌ها از پیش‌نمایش حذف شده‌اند؛ برای افزودن، متن را ویرایش کن."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    items(entries, key = FlashcardBulkEntry::lineNumber) { entry ->
                        FlashcardBulkPreviewCard(
                            entry = entry,
                            onRemove = {
                                removedLineNumbers = removedLineNumbers + entry.lineNumber
                            },
                        )
                    }
                    errorMessage?.let { message ->
                        item(key = "bulk-preview-error") {
                            FlashcardsFeedback(message = message, isError = true)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
                ) {
                    Text(
                        text = "هر خط را به شکل «پرسش | پاسخ» یا «پرسش — پاسخ» وارد کن. خط‌های خالی یا نامعتبر نادیده گرفته می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    DarsYarClayTextField(
                        value = rawText,
                        onValueChange = {
                            rawText = it
                            errorMessage = null
                        },
                        label = "پرسش و پاسخ کارت‌ها",
                        placeholder = "پایتخت ایران؟ | تهران\n۲ + ۲ — ۴",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 152.dp)
                            .semantics {
                                contentDescription = "darsyar_flashcard_bulk_input"
                            },
                        enabled = !isSaving,
                        singleLine = false,
                    )
                    errorMessage?.let { message ->
                        FlashcardsFeedback(message = message, isError = true)
                    }
                }
            }
        },
        confirmButton = {
            if (isPreviewing) {
                DarsYarActionButton(
                    text = if (isSaving) "در حال ذخیره…" else "ذخیرهٔ ${PersianDigits.format(entries.size)} کارت",
                    onClick = {
                        if (canSave) {
                            isSaving = true
                            errorMessage = null
                            onSave(entries) { error ->
                                isSaving = false
                                if (error == null) onDismiss() else errorMessage = error
                            }
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_flashcard_bulk_save"
                    },
                )
            } else {
                DarsYarActionButton(
                    text = "پیش‌نمایش کارت‌ها",
                    onClick = {
                        if (canPreview) {
                            isPreviewing = true
                            removedLineNumbers = emptyList()
                            errorMessage = null
                        }
                    },
                    enabled = canPreview,
                    modifier = Modifier.semantics {
                        contentDescription = "darsyar_flashcard_bulk_preview_button"
                    },
                )
            }
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = if (isPreviewing) "ویرایش متن" else "انصراف",
                onClick = {
                    if (isPreviewing) {
                        isPreviewing = false
                        removedLineNumbers = emptyList()
                        errorMessage = null
                    } else {
                        onDismiss()
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.semantics {
                    contentDescription = if (isPreviewing) {
                        "darsyar_flashcard_bulk_edit_text"
                    } else {
                        "darsyar_flashcard_bulk_cancel"
                    }
                },
            )
        },
        scrollBodyContent = !isPreviewing,
    )
}

@Composable
private fun FlashcardBulkPreviewCard(
    entry: FlashcardBulkEntry,
    onRemove: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayControlElevation,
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
                    text = "خط ${PersianDigits.format(entry.lineNumber)}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                )
                DarsYarIconButton(
                    description = "حذف کارت پیش‌نمایش از خط ${PersianDigits.format(entry.lineNumber)}",
                    onClick = onRemove,
                    modifier = Modifier.testTag(
                        "darsyar_flashcard_bulk_remove_line_${entry.lineNumber}",
                    ),
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Delete,
                        contentDescription = null,
                        size = 22.dp,
                        tint = scheme.onSurfaceVariant,
                        accent = scheme.secondary,
                    )
                }
            }
            Text(
                text = "پرسش: ${entry.question}",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface,
            )
            Text(
                text = "پاسخ: ${entry.answer}",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface,
            )
        }
    }
}

@Composable
private fun RenameFlashcardDeckDialog(
    deck: FlashcardDeck,
    onDismiss: () -> Unit,
    onSave: (String, (String?) -> Unit) -> Unit,
) {
    var subject by remember(deck.id) { mutableStateOf(deck.subject) }
    var isSaving by remember(deck.id) { mutableStateOf(false) }
    var errorMessage by remember(deck.id) { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme
    val canSave = subject.trim().isNotBlank() && !isSaving

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_rename_deck_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Edit,
                title = "تغییر نام دسته",
                subtitle = "کارت‌ها و پیشرفت مرور حفظ می‌شوند",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = subject,
                    onValueChange = {
                        subject = it.take(FlashcardOperations.MAX_SUBJECT_LENGTH)
                    },
                    label = "درس دسته",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_rename_deck_subject" },
                    enabled = !isSaving,
                    singleLine = true,
                )
                Text(
                    text = "نام درس فقط در این دسته عوض می‌شود؛ ترتیب کارت‌ها و «بلدم»ها تغییر نمی‌کند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ذخیره…" else "ذخیرهٔ نام",
                onClick = {
                    if (canSave) {
                        isSaving = true
                        errorMessage = null
                        onSave(subject) { error ->
                            isSaving = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_save_deck_rename"
                },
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
}

@Composable
private fun DeleteFlashcardDeckDialog(
    deck: FlashcardDeck,
    onDismiss: () -> Unit,
    onConfirm: ((String?) -> Unit) -> Unit,
) {
    var isDeleting by remember(deck.id) { mutableStateOf(false) }
    var errorMessage by remember(deck.id) { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme

    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_delete_deck_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Delete,
                title = "حذف دسته",
                subtitle = "کارت‌های این دسته هم حذف می‌شوند",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                Text(
                    text = "دستهٔ «${deck.subject}» و همهٔ کارت‌هایش حذف شود؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isDeleting) "در حال حذف…" else "حذف دسته",
                onClick = {
                    if (!isDeleting) {
                        isDeleting = true
                        errorMessage = null
                        onConfirm { error ->
                            isDeleting = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = !isDeleting,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_confirm_delete_deck"
                },
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                enabled = !isDeleting,
            )
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleDeckReviewDialog(
    deck: FlashcardDeck,
    onDismiss: () -> Unit,
    onSchedule: (LocalDate?, (String?) -> Unit) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val today = remember(deck.id) { LocalDate.now() }
    val current = FlashcardOperations.reviewDate(deck)
    var isSaving by remember(deck.id) { mutableStateOf(false) }
    var errorMessage by remember(deck.id) { mutableStateOf<String?>(null) }
    val choices = remember(today) {
        listOf(
            "امروز" to today,
            "فردا" to today.plusDays(1),
            "سه روز بعد" to today.plusDays(3),
            "هفتهٔ بعد" to today.plusDays(7),
        )
    }

    fun schedule(date: LocalDate?) {
        if (isSaving) return
        isSaving = true
        errorMessage = null
        onSchedule(date) { error ->
            isSaving = false
            if (error == null) onDismiss() else errorMessage = error
        }
    }

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_schedule_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Reminder,
                title = "زمان‌بندی مرور",
                subtitle = "برای دستهٔ ${deck.subject}",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                Text(
                    text = if (current == null) {
                        "مرور این دسته زمان‌بندی نشده است."
                    } else {
                        "زمان‌بندی فعلی: ${formatFlashcardReviewDate(current)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    choices.forEach { (label, date) ->
                        DarsYarClayChip(
                            label = label,
                            selected = current == date,
                            onClick = { schedule(date) },
                            enabled = !isSaving,
                            semanticLabel = "مرور $label",
                        )
                    }
                }
                Text(
                    text = "در فهرست دسته‌ها، روز رسیدن موعد با نشانه‌ای آرام نمایش داده می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isSaving) {
                    Text(
                        text = "در حال ذخیره…",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "بستن",
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_close_schedule"
                },
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "پاک‌کردن زمان‌بندی",
                onClick = { schedule(null) },
                enabled = !isSaving && current != null,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_clear_review_schedule"
                },
            )
        },
    )
}

@Composable
private fun EditFlashcardDialog(
    card: Flashcard,
    onDismiss: () -> Unit,
    onSave: (String, String, (String?) -> Unit) -> Unit,
) {
    var question by remember(card.id) { mutableStateOf(card.question) }
    var answer by remember(card.id) { mutableStateOf(card.answer) }
    var isSaving by remember(card.id) { mutableStateOf(false) }
    var errorMessage by remember(card.id) { mutableStateOf<String?>(null) }
    val canSave = question.trim().isNotBlank() && answer.trim().isNotBlank() && !isSaving

    DarsYarAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_edit_card_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Edit,
                title = "ویرایش کارت",
                subtitle = "پرسش و پاسخ را ویرایش کن",
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                DarsYarClayTextField(
                    value = question,
                    onValueChange = {
                        question = it.take(FlashcardOperations.MAX_CARD_TEXT_LENGTH)
                    },
                    label = "پرسش",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_edit_question" },
                    enabled = !isSaving,
                    singleLine = false,
                )
                DarsYarClayTextField(
                    value = answer,
                    onValueChange = {
                        answer = it.take(FlashcardOperations.MAX_CARD_TEXT_LENGTH)
                    },
                    label = "پاسخ",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "darsyar_flashcard_edit_answer" },
                    enabled = !isSaving,
                    singleLine = false,
                )
                Text(
                    text = "ترتیب کارت و وضعیت «بلدم» حفظ می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isSaving) "در حال ذخیره…" else "ذخیرهٔ تغییرات",
                onClick = {
                    if (canSave) {
                        isSaving = true
                        errorMessage = null
                        onSave(question, answer) { error ->
                            isSaving = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_save_edit_card"
                },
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
}

@Composable
private fun DeleteFlashcardDialog(
    card: Flashcard,
    onDismiss: () -> Unit,
    onConfirm: ((String?) -> Unit) -> Unit,
) {
    var isDeleting by remember(card.id) { mutableStateOf(false) }
    var errorMessage by remember(card.id) { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme

    DarsYarAlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        modifier = Modifier.testTag("darsyar_flashcard_delete_card_dialog"),
        title = {
            FlashcardsDialogTitle(
                icon = DarsYarClayIcon.Delete,
                title = "حذف کارت",
                subtitle = "این کارت از دسته حذف می‌شود",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.regularContentSpacing),
            ) {
                Text(
                    text = "کارت «${card.question}» حذف شود؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                errorMessage?.let { message ->
                    FlashcardsFeedback(message = message, isError = true)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (isDeleting) "در حال حذف…" else "حذف کارت",
                onClick = {
                    if (!isDeleting) {
                        isDeleting = true
                        errorMessage = null
                        onConfirm { error ->
                            isDeleting = false
                            if (error == null) onDismiss() else errorMessage = error
                        }
                    }
                },
                enabled = !isDeleting,
                modifier = Modifier.semantics {
                    contentDescription = "darsyar_flashcard_confirm_delete_card"
                },
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                enabled = !isDeleting,
            )
        },
    )
}

private fun formatFlashcardReviewDate(value: LocalDate): String =
    PersianDigits.toPersianDigits(JalaliDate.fromGregorian(value).toDisplayString())

private fun FlashcardActionResult.messageOrNull(): String? = when (this) {
    FlashcardActionResult.Success -> null
    is FlashcardActionResult.Invalid -> reason
    is FlashcardActionResult.Failure -> cause.message ?: "ذخیرهٔ فلش‌کارت ناموفق بود"
}
