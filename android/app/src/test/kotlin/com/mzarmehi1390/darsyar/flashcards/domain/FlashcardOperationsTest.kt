package com.mzarmehi1390.darsyar.flashcards.domain

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    @Test
    fun renamingDeckKeepsIdentityReviewScheduleAndRejectsBlankNames() {
        val deck = com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck(
            id = "deck-1",
            subject = "ریاضی",
            reviewDate = "2026-11-25",
        )

        val renamed = FlashcardOperations.renameDeck(deck, "  هندسه  ")

        assertEquals("deck-1", renamed.id)
        assertEquals("هندسه", renamed.subject)
        assertEquals("2026-11-25", renamed.reviewDate)
        assertTrue(
            runCatching { FlashcardOperations.renameDeck(deck, "   ") }
                .exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun editingCardPreservesKnownStateAndOrderIdentity() {
        val card = Flashcard("card-1", "deck-1", "پرسش", "پاسخ", known = true)

        val edited = FlashcardOperations.updateCard(card, "  پرسش تازه  ", "  پاسخ تازه  ")

        assertEquals("card-1", edited.id)
        assertEquals("deck-1", edited.deckId)
        assertEquals("پرسش تازه", edited.question)
        assertEquals("پاسخ تازه", edited.answer)
        assertTrue(edited.known)
        assertTrue(
            runCatching { FlashcardOperations.updateCard(card, " ", "پاسخ") }
                .exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun reviewScheduleCanBeSetParsedAndClearedWithCalmDueMarkers() {
        val today = LocalDate.parse("2026-11-26")
        val deck = com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck("deck-1", "ریاضی")

        assertNull(FlashcardOperations.reviewDate(deck))
        assertFalse(FlashcardOperations.isReviewDue(deck, today))
        assertFalse(FlashcardOperations.hasUpcomingReview(deck, today))

        val scheduled = FlashcardOperations.scheduleReview(deck, today)
        assertEquals("2026-11-26", scheduled.reviewDate)
        assertEquals(today, FlashcardOperations.reviewDate(scheduled))
        assertTrue(FlashcardOperations.isReviewDue(scheduled, today))
        assertFalse(FlashcardOperations.hasUpcomingReview(scheduled, today))

        val past = FlashcardOperations.scheduleReview(deck, today.minusDays(2))
        assertTrue(FlashcardOperations.isReviewDue(past, today))

        val future = FlashcardOperations.scheduleReview(deck, today.plusDays(3))
        assertFalse(FlashcardOperations.isReviewDue(future, today))
        assertTrue(FlashcardOperations.hasUpcomingReview(future, today))

        val cleared = FlashcardOperations.scheduleReview(scheduled, null)
        assertNull(cleared.reviewDate)
        assertNull(FlashcardOperations.reviewDate(cleared))
    }

    @Test
    fun bulkParserTrimsSkipsMalformedLinesAndPreservesOrderAndDuplicates() {
        val entries = FlashcardBulkParser.parse(
            listOf(
                "  پایتخت ایران؟ | تهران  ",
                "   ",
                "  دو به‌علاوهٔ دو — چهار  ",
                "تکراری | پاسخ",
                "تکراری | پاسخ",
                "بدون جداکننده",
                " | پاسخ",
                "پرسش | ",
            ).joinToString("\n"),
        )

        assertEquals(
            listOf(
                FlashcardBulkEntry(1, "پایتخت ایران؟", "تهران"),
                FlashcardBulkEntry(3, "دو به‌علاوهٔ دو", "چهار"),
                FlashcardBulkEntry(4, "تکراری", "پاسخ"),
                FlashcardBulkEntry(5, "تکراری", "پاسخ"),
            ),
            entries,
        )
    }
}
