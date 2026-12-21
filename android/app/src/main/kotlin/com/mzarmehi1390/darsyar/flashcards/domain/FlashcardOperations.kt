package com.mzarmehi1390.darsyar.flashcards.domain

import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import java.time.LocalDate

data class FlashcardDeckProgress(
    val knownCount: Int = 0,
    val totalCount: Int = 0,
) {
    val fraction: Float
        get() = if (totalCount <= 0) 0f else (knownCount.toFloat() / totalCount).coerceIn(0f, 1f)

    val hasCards: Boolean
        get() = totalCount > 0

    val allKnown: Boolean
        get() = totalCount > 0 && knownCount == totalCount
}

object FlashcardOperations {
    const val MAX_SUBJECT_LENGTH = 60
    const val MAX_CARD_TEXT_LENGTH = 600

    fun normalizeSubject(raw: String): String =
        raw.trim().take(MAX_SUBJECT_LENGTH).trim()

    fun normalizeCardText(raw: String): String =
        raw.trim().take(MAX_CARD_TEXT_LENGTH).trim()

    fun createDeck(id: String, subject: String): FlashcardDeck {
        require(id.isNotBlank()) { "شناسهٔ دسته معتبر نیست" }
        val normalized = normalizeSubject(subject)
        require(normalized.isNotBlank()) { "نام درس دسته نمی‌تواند خالی باشد" }
        return FlashcardDeck(id = id, subject = normalized)
    }

    fun createCard(id: String, deckId: String, question: String, answer: String): Flashcard {
        require(id.isNotBlank()) { "شناسهٔ کارت معتبر نیست" }
        require(deckId.isNotBlank()) { "شناسهٔ دستهٔ کارت معتبر نیست" }
        val normalizedQuestion = normalizeCardText(question)
        val normalizedAnswer = normalizeCardText(answer)
        require(normalizedQuestion.isNotBlank()) { "متن پرسش نمی‌تواند خالی باشد" }
        require(normalizedAnswer.isNotBlank()) { "متن پاسخ نمی‌تواند خالی باشد" }
        return Flashcard(
            id = id,
            deckId = deckId,
            question = normalizedQuestion,
            answer = normalizedAnswer,
        )
    }

    fun updateKnown(card: Flashcard, known: Boolean): Flashcard = card.copy(known = known)

    /** Renames a deck without changing its cards, progress or review schedule. */
    fun renameDeck(deck: FlashcardDeck, subject: String): FlashcardDeck {
        val normalized = normalizeSubject(subject)
        require(normalized.isNotBlank()) { "نام درس دسته نمی‌تواند خالی باشد" }
        return deck.copy(subject = normalized)
    }

    /** Edits card text while preserving its identity, known progress and row order. */
    fun updateCard(card: Flashcard, question: String, answer: String): Flashcard {
        val normalizedQuestion = normalizeCardText(question)
        val normalizedAnswer = normalizeCardText(answer)
        require(normalizedQuestion.isNotBlank()) { "متن پرسش نمی‌تواند خالی باشد" }
        require(normalizedAnswer.isNotBlank()) { "متن پاسخ نمی‌تواند خالی باشد" }
        return card.copy(question = normalizedQuestion, answer = normalizedAnswer)
    }

    /** Schedules a deck for review or clears the schedule with null. */
    fun scheduleReview(deck: FlashcardDeck, date: LocalDate?): FlashcardDeck =
        deck.copy(reviewDate = date?.toString())

    /** The deck's next review date, or null when unscheduled or unreadable. */
    fun reviewDate(deck: FlashcardDeck): LocalDate? =
        deck.reviewDate?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { LocalDate.parse(raw) }.getOrNull()
        }

    /** True when the deck has a review date today or earlier. */
    fun isReviewDue(deck: FlashcardDeck, today: LocalDate): Boolean =
        reviewDate(deck)?.let { !it.isAfter(today) } == true

    /** True only when a review date is explicitly set for a future day. */
    fun hasUpcomingReview(deck: FlashcardDeck, today: LocalDate): Boolean =
        reviewDate(deck)?.isAfter(today) == true

    fun cardsForDeck(cards: Iterable<Flashcard>, deckId: String): List<Flashcard> =
        cards.filter { it.deckId == deckId }

    fun progress(deckId: String, cards: Iterable<Flashcard>): FlashcardDeckProgress {
        var total = 0
        var known = 0
        cards.forEach { card ->
            if (card.deckId == deckId) {
                total += 1
                if (card.known) known += 1
            }
        }
        return FlashcardDeckProgress(knownCount = known, totalCount = total)
    }
}
