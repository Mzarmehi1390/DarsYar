package com.mzarmehi1390.darsyar.flashcards.domain

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import kotlinx.coroutines.flow.Flow

interface FlashcardRepository {
    fun observeFlashcardDecks(): Flow<List<FlashcardDeck>>

    fun observeFlashcards(): Flow<List<Flashcard>>

    suspend fun upsertFlashcardDeck(deck: FlashcardDeck)

    suspend fun upsertFlashcard(card: Flashcard)

    suspend fun insertFlashcards(cards: List<Flashcard>)

    suspend fun deleteFlashcardDeck(deckId: String)

    suspend fun deleteFlashcard(cardId: String)
}
