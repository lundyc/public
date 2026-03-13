package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.MatchSquadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchSquadDao {
    @Query("SELECT * FROM match_squad WHERE matchId = :matchId ORDER BY isStarting DESC, benchOrder ASC")
    fun observeByMatch(matchId: Long): Flow<List<MatchSquadEntity>>

    @Query("DELETE FROM match_squad WHERE matchId = :matchId")
    suspend fun deleteByMatch(matchId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<MatchSquadEntity>)
}

