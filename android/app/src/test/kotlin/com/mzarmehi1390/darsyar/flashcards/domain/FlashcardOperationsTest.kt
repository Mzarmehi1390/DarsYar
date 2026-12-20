package com.mzarmehi1390.darsyar.flashcards.domain

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardOperationsTest {
    @Test
    fun createsTrimmedDeckAndRejectsBlankSubjectOrId() {
        val deck = FlashcardOperations.createDeck("deck-1", "  ریاضی  ")

        assertEquals("deck-1", deck.id)
        assertEquals("ریاضی", deck.subject)
        listOf("", "   ").forEach { invalid ->
            assertTrue(
                runCatching { FlashcardOperations.createDeck("deck", invalid) }
                    .exceptionOrNull() is IllegalArgumentException,
            )
        }
        assertTrue(
            runCatching { FlashcardOperations.createDeck(" ", "ریاضی") }
                .exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun createsTrimmedQuestionAnswerCardStartingUnknown() {
        val card = FlashcardOperations.createCard(
            id = "card-1",
            deckId = "deck-1",
            question = "  پایتخت ایران؟  ",
            answer = "  تهران  ",
        )

        assertEquals("card-1", card.id)
        assertEquals("deck-1", card.deckId)
        assertEquals("پایتخت ایران؟", card.question)
        assertEquals("تهران", card.answer)
        assertFalse(card.known)
    }

    @Test
    fun rejectsBlankCardTextOrDeck() {
        assertTrue(
            runCatching {
                FlashcardOperations.createCard("card", "deck", " ", "پاسخ")
            }.exceptionOrNull() is IllegalArgumentException,
        )
        assertTrue(
            runCatching {
                FlashcardOperations.createCard("card", "deck", "پرسش", "\n")
            }.exceptionOrNull() is IllegalArgumentException,
        )
        assertTrue(
            runCatching {
                FlashcardOperations.createCard("card", " ", "پرسش", "پاسخ")
            }.exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun updatesKnownWithoutChangingCardContentOrOrder() {
        val card = Flashcard("card-1", "deck-1", "پرسش", "پاسخ", known = false)

        val known = FlashcardOperations.updateKnown(card, true)
        val again = FlashcardOperations.updateKnown(known, false)

        assertTrue(known.known)
        assertEquals("card-1", known.id)
        assertEquals("پرسش", known.question)
        assertFalse(again.known)
        assertEquals(card, again)
    }

    @Test
    fun progressCountsOnlyDeckCardsAndReportsCalmEmptyState() {
        val cards = listOf(
            Flashcard("1", "deck-a", "پرسش", "پاسخ", known = true),
            Flashcard("2", "deck-b", "پرسش", "پاسخ", known = true),
            Flashcard("3", "deck-a", "پرسش", "پاسخ", known = false),
        )

        val progress = FlashcardOperations.progress("deck-a", cards)
        val empty = FlashcardOperations.progress("deck-missing", cards)

        assertEquals(2, progress.totalCount)
        assertEquals(1, progress.knownCount)
        assertEquals(0.5f, progress.fraction, 0.0001f)
        assertTrue(progress.hasCards)
        assertFalse(progress.allKnown)
        assertFalse(empty.hasCards)
        assertFalse(empty.allKnown)
        assertEquals(0f, empty.fraction, 0.0001f)
    }

    @Test
    fun cardsForDeckKeepsExistingOrderAndAllKnownOnlyWhenEveryCardIsKnown() {
        val cards = listOf(
            Flashcard("1", "deck-a", "یک", "پاسخ", known = true),
            Flashcard("2", "deck-b", "دو", "پاسخ", known = true),
            Flashcard("3", "deck-a", "سه", "پاسخ", known = true),
        )

        assertEquals(listOf("1", "3"), FlashcardOperations.cardsForDeck(cards, "deck-a").map { it.id })
        assertTrue(FlashcardOperations.progress("deck-a", cards).allKnown)
    }
}
