package com.mzarmehi1390.darsyar.insights

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardOperations
import java.time.LocalDate

data class FlashcardMastery(
    val deckCount: Int,
    val knownCardCount: Int,
    val totalCardCount: Int,
    val dueDeckCount: Int,
) {
    val knownFraction: Float
        get() = if (totalCardCount == 0) {
            0f
        } else {
            (knownCardCount.toFloat() / totalCardCount).coerceIn(0f, 1f)
        }
}

object FlashcardMasteryEngine {
    fun calculate(
        decks: List<FlashcardDeck>,
        cards: List<Flashcard>,
        today: LocalDate,
    ): FlashcardMastery {
        val cardCountsByDeck = cards.groupingBy(Flashcard::deckId).eachCount()
        return FlashcardMastery(
            deckCount = decks.size,
            knownCardCount = cards.count(Flashcard::known),
            totalCardCount = cards.size,
            dueDeckCount = decks.count { deck ->
                (cardCountsByDeck[deck.id] ?: 0) > 0 && FlashcardOperations.isReviewDue(deck, today)
            },
        )
    }
}
