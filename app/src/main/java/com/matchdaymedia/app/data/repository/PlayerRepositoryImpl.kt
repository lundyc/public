package com.matchdaymedia.app.data.repository

import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.toDomain
import com.matchdaymedia.app.data.local.toEntity
import com.matchdaymedia.app.domain.model.Player
import com.matchdaymedia.app.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
) : PlayerRepository {
    override fun observePlayers(activeOnly: Boolean): Flow<List<Player>> {
        val source = if (activeOnly) {
            database.playerDao().observeActivePlayers()
        } else {
            database.playerDao().observePlayers()
        }
        return source.map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun upsertPlayer(player: Player): Long {
        return database.playerDao().upsert(player.toEntity())
    }

    override suspend fun setPlayerActive(playerId: Long, active: Boolean) {
        database.playerDao().setActive(playerId, active)
    }
}

