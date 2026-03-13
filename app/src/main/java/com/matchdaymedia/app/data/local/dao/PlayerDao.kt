package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT COUNT(*) FROM players")
    suspend fun count(): Int

    @Query("SELECT * FROM players ORDER BY active DESC, squadNumber ASC, name ASC")
    fun observePlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE active = 1 ORDER BY squadNumber ASC, name ASC")
    fun observeActivePlayers(): Flow<List<PlayerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(player: PlayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(players: List<PlayerEntity>)

    @Query("UPDATE players SET active = :active WHERE id = :playerId")
    suspend fun setActive(playerId: Long, active: Boolean)
}
