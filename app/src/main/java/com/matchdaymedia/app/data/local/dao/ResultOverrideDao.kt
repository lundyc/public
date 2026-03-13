package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.ResultOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResultOverrideDao {
    @Query("SELECT * FROM result_overrides WHERE matchId = :matchId")
    fun observeByMatch(matchId: Long): Flow<ResultOverrideEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(overrideEntity: ResultOverrideEntity): Long

    @Query("DELETE FROM result_overrides WHERE matchId = :matchId")
    suspend fun deleteByMatch(matchId: Long)
}

