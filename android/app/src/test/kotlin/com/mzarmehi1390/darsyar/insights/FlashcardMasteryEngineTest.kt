package com.mzarmehi1390.darsyar.insights

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class FlashcardMasteryEngineTest {
    private val today = LocalDate.of(2026, 11, 24)

    @Test
    fun countsDecksAndKnownCardsAndOnlyDueDecksWithCards() {
        val decks = listOf(
            deck("today", "2026-11-24"),
            deck("past", "2026-11-23"),
            deck("future", "2026-11-25"),
            deck("empty-due", "2026-11-20"),
            deck("unscheduled", null),
        )
        val cards = listOf(
            card("today-known", "today", known = true),
            card("today-new", "today"),
            card("past-known", "past", known = true),
            card("future-new", "future"),
        )

        val mastery = FlashcardMasteryEngine.calculate(decks, cards, today)

        assertEquals(5, mastery.deckCount)
        assertEquals(2, mastery.knownCardCount)
        assertEquals(4, mastery.totalCardCount)
        assertEquals(2, mastery.dueDeckCount)
        assertEquals(0.5f, mastery.knownFraction, 0.001f)
    }

    @Test
    fun emptyDecksCountAsDecksButRemainNeutralForCardsAndReview() {
        val mastery = FlashcardMasteryEngine.calculate(
            decks = listOf(deck("empty-due", "2026-11-24"), deck("empty-past", "2026-11-20")),
            cards = emptyList(),
            today = today,
        )

        assertEquals(2, mastery.deckCount)
        assertEquals(0, mastery.knownCardCount)
        assertEquals(0, mastery.totalCardCount)
        assertEquals(0, mastery.dueDeckCount)
        assertEquals(0f, mastery.knownFraction, 0.001f)
    }

    @Test
    fun unreadableReviewDatesAreNotDue() {
        val mastery = FlashcardMasteryEngine.calculate(
            decks = listOf(FlashcardDeck(id = "bad-date", subject = "زیست", reviewDate = "invalid")),
            cards = listOf(card("card", "bad-date")),
            today = today,
        )

        assertEquals(0, mastery.dueDeckCount)
        assertEquals(0f, mastery.knownFraction, 0.001f)
    }

    private fun deck(id: String, reviewDate: String?) =
        FlashcardDeck(id = id, subject = "زیست", reviewDate = reviewDate)

    private fun card(id: String, deckId: String, known: Boolean = false) =
        Flashcard(
            id = id,
            deckId = deckId,
            question = "پرسش",
            answer = "پاسخ",
            known = known,
        )
}
