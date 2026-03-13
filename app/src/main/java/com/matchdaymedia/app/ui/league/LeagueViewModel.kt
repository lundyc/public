package com.matchdaymedia.app.ui.league

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.config.ClubConfig
import com.matchdaymedia.app.data.config.ClubConfigRepository
import com.matchdaymedia.app.data.config.CompetitionConfigRepository
import com.matchdaymedia.app.data.fixtures.FixtureRepository
import com.matchdaymedia.app.data.opponents.OpponentRepository
import com.matchdaymedia.app.data.wosfl.Fixture
import com.matchdaymedia.app.data.wosfl.ScrapedResult
import com.matchdaymedia.app.data.wosfl.StandingRow
import com.matchdaymedia.app.data.wosfl.WosflScraper
import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import com.matchdaymedia.app.domain.repository.WosflRepository
import com.matchdaymedia.app.util.UkDateTimeFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LeagueUiState(
    val fixtures: List<SyncedFixture> = emptyList(),
    val results: List<SyncedResult> = emptyList(),
    val table: List<SyncedLeagueRow> = emptyList(),
    val syncing: Boolean = false,
    val syncingFixtures: Boolean = false,
    val syncingStandings: Boolean = false,
    val localFixtureCount: Int = 0,
    val activeCompetitionLabel: String? = null,
    val message: String? = null,
)

