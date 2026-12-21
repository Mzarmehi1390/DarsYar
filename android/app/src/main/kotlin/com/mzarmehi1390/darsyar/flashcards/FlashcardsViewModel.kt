package com.mzarmehi1390.darsyar.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardBulkEntry
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardOperations
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlashcardsUiState(
    val decks: List<FlashcardDeck> = emptyList(),
    val cards: List<Flashcard> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

sealed interface FlashcardActionResult {
    data object Success : FlashcardActionResult
    data class Invalid(val reason: String) : FlashcardActionResult
    data class Failure(val cause: Throwable) : FlashcardActionResult
}

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val repository: FlashcardRepository,
) : ViewModel() {
    val uiState: StateFlow<FlashcardsUiState> = combine(
        repository.observeFlashcardDecks(),
        repository.observeFlashcards(),
    ) { decks, cards ->
        FlashcardsUiState(decks = decks, cards = cards, isLoading = false)
    }
        .catch { throwable ->
            if (throwable is CancellationException) throw throwable
            emit(
                FlashcardsUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "خطا در دریافت فلش‌کارت‌ها",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FlashcardsUiState(),
        )

    fun createDeck(subject: String, onResult: (FlashcardActionResult) -> Unit = {}) {
        val deck = try {
            FlashcardOperations.createDeck(
                id = UUID.randomUUID().toString(),
                subject = subject,
            )
        } catch (invalid: IllegalArgumentException) {
            onResult(
                FlashcardActionResult.Invalid(
                    invalid.message ?: "نام درس دسته معتبر نیست",
                ),
            )
            return
        }
        performAction(onResult) { repository.upsertFlashcardDeck(deck) }
    }

    fun addCard(
        deckId: String,
        question: String,
        answer: String,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        val card = try {
            FlashcardOperations.createCard(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                question = question,
                answer = answer,
            )
        } catch (invalid: IllegalArgumentException) {
            onResult(
                FlashcardActionResult.Invalid(
                    invalid.message ?: "کارت فلش‌کارت معتبر نیست",
                ),
            )
            return
        }
        performAction(onResult) { repository.upsertFlashcard(card) }
    }

    fun addCards(
        deckId: String,
        entries: List<FlashcardBulkEntry>,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        if (entries.isEmpty()) {
            onResult(FlashcardActionResult.Invalid("برای افزودن گروهی، دست‌کم یک کارت لازم است"))
            return
        }
        val cards = try {
            entries.map { entry ->
                FlashcardOperations.createCard(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    question = entry.question,
                    answer = entry.answer,
                )
            }
        } catch (invalid: IllegalArgumentException) {
            onResult(
                FlashcardActionResult.Invalid(
                    invalid.message ?: "کارت فلش‌کارت معتبر نیست",
                ),
            )
            return
        }
        performAction(onResult) { repository.insertFlashcards(cards) }
    }

    fun setCardKnown(
        card: Flashcard,
        known: Boolean,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        val updated = FlashcardOperations.updateKnown(card, known)
        performAction(onResult) { repository.upsertFlashcard(updated) }
    }

    fun renameDeck(
        deck: FlashcardDeck,
        subject: String,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        val updated = try {
            FlashcardOperations.renameDeck(deck, subject)
        } catch (invalid: IllegalArgumentException) {
            onResult(
                FlashcardActionResult.Invalid(
                    invalid.message ?: "نام درس دسته معتبر نیست",
                ),
            )
            return
        }
        performAction(onResult) { repository.upsertFlashcardDeck(updated) }
    }

    fun deleteDeck(
        deckId: String,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        if (deckId.isBlank()) {
            onResult(FlashcardActionResult.Invalid("شناسهٔ دسته معتبر نیست"))
            return
        }
        performAction(onResult) { repository.deleteFlashcardDeck(deckId) }
    }

    fun scheduleDeckReview(
        deck: FlashcardDeck,
        date: LocalDate?,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        val updated = FlashcardOperations.scheduleReview(deck, date)
        performAction(onResult) { repository.upsertFlashcardDeck(updated) }
    }

    fun updateCard(
        card: Flashcard,
        question: String,
        answer: String,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        val updated = try {
            FlashcardOperations.updateCard(card, question, answer)
        } catch (invalid: IllegalArgumentException) {
            onResult(
                FlashcardActionResult.Invalid(
                    invalid.message ?: "کارت فلش‌کارت معتبر نیست",
                ),
            )
            return
        }
        performAction(onResult) { repository.upsertFlashcard(updated) }
    }

    fun deleteCard(
        cardId: String,
        onResult: (FlashcardActionResult) -> Unit = {},
    ) {
        if (cardId.isBlank()) {
            onResult(FlashcardActionResult.Invalid("شناسهٔ کارت معتبر نیست"))
            return
        }
        performAction(onResult) { repository.deleteFlashcard(cardId) }
    }

    private fun performAction(
        onResult: (FlashcardActionResult) -> Unit,
        action: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            val result = try {
                action()
                FlashcardActionResult.Success
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                FlashcardActionResult.Failure(failure)
            }
            onResult(result)
        }
    }
}
