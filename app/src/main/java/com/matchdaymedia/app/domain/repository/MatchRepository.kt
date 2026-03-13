package com.matchdaymedia.app.domain.repository

import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchEvent
import com.matchdaymedia.app.domain.model.MatchSquadEntry
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.ResultOverride
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    fun observeMatches(): Flow<List<Match>>
    fun observeMatch(matchId: Long): Flow<Match?>
    suspend fun upsertMatch(match: Match): Long
    suspend fun deleteMatch(matchId: Long)
    suspend fun setMatchStatus(matchId: Long, status: MatchStatus)
    suspend fun updateScore(matchId: Long, homeScore: Int, awayScore: Int)

    fun observeEvents(matchId: Long): Flow<List<MatchEvent>>
    suspend fun addEvent(event: MatchEvent): Long

    fun observeSquad(matchId: Long): Flow<List<MatchSquadEntry>>
    suspend fun replaceMatchSquad(matchId: Long, squad: List<MatchSquadEntry>)

    fun observeOverride(matchId: Long): Flow<ResultOverride?>
    suspend fun upsertOverride(override: ResultOverride): Long
    suspend fun clearOverride(matchId: Long)
}
