package com.mzarmehi1390.darsyar.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mzarmehi1390.darsyar.core.database.entity.StudyRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRecordDao {
    @Query("SELECT * FROM study_records ORDER BY startedAtEpochMillis DESC, id")
    fun observeAll(): Flow<List<StudyRecordEntity>>

    @Query("SELECT * FROM study_records WHERE dateKey = :dateKey ORDER BY startedAtEpochMillis DESC")
    fun observeForDate(dateKey: String): Flow<List<StudyRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: StudyRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<StudyRecordEntity>)

    @Query("SELECT COUNT(*) FROM study_records")
    suspend fun count(): Int

    @Query("DELETE FROM study_records")
    suspend fun deleteAll()
}
