package com.matchdaymedia.app.domain.repository

import com.matchdaymedia.app.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    fun observePlayers(activeOnly: Boolean = false): Flow<List<Player>>
    suspend fun upsertPlayer(player: Player): Long
    suspend fun setPlayerActive(playerId: Long, active: Boolean)
}