@HiltViewModel
class LeagueViewModel @Inject constructor(
    private val wosflRepository: WosflRepository,
    private val clubConfigRepository: ClubConfigRepository,
    private val competitionConfigRepository: CompetitionConfigRepository,
    private val scraper: WosflScraper,
    private val fixtureRepository: FixtureRepository,
    private val opponentRepository: OpponentRepository,
) : ViewModel() {
    private val syncingState = MutableStateFlow(false)
    private val syncingFixturesState = MutableStateFlow(false)
    private val syncingStandingsState = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private val scrapedStandingsState = MutableStateFlow<List<SyncedLeagueRow>>(emptyList())

    private data class CoreState(
        val fixtures: List<SyncedFixture>,
        val results: List<SyncedResult>,
        val table: List<SyncedLeagueRow>,
        val syncing: Boolean,
        val localFixtureCount: Int,
        val activeCompetitionLabel: String?,
    )

    private data class WosflData(
        val fixtures: List<SyncedFixture>,
        val results: List<SyncedResult>,
        val table: List<SyncedLeagueRow>,
    )

    private val wosflData = combine(
        wosflRepository.observeFixtures(),
        wosflRepository.observeResults(),
        wosflRepository.observeLeagueRows(),
    ) { fixtures: List<SyncedFixture>, results: List<SyncedResult>, table: List<SyncedLeagueRow> ->
        WosflData(fixtures = fixtures, results = results, table = table)
    }

    private val coreState = combine(
        wosflData,
        syncingState,
        fixtureRepository.getFixtures(),
        competitionConfigRepository.observeConfigs(),
    ) { wosfl, syncing, localFixtures, competitionConfigs ->
        val activeConfig = competitionConfigs.firstOrNull { it.isActive } ?: competitionConfigs.firstOrNull()
        CoreState(
            fixtures = sortFixturesByNearest(wosfl.fixtures),
            results = sortResultsByRecent(wosfl.results),
            table = wosfl.table,
            syncing = syncing,
            localFixtureCount = localFixtures.size,
            activeCompetitionLabel = activeConfig?.let { "${it.competitionName} (${it.season})" },
        )
    }

    val uiState: StateFlow<LeagueUiState> = combine(
        coreState,
        syncingFixturesState,
        syncingStandingsState,
        scrapedStandingsState,
        message,
    ) { core, syncingFixtures, syncingStandings, scrapedStandings, message ->
        LeagueUiState(
            fixtures = core.fixtures,
            results = core.results,
            table = scrapedStandings.ifEmpty { core.table },
            syncing = core.syncing,
            syncingFixtures = syncingFixtures,
            syncingStandings = syncingStandings,
            localFixtureCount = core.localFixtureCount,
            activeCompetitionLabel = core.activeCompetitionLabel,
            message = message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LeagueUiState())

    fun syncNow() {
        viewModelScope.launch {
            syncingState.value = true
            val clubConfig = clubConfigRepository.getClubConfig()
            val hasFixturesUrl = clubConfig.fixturesUrl.isNotBlank()
            val hasResultsUrl = clubConfig.resultsUrl.isNotBlank()

            if (!hasFixturesUrl && !hasResultsUrl) {
                runCatching { wosflRepository.syncAll() }
                    .onFailure { message.value = "WOSFL sync failed: ${it.message ?: "Unknown error"}" }
                syncingState.value = false
                return@launch
            }

            runCatching {
                val fixtureCount = if (hasFixturesUrl) syncFixturesFromUrl(clubConfig) else null
                val resultCount = if (hasResultsUrl) syncResultsFromUrl(clubConfig) else null
                fixtureCount to resultCount
            }.onSuccess { (fixtureCount, resultCount) ->
                val parts = buildList {
                    fixtureCount?.let { add("$it fixtures") }
                    resultCount?.let { add("$it results") }
                }
                message.value = "Synced ${parts.joinToString(" and ")} from configured URLs."
            }.onFailure { throwable ->
                message.value = when (throwable) {
                    is IllegalArgumentException -> throwable.message
                    else -> "WOSFL sync failed: ${throwable.message ?: "network or parsing error"}"
                }
            }
            syncingState.value = false
        }
    }

    fun syncWosflFixtures() {
        viewModelScope.launch {
            syncingFixturesState.value = true
            val clubConfig = clubConfigRepository.getClubConfig()
            if (clubConfig.fixturesUrl.isBlank()) {
                message.value = "Add a WOSFL Fixtures URL in Club Setup first."
                syncingFixturesState.value = false
                return@launch
            }

            runCatching {
                syncFixturesFromUrl(clubConfig)
            }.onSuccess { count ->
                message.value = "Synced $count fixtures from configured URL."
            }.onFailure { throwable ->
                message.value = when (throwable) {
                    is IllegalArgumentException -> throwable.message
                    else -> "Fixture sync failed: ${throwable.message ?: "network or parsing error"}"
                }
            }
            syncingFixturesState.value = false
        }
    }

    fun syncWosflResults() {
        viewModelScope.launch {
            syncingState.value = true
            val clubConfig = clubConfigRepository.getClubConfig()
            if (clubConfig.resultsUrl.isBlank()) {
                message.value = "Add a WOSFL Results URL in Club Setup first."
                syncingState.value = false
                return@launch
            }

            runCatching {
                syncResultsFromUrl(clubConfig)
            }.onSuccess { count ->
                message.value = "Synced $count results from configured URL."
            }.onFailure { throwable ->
                message.value = when (throwable) {
                    is IllegalArgumentException -> throwable.message
                    else -> "Results sync failed: ${throwable.message ?: "network or parsing error"}"
                }
            }
            syncingState.value = false
        }
    }

    fun syncStandingsFromActiveCompetition() {
        viewModelScope.launch {
            syncingStandingsState.value = true
            val activeConfig = competitionConfigRepository.getActiveConfig()
            if (activeConfig == null) {
                message.value = "Add a competition/season in Settings first."
                syncingStandingsState.value = false
                return@launch
            }
            if (activeConfig.standingsUrl.isBlank()) {
                message.value = "Active competition has no standings URL."
                syncingStandingsState.value = false
                return@launch
            }

            runCatching {
                scraper.fetchStandings(activeConfig.standingsUrl)
                    .mapIndexed { index, row -> row.toSyncedLeagueRow(index) }
            }.onSuccess { rows ->
                scrapedStandingsState.value = rows
                message.value = "Standings synced from ${activeConfig.competitionName}."
            }.onFailure { throwable ->
                message.value = when (throwable) {
                    is IllegalArgumentException -> throwable.message
                    else -> "Standings sync failed: ${throwable.message ?: "network or parsing error"}"
                }
            }
            syncingStandingsState.value = false
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private suspend fun syncFixturesFromUrl(clubConfig: ClubConfig): Int {
        val fixtures = scraper.fetchFixtures(clubConfig.fixturesUrl)
        fixtureRepository.replaceFixtures(fixtures)
        updateOpponentsFromFixtures(fixtures, clubConfig.clubName)
        wosflRepository.replaceFixtures(
            fixtures.mapIndexed { index, fixture -> fixture.toSyncedFixture(index) },
        )
        return fixtures.size
    }

    private suspend fun syncResultsFromUrl(clubConfig: ClubConfig): Int {
        val results = scraper.fetchResults(clubConfig.resultsUrl)
        wosflRepository.replaceResults(
            results.mapIndexed { index, result -> result.toSyncedResult(index) },
        )
        return results.size
    }

    private suspend fun updateOpponentsFromFixtures(
        fixtures: List<Fixture>,
        clubName: String,
    ) {
        val opponents = fixtures.mapNotNull { fixture ->
            when {
                fixture.homeTeam.equals(clubName, ignoreCase = true) -> fixture.awayTeam
                fixture.awayTeam.equals(clubName, ignoreCase = true) -> fixture.homeTeam
                else -> null
            }
        }
        opponentRepository.replaceOpponents(opponents)
    }

    private fun StandingRow.toSyncedLeagueRow(index: Int): SyncedLeagueRow {
        return SyncedLeagueRow(
            id = "scraped_${position}_$index",
            position = position,
            team = team,
            played = played,
            won = won,
            drawn = drawn,
            lost = lost,
            goalsFor = goalsFor,
            goalsAgainst = goalsAgainst,
            goalDifference = goalDifference,
            points = points,
        )
    }

    private fun Fixture.toSyncedFixture(index: Int): SyncedFixture {
        return SyncedFixture(
            id = "fixture_${index}_${date}_${homeTeam}_${awayTeam}".toSafeId(),
            date = date,
            kickoffTime = kickoff,
            competition = competition,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            venue = venue,
        )
    }

    private fun ScrapedResult.toSyncedResult(index: Int): SyncedResult {
        return SyncedResult(
            id = "result_${index}_${date}_${homeTeam}_${awayTeam}".toSafeId(),
            date = date,
            competition = competition,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeScore = homeScore,
            awayScore = awayScore,
            status = status,
        )
    }

    private fun sortFixturesByNearest(fixtures: List<SyncedFixture>): List<SyncedFixture> {
        return fixtures.sortedBy { fixture ->
            UkDateTimeFormatter.toEpochMillis(
                dateInput = fixture.date,
                timeInput = fixture.kickoffTime,
            ) ?: Long.MAX_VALUE
        }
    }

    private fun sortResultsByRecent(results: List<SyncedResult>): List<SyncedResult> {
        return results.sortedByDescending { result ->
            UkDateTimeFormatter.toEpochMillis(dateInput = result.date) ?: Long.MIN_VALUE
        }
    }

    private fun String.toSafeId(): String {
        return lowercase()
            .replace(ID_SANITIZE_REGEX, "_")
            .trim('_')
            .ifBlank { "item" }
    }

    private companion object {
        val ID_SANITIZE_REGEX = Regex("[^a-z0-9]+")
    }
}
