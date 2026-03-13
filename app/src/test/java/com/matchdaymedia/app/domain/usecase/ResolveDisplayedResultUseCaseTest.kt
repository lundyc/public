package com.matchdaymedia.app.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.ResultOverride
import com.matchdaymedia.app.domain.model.ResultSource
import com.matchdaymedia.app.domain.model.SyncedResult
import org.junit.Test

class ResolveDisplayedResultUseCaseTest {
    private val useCase = ResolveDisplayedResultUseCase()

    private val match = Match(
        id = 1,
        date = "2026-03-14",
        kickoffTime = "14:00",
        competition = "WOSFL Fourth Division",
        homeTeam = "St Peter's",
        awayTeam = "Saltcoats Victoria",
        venue = "New Western Park",
        isHome = true,
        status = MatchStatus.LIVE,
        homeScore = 1,
        awayScore = 0,
        createdAt = 1L,
        updatedAt = 1L,
    )

    @Test
    fun `uses override result when active`() {
        val override = ResultOverride(
            matchId = 1L,
            homeScoreOverride = 2,
            awayScoreOverride = 2,
            overrideStatus = "FT",
            note = "Manual correction",
            updatedAt = 10L,
        )
        val synced = SyncedResult(
            id = "1",
            date = "2026-03-14",
            competition = "WOSFL Fourth Division",
            homeTeam = "St Peter's",
            awayTeam = "Saltcoats Victoria",
            homeScore = 1,
            awayScore = 1,
            status = "FT",
        )

        val result = useCase(match, override, synced)
        assertThat(result.source).isEqualTo(ResultSource.OVERRIDE)
        assertThat(result.homeScore).isEqualTo(2)
        assertThat(result.awayScore).isEqualTo(2)
    }

    @Test
    fun `uses synced result when no override`() {
        val synced = SyncedResult(
            id = "1",
            date = "2026-03-14",
            competition = "WOSFL Fourth Division",
            homeTeam = "St Peter's",
            awayTeam = "Saltcoats Victoria",
            homeScore = 3,
            awayScore = 1,
            status = "FT",
        )

        val result = useCase(match, null, synced)
        assertThat(result.source).isEqualTo(ResultSource.SYNCED)
        assertThat(result.homeScore).isEqualTo(3)
        assertThat(result.awayScore).isEqualTo(1)
    }

    @Test
    fun `falls back to local match score when no override or synced data`() {
        val result = useCase(match, null, null)
        assertThat(result.source).isEqualTo(ResultSource.LOCAL)
        assertThat(result.homeScore).isEqualTo(1)
        assertThat(result.awayScore).isEqualTo(0)
    }
}

