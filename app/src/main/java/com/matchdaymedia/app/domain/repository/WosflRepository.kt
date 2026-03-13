package com.matchdaymedia.app.domain.repository

import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import kotlinx.coroutines.flow.Flow

interface WosflRepository {
    fun observeFixtures(): Flow<List<SyncedFixture>>
    fun observeResults(): Flow<List<SyncedResult>>
    fun observeLeagueRows(): Flow<List<SyncedLeagueRow>>
    fun observeResultForFixture(homeTeam: String, awayTeam: String): Flow<SyncedResult?>
    suspend fun replaceFixtures(fixtures: List<SyncedFixture>)
    suspend fun replaceResults(results: List<SyncedResult>)
    suspend fun syncAll()
}
