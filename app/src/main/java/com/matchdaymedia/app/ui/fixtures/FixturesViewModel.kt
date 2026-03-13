package com.matchdaymedia.app.ui.fixtures

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.config.ClubConfigRepository
import com.matchdaymedia.app.data.fixtures.FixtureEntity
import com.matchdaymedia.app.data.fixtures.FixtureRepository
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.repository.MatchRepository
import com.matchdaymedia.app.util.UkDateTimeFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FixturesUiState(
    val fixtures: List<FixtureEntity> = emptyList(),
    val importingFixtureId: Int? = null,
    val message: String? = null,
)

@HiltViewModel
class FixturesViewModel @Inject constructor(
    private val fixtureRepository: FixtureRepository,
    private val clubConfigRepository: ClubConfigRepository,
    private val matchRepository: MatchRepository,
) : ViewModel() {
    private val importingFixtureId = MutableStateFlow<Int?>(null)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FixturesUiState> = combine(
        fixtureRepository.getFixtures(),
        importingFixtureId,
        message,
    ) { fixtures: List<FixtureEntity>, importingId: Int?, currentMessage: String? ->
        FixturesUiState(
            fixtures = fixtures.sortedBy { fixture ->
                UkDateTimeFormatter.toEpochMillis(
                    dateInput = fixture.date,
                    timeInput = fixture.kickoff,
                ) ?: Long.MAX_VALUE
            },
            importingFixtureId = importingId,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FixturesUiState())

    fun importFixtureAsMatch(fixture: FixtureEntity) {
        viewModelScope.launch {
            importingFixtureId.value = fixture.id
            val clubConfig = clubConfigRepository.getClubConfig()
            val now = System.currentTimeMillis()

            runCatching {
                matchRepository.upsertMatch(
                    Match(
                        date = UkDateTimeFormatter.toStorageIsoDate(fixture.date.trim()),
                        kickoffTime = UkDateTimeFormatter.toUkTimeDisplay(
                            fixture.kickoff.ifBlank { UkDateTimeFormatter.defaultKickoff() },
                        ),
                        competition = fixture.competition.ifBlank { "WOSFL Fixture" },
                        homeTeam = fixture.homeTeam,
                        awayTeam = fixture.awayTeam,
                        venue = fixture.venue.ifBlank { "TBC" },
                        isHome = fixture.homeTeam.equals(clubConfig.clubName, ignoreCase = true),
                        status = MatchStatus.UPCOMING,
                        homeScore = 0,
                        awayScore = 0,
                        notes = "Imported from WOSFL fixtures sync.",
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }.onSuccess {
                message.value = "Fixture imported as match."
            }.onFailure {
                message.value = "Could not import fixture: ${it.message ?: "invalid data or duplicate"}"
            }

            importingFixtureId.value = null
        }
    }

    fun consumeMessage() {
        message.value = null
    }
}
