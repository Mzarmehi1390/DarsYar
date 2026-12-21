package com.mzarmehi1390.darsyar.core.common.models

/** A subject deck whose question and answer cards are reviewed together. */
data class FlashcardDeck(
    val id: String,
    val subject: String,
    /** Optional ISO local calendar date (yyyy-MM-dd) for the deck's next review. */
    val reviewDate: String? = null,
)
