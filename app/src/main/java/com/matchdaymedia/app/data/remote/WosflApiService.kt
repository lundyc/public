package com.matchdaymedia.app.data.remote

import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult

interface WosflApiService {
    suspend fun fetchFixtures(): List<SyncedFixture>
    suspend fun fetchResults(): List<SyncedResult>
    suspend fun fetchLeagueTable(): List<SyncedLeagueRow>
}

