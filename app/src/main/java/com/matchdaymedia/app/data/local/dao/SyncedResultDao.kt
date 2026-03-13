package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.SyncedResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncedResultDao {
    @Query("SELECT * FROM synced_results ORDER BY date DESC")
    fun observeResults(): Flow<List<SyncedResultEntity>>

    @Query(
        "SELECT * FROM synced_results WHERE homeTeam = :homeTeam AND awayTeam = :awayTeam " +
            "ORDER BY date DESC LIMIT 1",
    )
    fun observeByFixture(homeTeam: String, awayTeam: String): Flow<SyncedResultEntity?>

    @Query("DELETE FROM synced_results")
    suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<SyncedResultEntity>)
}

