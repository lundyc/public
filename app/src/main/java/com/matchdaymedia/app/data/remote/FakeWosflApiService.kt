package com.matchdaymedia.app.data.remote

import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeWosflApiService @Inject constructor() : WosflApiService {
    override suspend fun fetchFixtures(): List<SyncedFixture> {
        delay(500)
        return listOf(
            SyncedFixture(
                id = "fx_001",
                date = "2026-03-14",
                kickoffTime = "14:00",
                competition = "WOSFL Fourth Division",
                homeTeam = "St Peter's",
                awayTeam = "Saltcoats Victoria",
                venue = "New Western Park",
            ),
            SyncedFixture(
                id = "fx_002",
                date = "2026-03-21",
                kickoffTime = "14:00",
                competition = "WOSFL Fourth Division",
                homeTeam = "Kello Rovers",
                awayTeam = "St Peter's",
                venue = "Nithside Park",
            ),
        )
    }

    override suspend fun fetchResults(): List<SyncedResult> {
        delay(500)
        return listOf(
            SyncedResult(
                id = "rs_001",
                date = "2026-03-07",
                competition = "WOSFL Fourth Division",
                homeTeam = "St Peter's",
                awayTeam = "Ardrossan Winton Rovers",
                homeScore = 2,
                awayScore = 1,
                status = "FT",
            ),
            SyncedResult(
                id = "rs_002",
                date = "2026-03-10",
                competition = "WOSFL Fourth Division",
                homeTeam = "Saltcoats Victoria",
                awayTeam = "Kello Rovers",
                homeScore = 0,
                awayScore = 0,
                status = "FT",
            ),
        )
    }

    override suspend fun fetchLeagueTable(): List<SyncedLeagueRow> {
        delay(500)
        return listOf(
            SyncedLeagueRow("lg_001", 1, "Kello Rovers", 20, 14, 3, 3, 52, 21, 31, 45),
            SyncedLeagueRow("lg_002", 2, "St Peter's", 20, 13, 4, 3, 48, 20, 28, 43),
            SyncedLeagueRow("lg_003", 3, "Saltcoats Victoria", 20, 12, 5, 3, 39, 19, 20, 41),
            SyncedLeagueRow("lg_004", 4, "Ardrossan Winton Rovers", 20, 10, 5, 5, 35, 23, 12, 35),
        )
    }
}

