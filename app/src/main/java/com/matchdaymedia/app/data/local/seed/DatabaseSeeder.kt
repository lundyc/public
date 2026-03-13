package com.matchdaymedia.app.data.local.seed

import androidx.room.withTransaction
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.entity.MatchEntity
import com.matchdaymedia.app.data.local.entity.MatchEventEntity
import com.matchdaymedia.app.data.local.entity.MatchSquadEntity
import com.matchdaymedia.app.data.local.entity.PlayerEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: MatchdayDatabase,
) {
    private val mutex = Mutex()

    suspend fun ensureSeeded() {
        mutex.withLock {
            if (database.matchDao().count() > 0 || database.playerDao().count() > 0) return
            val now = System.currentTimeMillis()
            database.withTransaction {
                val players = listOf(
                    PlayerEntity(name = "Callum Sawyers", squadNumber = 9, position = "FW", active = true),
                    PlayerEntity(name = "Ryan McBride", squadNumber = 10, position = "AM", active = true),
                    PlayerEntity(name = "Lewis Kerr", squadNumber = 8, position = "CM", active = true),
                    PlayerEntity(name = "Sam O'Neill", squadNumber = 1, position = "GK", active = true),
                    PlayerEntity(name = "Mikey Hart", squadNumber = 2, position = "RB", active = true),
                    PlayerEntity(name = "Jamie Porter", squadNumber = 3, position = "LB", active = true),
                    PlayerEntity(name = "Craig Fulton", squadNumber = 4, position = "CB", active = true),
                    PlayerEntity(name = "Dylan Reilly", squadNumber = 5, position = "CB", active = true),
                    PlayerEntity(name = "Scott Allen", squadNumber = 6, position = "CM", active = true),
                    PlayerEntity(name = "Fraser Muir", squadNumber = 7, position = "RW", active = true),
                    PlayerEntity(name = "Ewan Boyd", squadNumber = 11, position = "LW", active = true),
                    PlayerEntity(name = "Connor Reid", squadNumber = 12, position = "SUB", active = true),
                    PlayerEntity(name = "Gregor Shaw", squadNumber = 14, position = "SUB", active = true),
                    PlayerEntity(name = "Jamie Lynas", squadNumber = 15, position = "SUB", active = true),
                )
                val playerIds = players.map { player -> database.playerDao().upsert(player) }

                val matchId = database.matchDao().upsert(
                    MatchEntity(
                        date = "2026-03-14",
                        kickoffTime = "14:00",
                        competition = "WOSFL Fourth Division",
                        homeTeam = "St Peter's",
                        awayTeam = "Saltcoats Victoria",
                        venue = "New Western Park",
                        isHome = true,
                        status = "UPCOMING",
                        homeScore = 0,
                        awayScore = 0,
                        notes = "Seeded fixture for preview and testing.",
                        opponentBadgeUri = null,
                        competitionBadgeUri = null,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )

                val squad = playerIds.mapIndexed { index, playerId ->
                    MatchSquadEntity(
                        matchId = matchId,
                        playerId = playerId,
                        isStarting = index < 11,
                        benchOrder = if (index >= 11) (index - 10) else null,
                    )
                }
                database.matchSquadDao().insertAll(squad)

                database.matchEventDao().insertAll(
                    listOf(
                        MatchEventEntity(
                            matchId = matchId,
                            minute = 0,
                            type = "KICK_OFF",
                            primaryPlayerName = null,
                            secondaryPlayerName = null,
                            teamSide = "HOME",
                            homeScoreAfter = 0,
                            awayScoreAfter = 0,
                            notes = "",
                            createdAt = now,
                        ),
                    ),
                )
            }
        }
    }
}

