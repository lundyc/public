package com.matchdaymedia.app.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.ResultOverride
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class MatchRepositoryImplTest {
    private lateinit var db: MatchdayDatabase
    private lateinit var repository: MatchRepositoryImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MatchdayDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = MatchRepositoryImpl(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `upsert and observe match`() = runTest {
        val now = System.currentTimeMillis()
        val id = repository.upsertMatch(
            Match(
                date = "2026-03-14",
                kickoffTime = "14:00",
                competition = "WOSFL Fourth Division",
                homeTeam = "St Peter's",
                awayTeam = "Saltcoats Victoria",
                venue = "New Western Park",
                isHome = true,
                status = MatchStatus.UPCOMING,
                homeScore = 0,
                awayScore = 0,
                createdAt = now,
                updatedAt = now,
            ),
        )
        repository.observeMatch(id).test {
            val item = awaitItem()
            assertThat(item).isNotNull()
            assertThat(item?.homeTeam).isEqualTo("St Peter's")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `result override can be saved and observed`() = runTest {
        val now = System.currentTimeMillis()
        val matchId = repository.upsertMatch(
            Match(
                date = "2026-03-14",
                kickoffTime = "14:00",
                competition = "WOSFL Fourth Division",
                homeTeam = "St Peter's",
                awayTeam = "Saltcoats Victoria",
                venue = "New Western Park",
                isHome = true,
                status = MatchStatus.UPCOMING,
                homeScore = 0,
                awayScore = 0,
                createdAt = now,
                updatedAt = now,
            ),
        )

        repository.upsertOverride(
            ResultOverride(
                matchId = matchId,
                homeScoreOverride = 2,
                awayScoreOverride = 1,
                overrideStatus = "FT",
                note = "Manual",
                updatedAt = now,
            ),
        )

        repository.observeOverride(matchId).test {
            val item = awaitItem()
            assertThat(item?.homeScoreOverride).isEqualTo(2)
            assertThat(item?.awayScoreOverride).isEqualTo(1)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

