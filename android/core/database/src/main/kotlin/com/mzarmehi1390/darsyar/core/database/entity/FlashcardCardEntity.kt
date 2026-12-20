package com.mzarmehi1390.darsyar.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flashcard_cards",
    indices = [Index(value = ["deckId"])],
)
data class FlashcardCardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val question: String,
    val answer: String,
    val isKnown: Boolean,
)
