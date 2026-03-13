package com.matchdaymedia.app.data.repository

import androidx.room.withTransaction
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.toDomain
import com.matchdaymedia.app.data.local.toEntity
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchEvent
import com.matchdaymedia.app.domain.model.MatchSquadEntry
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.ResultOverride
import com.matchdaymedia.app.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
) : MatchRepository {
    override fun observeMatches(): Flow<List<Match>> {
        return database.matchDao().observeMatches().map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeMatch(matchId: Long): Flow<Match?> {
        return database.matchDao().observeMatch(matchId).map { it?.toDomain() }
    }

    override suspend fun upsertMatch(match: Match): Long {
        return database.matchDao().upsert(match.toEntity())
    }

    override suspend fun deleteMatch(matchId: Long) {
        database.matchDao().deleteById(matchId)
    }

    override suspend fun setMatchStatus(matchId: Long, status: MatchStatus) {
        database.matchDao().updateStatus(
            matchId = matchId,
            status = status.name,
            updatedAt = System.currentTimeMillis(),
        )
    }

    override suspend fun updateScore(matchId: Long, homeScore: Int, awayScore: Int) {
        database.matchDao().updateScore(
            matchId = matchId,
            homeScore = homeScore,
            awayScore = awayScore,
            updatedAt = System.currentTimeMillis(),
        )
    }

    override fun observeEvents(matchId: Long): Flow<List<MatchEvent>> {
        return database.matchEventDao().observeByMatch(matchId).map { rows ->
            rows.map { it.toDomain() }
        }
    }

    override suspend fun addEvent(event: MatchEvent): Long {
        return database.matchEventDao().insert(event.toEntity())
    }

    override fun observeSquad(matchId: Long): Flow<List<MatchSquadEntry>> {
        return database.matchSquadDao().observeByMatch(matchId).map { rows ->
            rows.map { it.toDomain() }
        }
    }

    override suspend fun replaceMatchSquad(matchId: Long, squad: List<MatchSquadEntry>) {
        database.withTransaction {
            database.matchSquadDao().deleteByMatch(matchId)
            database.matchSquadDao().insertAll(
                squad.map { entry ->
                    entry.copy(id = 0L, matchId = matchId).toEntity()
                },
            )
        }
    }

    override fun observeOverride(matchId: Long): Flow<ResultOverride?> {
        return database.resultOverrideDao().observeByMatch(matchId).map { it?.toDomain() }
    }

    override suspend fun upsertOverride(override: ResultOverride): Long {
        return database.resultOverrideDao().upsert(override.toEntity())
    }

    override suspend fun clearOverride(matchId: Long) {
        database.resultOverrideDao().deleteByMatch(matchId)
    }
}
