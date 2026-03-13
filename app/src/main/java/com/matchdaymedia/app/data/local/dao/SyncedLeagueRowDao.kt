package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.SyncedLeagueRowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncedLeagueRowDao {
    @Query("SELECT * FROM synced_league_rows ORDER BY position ASC")
    fun observeRows(): Flow<List<SyncedLeagueRowEntity>>

    @Query("DELETE FROM synced_league_rows")
    suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<SyncedLeagueRowEntity>)
}

