package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.MatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT COUNT(*) FROM matches")
    suspend fun count(): Int

    @Query("SELECT * FROM matches ORDER BY date ASC, kickoffTime ASC")
    fun observeMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatch(matchId: Long): Flow<MatchEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(match: MatchEntity): Long

    @Query("UPDATE matches SET status = :status, updatedAt = :updatedAt WHERE id = :matchId")
    suspend fun updateStatus(matchId: Long, status: String, updatedAt: Long)

    @Query(
        "UPDATE matches SET homeScore = :homeScore, awayScore = :awayScore, updatedAt = :updatedAt " +
            "WHERE id = :matchId",
    )
    suspend fun updateScore(matchId: Long, homeScore: Int, awayScore: Int, updatedAt: Long)

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteById(matchId: Long)
}
