package com.mzarmehi1390.darsyar.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mzarmehi1390.darsyar.core.database.entity.FlashcardCardEntity
import com.mzarmehi1390.darsyar.core.database.entity.FlashcardDeckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcard_decks ORDER BY rowid")
    fun observeDecks(): Flow<List<FlashcardDeckEntity>>

    @Query("SELECT * FROM flashcard_cards ORDER BY rowid")
    fun observeCards(): Flow<List<FlashcardCardEntity>>

    @Query("SELECT * FROM flashcard_decks WHERE id = :id LIMIT 1")
    suspend fun findDeckById(id: String): FlashcardDeckEntity?

    @Query("SELECT * FROM flashcard_cards WHERE id = :id LIMIT 1")
    suspend fun findCardById(id: String): FlashcardCardEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDeck(item: FlashcardDeckEntity)

    @Update
    suspend fun updateDeck(item: FlashcardDeckEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCard(item: FlashcardCardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCards(items: List<FlashcardCardEntity>)

    @Update
    suspend fun updateCard(item: FlashcardCardEntity)

    @Query("DELETE FROM flashcard_cards WHERE deckId = :deckId")
    suspend fun deleteCardsByDeckId(deckId: String)

    @Query("DELETE FROM flashcard_decks WHERE id = :id")
    suspend fun deleteDeckById(id: String)

    @Query("DELETE FROM flashcard_cards WHERE id = :id")
    suspend fun deleteCardById(id: String)

    /** Bulk replacement is reserved for transactional import/restore on cleared tables. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDecks(items: List<FlashcardDeckEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCards(items: List<FlashcardCardEntity>)

    @Query("DELETE FROM flashcard_decks")
    suspend fun deleteAllDecks()

    @Query("DELETE FROM flashcard_cards")
    suspend fun deleteAllCards()
}
