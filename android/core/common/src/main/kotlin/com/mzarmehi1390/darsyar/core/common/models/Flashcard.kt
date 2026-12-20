package com.mzarmehi1390.darsyar.core.common.models

/** One question-and-answer flashcard. [known] is the learner's saved «بلدم» state. */
data class Flashcard(
    val id: String,
    val deckId: String,
    val question: String,
    val answer: String,
    val known: Boolean = false,
)
