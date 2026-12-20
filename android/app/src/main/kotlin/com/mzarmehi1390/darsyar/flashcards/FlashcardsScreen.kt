package com.mzarmehi1390.darsyar.flashcards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardDeckProgress
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardOperations

@Composable
fun FlashcardsScreen(
    viewModel: FlashcardsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDeckId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDeck = state.decks.firstOrNull { it.id == selectedDeckId }
    var showNewDeckDialog by rememberSaveable { mutableStateOf(false) }
    var showAddCardDialog by rememberSaveable { mutableStateOf(false) }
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
            )
        }
    }
}

@Composable
private fun FlashcardDeckCard(
    deck: FlashcardDeck,
    progress: FlashcardDeckProgress,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 10.dp, fromScale = 0.98f)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.98f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "دستهٔ ${deck.subject}"
            },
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
                modifier = Modifier.fillMaxWidth(),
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
        }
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

@Composable
private fun FlashcardDeckHeader(
    deck: FlashcardDeck,
    progress: FlashcardDeckProgress,
    onAddCard: () -> Unit,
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
            DarsYarActionButton(
                text = "افزودن کارت",
                onClick = onAddCard,
                primary = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "darsyar_flashcard_add_card" },
            )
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

private fun FlashcardActionResult.messageOrNull(): String? = when (this) {
    FlashcardActionResult.Success -> null
    is FlashcardActionResult.Invalid -> reason
    is FlashcardActionResult.Failure -> cause.message ?: "ذخیرهٔ فلش‌کارت ناموفق بود"
}
