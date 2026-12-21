package com.mzarmehi1390.darsyar.flashcards

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardBulkEntry
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FlashcardsViewModelTest {
    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun createDeckPersistsTrimmedSubjectAndReportsSuccess() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.createDeck("  ریاضی  ") { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        assertEquals("ریاضی", repository.savedDecks.single().subject)
        assertTrue(repository.savedDecks.single().id.isNotBlank())
    }

    @Test
    fun createDeckRejectsBlankSubjectWithoutCallingRepository() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.createDeck("   ") { result = it }
        advanceUntilIdle()

        assertTrue(result is FlashcardActionResult.Invalid)
        assertTrue(repository.savedDecks.isEmpty())
    }

    @Test
    fun addCardPersistsTrimmedContentUnknownUnderItsDeck() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.addCard(
            deckId = "deck-1",
            question = "  پرسش  ",
            answer = "  پاسخ  ",
        ) { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        val card = repository.savedCards.single()
        assertEquals("deck-1", card.deckId)
        assertEquals("پرسش", card.question)
        assertEquals("پاسخ", card.answer)
        assertFalse(card.known)
    }

    @Test
    fun addCardsPersistsEntriesInOrderAndKeepsDuplicateContentAsSeparateCards() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val entries = listOf(
            FlashcardBulkEntry(1, "اول", "پاسخ اول"),
            FlashcardBulkEntry(2, "تکراری", "پاسخ"),
            FlashcardBulkEntry(3, "تکراری", "پاسخ"),
        )
        var result: FlashcardActionResult? = null

        viewModel.addCards("deck-1", entries) { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(
            entries.map { it.question to it.answer },
            repository.savedCards.map { it.question to it.answer },
        )
        assertEquals(3, repository.savedCards.map(Flashcard::id).toSet().size)
    }

    @Test
    fun addCardsRejectsEmptyEntriesWithoutCallingRepository() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.addCards("deck-1", emptyList()) { result = it }
        advanceUntilIdle()

        assertTrue(result is FlashcardActionResult.Invalid)
        assertTrue(repository.savedCards.isEmpty())
    }

    @Test
    fun addCardRejectsBlankQuestionOrAnswerWithoutCallingRepository() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val results = mutableListOf<FlashcardActionResult>()

        viewModel.addCard("deck-1", " ", "پاسخ") { results += it }
        viewModel.addCard("deck-1", "پرسش", "") { results += it }
        advanceUntilIdle()

        assertTrue(results.all { it is FlashcardActionResult.Invalid })
        assertTrue(repository.savedCards.isEmpty())
    }

    @Test
    fun setCardKnownUpdatesOnlyTheKnownState() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val card = Flashcard("card-1", "deck-1", "پرسش", "پاسخ")
        var result: FlashcardActionResult? = null

        viewModel.setCardKnown(card, true) { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(card.copy(known = true), repository.savedCards.single())
    }

    @Test
    fun repositoryFailureReturnsFailureFeedback() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        repository.failure = IllegalStateException("ذخیره ممکن نشد")
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.createDeck("ریاضی") { result = it }
        advanceUntilIdle()

        val failure = result as? FlashcardActionResult.Failure
        assertEquals("ذخیره ممکن نشد", failure?.cause?.message)
    }

    @Test
    fun renameDeckKeepsCardsProgressAndReviewDate() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val deck = FlashcardDeck("deck-1", "ریاضی", reviewDate = "2026-11-26")
        var result: FlashcardActionResult? = null

        viewModel.renameDeck(deck, "  هندسه  ") { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(deck.copy(subject = "هندسه"), repository.savedDecks.single())
    }

    @Test
    fun deleteDeckCallsRepositoryAndRejectsBlankIds() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.deleteDeck("deck-1") { result = it }
        advanceUntilIdle()
        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(listOf("deck-1"), repository.deletedDeckIds)

        viewModel.deleteDeck("  ") { result = it }
        advanceUntilIdle()
        assertTrue(result is FlashcardActionResult.Invalid)
    }

    @Test
    fun scheduleDeckReviewSavesAndClearsTheReviewDate() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val deck = FlashcardDeck("deck-1", "ریاضی")
        val date = java.time.LocalDate.parse("2026-11-26")
        var result: FlashcardActionResult? = null

        viewModel.scheduleDeckReview(deck, date) { result = it }
        advanceUntilIdle()
        assertEquals(FlashcardActionResult.Success, result)
        assertEquals("2026-11-26", repository.savedDecks.last().reviewDate)

        viewModel.scheduleDeckReview(deck.copy(reviewDate = "2026-11-26"), null) { result = it }
        advanceUntilIdle()
        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(null, repository.savedDecks.last().reviewDate)
    }

    @Test
    fun updateCardPreservesKnownStateAndRejectsBlankText() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        val card = Flashcard("card-1", "deck-1", "پرسش", "پاسخ", known = true)
        var result: FlashcardActionResult? = null

        viewModel.updateCard(card, "  پرسش تازه  ", "  پاسخ تازه  ") { result = it }
        advanceUntilIdle()

        assertEquals(FlashcardActionResult.Success, result)
        val saved = repository.savedCards.single()
        assertEquals("پرسش تازه", saved.question)
        assertEquals("پاسخ تازه", saved.answer)
        assertTrue(saved.known)

        viewModel.updateCard(card, " ", "پاسخ") { result = it }
        advanceUntilIdle()
        assertTrue(result is FlashcardActionResult.Invalid)
    }

    @Test
    fun deleteCardCallsRepositoryAndRejectsBlankIds() = runTest(mainDispatcher) {
        val repository = FakeFlashcardRepository()
        val viewModel = FlashcardsViewModel(repository)
        var result: FlashcardActionResult? = null

        viewModel.deleteCard("card-1") { result = it }
        advanceUntilIdle()
        assertEquals(FlashcardActionResult.Success, result)
        assertEquals(listOf("card-1"), repository.deletedCardIds)

        viewModel.deleteCard(" ") { result = it }
        advanceUntilIdle()
        assertTrue(result is FlashcardActionResult.Invalid)
    }

    private class FakeFlashcardRepository : FlashcardRepository {
        private val decks = MutableStateFlow<List<FlashcardDeck>>(emptyList())
        private val cards = MutableStateFlow<List<Flashcard>>(emptyList())
        val savedDecks = mutableListOf<FlashcardDeck>()
        val savedCards = mutableListOf<Flashcard>()
        var failure: Exception? = null

        override fun observeFlashcardDecks(): Flow<List<FlashcardDeck>> = decks

        override fun observeFlashcards(): Flow<List<Flashcard>> = cards

        override suspend fun upsertFlashcardDeck(deck: FlashcardDeck) {
            failure?.let { throw it }
            savedDecks += deck
            decks.value = decks.value.filterNot { it.id == deck.id } + deck
        }

        override suspend fun upsertFlashcard(card: Flashcard) {
            failure?.let { throw it }
            savedCards += card
            cards.value = cards.value.filterNot { it.id == card.id } + card
        }

        override suspend fun insertFlashcards(cardsToInsert: List<Flashcard>) {
            failure?.let { throw it }
            savedCards += cardsToInsert
            cards.value = cards.value + cardsToInsert
        }

        override suspend fun deleteFlashcardDeck(deckId: String) {
            failure?.let { throw it }
            deletedDeckIds += deckId
            decks.value = decks.value.filterNot { it.id == deckId }
            cards.value = cards.value.filterNot { it.deckId == deckId }
        }

        override suspend fun deleteFlashcard(cardId: String) {
            failure?.let { throw it }
            deletedCardIds += cardId
            cards.value = cards.value.filterNot { it.id == cardId }
        }

        val deletedDeckIds = mutableListOf<String>()
        val deletedCardIds = mutableListOf<String>()
    }
}
