package com.matchdaymedia.app.data.repository

import androidx.room.withTransaction
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.toDomain
import com.matchdaymedia.app.data.local.toEntity
import com.matchdaymedia.app.data.remote.WosflApiService
import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import com.matchdaymedia.app.domain.repository.WosflRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WosflRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
    private val apiService: WosflApiService,
) : WosflRepository {
    override fun observeFixtures(): Flow<List<SyncedFixture>> {
        return database.syncedFixtureDao().observeFixtures().map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeResults(): Flow<List<SyncedResult>> {
        return database.syncedResultDao().observeResults().map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeLeagueRows(): Flow<List<SyncedLeagueRow>> {
        return database.syncedLeagueRowDao().observeRows().map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeResultForFixture(homeTeam: String, awayTeam: String): Flow<SyncedResult?> {
        return database.syncedResultDao().observeByFixture(homeTeam, awayTeam).map { it?.toDomain() }
    }

    override suspend fun replaceFixtures(fixtures: List<SyncedFixture>) {
        database.withTransaction {
            database.syncedFixtureDao().clear()
            database.syncedFixtureDao().insertAll(fixtures.map { it.toEntity() })
        }
    }

    override suspend fun replaceResults(results: List<SyncedResult>) {
        database.withTransaction {
            database.syncedResultDao().clear()
            database.syncedResultDao().insertAll(results.map { it.toEntity() })
        }
    }

    override suspend fun syncAll() {
        val fixtures = apiService.fetchFixtures()
        val results = apiService.fetchResults()
        val table = apiService.fetchLeagueTable()
        database.withTransaction {
            database.syncedFixtureDao().clear()
            database.syncedFixtureDao().insertAll(fixtures.map { it.toEntity() })
            database.syncedResultDao().clear()
            database.syncedResultDao().insertAll(results.map { it.toEntity() })
            database.syncedLeagueRowDao().clear()
            database.syncedLeagueRowDao().insertAll(table.map { it.toEntity() })
        }
    }
}
