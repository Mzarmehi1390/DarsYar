package com.mzarmehi1390.darsyar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcard_decks")
data class FlashcardDeckEntity(
    @PrimaryKey val id: String,
    val subject: String,
    @ColumnInfo(defaultValue = "NULL")
    val reviewDate: String? = null,
)
