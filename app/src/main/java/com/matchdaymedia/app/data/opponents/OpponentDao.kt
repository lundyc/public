package com.matchdaymedia.app.data.opponents

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OpponentDao {
    @Query("SELECT * FROM opponents ORDER BY name ASC")
    fun observeOpponents(): Flow<List<OpponentEntity>>

    @Query("DELETE FROM opponents")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(opponents: List<OpponentEntity>)
}

