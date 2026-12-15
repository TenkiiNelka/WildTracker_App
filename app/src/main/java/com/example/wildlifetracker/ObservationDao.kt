package com.example.wildlifetracker
//“Contains methods to insert, fetch, update, and delete observations.

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObservation(observation: ObservationEntity)

    // NEW: Update an existing record
    @Update
    suspend fun updateObservation(observation: ObservationEntity)

    @Query("SELECT * FROM observations_table ORDER BY timestamp DESC")
    fun getAllObservations(): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations_table WHERE isSyncedWithServer = 0")
    suspend fun getUnsyncedObservations(): List<ObservationEntity>

    @Query("UPDATE observations_table SET isSyncedWithServer = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Int)

    @Query("DELETE FROM observations_table WHERE id = :id")
    suspend fun deleteObservationById(id: Int)
}