package com.matchdaymedia.app.data.fixtures

import androidx.room.withTransaction
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.wosfl.Fixture
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

interface FixtureRepository {
    fun getFixtures(): Flow<List<FixtureEntity>>
    suspend fun replaceFixtureEntities(fixtures: List<FixtureEntity>)
    suspend fun replaceFixtures(fixtures: List<Fixture>)
}

@Singleton
class FixtureRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
) : FixtureRepository {
    override fun getFixtures(): Flow<List<FixtureEntity>> {
        return database.fixtureDao().getFixtures()
    }

    override suspend fun replaceFixtureEntities(fixtures: List<FixtureEntity>) {
        database.withTransaction {
            database.fixtureDao().clearAll()
            database.fixtureDao().insertAll(fixtures)
        }
    }

    override suspend fun replaceFixtures(fixtures: List<Fixture>) {
        replaceFixtureEntities(
            fixtures.map { fixture ->
                FixtureEntity(
                    date = fixture.date,
                    homeTeam = fixture.homeTeam,
                    awayTeam = fixture.awayTeam,
                    venue = fixture.venue,
                    kickoff = fixture.kickoff,
                    competition = fixture.competition,
                )
            },
        )
    }
}
