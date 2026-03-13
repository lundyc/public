package com.matchdaymedia.app.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.config.ClubConfigRepository
import com.matchdaymedia.app.data.config.CompetitionConfigRepository
import com.matchdaymedia.app.data.opponents.OpponentRepository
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MatchEditorForm(
    val date: String = UkDateTimeFormatter.toUkDateDisplay(UkDateTimeFormatter.defaultIsoDateToday()),
    val kickoffTime: String = UkDateTimeFormatter.defaultKickoff(),
    val competition: String = "",
    val homeTeam: String = "",
    val awayTeam: String = "",
    val venue: String = "New Western Park",
    val isHome: Boolean = true,
    val opponentBadgeUri: String? = null,
    val competitionBadgeUri: String? = null,
    val notes: String = "",
    val status: MatchStatus = MatchStatus.UPCOMING,
    val homeScore: Int = 0,
    val awayScore: Int = 0,
)

data class MatchEditorUiState(
    val form: MatchEditorForm = MatchEditorForm(),
    val opponents: List<String> = emptyList(),
    val competitions: List<String> = emptyList(),
    val isEditing: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class MatchEditorViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val clubConfigRepository: ClubConfigRepository,
    private val competitionConfigRepository: CompetitionConfigRepository,
    private val opponentRepository: OpponentRepository,
) : ViewModel() {
    private val form = MutableStateFlow(MatchEditorForm())
    private val editingMatchId = MutableStateFlow<Long?>(null)
    private val loading = MutableStateFlow(false)
    private val saving = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private var loadedCreatedAt: Long? = null

    private val competitions = competitionConfigRepository.observeConfigs().map { configs ->
        configs.map { it.competitionName }.distinct()
    }

    private data class EditorCoreState(
        val form: MatchEditorForm,
        val isEditing: Boolean,
        val loading: Boolean,
        val saving: Boolean,
    )

    private data class EditorLookupState(
        val opponents: List<String>,
        val competitions: List<String>,
    )

    private val coreState = combine(
        form,
        editingMatchId,
        loading,
        saving,
    ) { currentForm, currentMatchId, isLoading, isSaving ->
        EditorCoreState(
            form = currentForm,
            isEditing = currentMatchId != null,
            loading = isLoading,
            saving = isSaving,
        )
    }

    private val lookupState = combine(
        opponentRepository.observeOpponents(),
        competitions,
    ) { opponents, competitionNames ->
        EditorLookupState(
            opponents = opponents,
            competitions = competitionNames,
        )
    }

    val uiState: StateFlow<MatchEditorUiState> = combine(
        coreState,
        lookupState,
        message,
    ) { core, lookup, currentMessage ->
        MatchEditorUiState(
            form = core.form,
            opponents = lookup.opponents,
            competitions = lookup.competitions,
            isEditing = core.isEditing,
            loading = core.loading,
            saving = core.saving,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MatchEditorUiState())

    fun startCreate() {
        viewModelScope.launch {
            val club = clubConfigRepository.getClubConfig()
            val activeCompetition = competitionConfigRepository.getActiveConfig()?.competitionName
                ?: "WOSFL Fourth Division"
            editingMatchId.value = null
            loadedCreatedAt = null
            form.value = MatchEditorForm(
                homeTeam = club.clubName,
                competition = activeCompetition,
            )
        }
    }

    fun loadForEdit(matchId: Long) {
        if (editingMatchId.value == matchId && !loading.value) return
        viewModelScope.launch {
            loading.value = true
            val match = matchRepository.observeMatch(matchId).first()
            if (match == null) {
                message.value = "Match not found."
                loading.value = false
                return@launch
            }

            editingMatchId.value = match.id
            loadedCreatedAt = match.createdAt
            form.value = MatchEditorForm(
                date = UkDateTimeFormatter.toUkDateDisplay(match.date),
                kickoffTime = UkDateTimeFormatter.toUkTimeDisplay(match.kickoffTime),
                competition = match.competition,
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam,
                venue = match.venue,
                isHome = match.isHome,
                opponentBadgeUri = match.opponentBadgeUri,
                competitionBadgeUri = match.competitionBadgeUri,
                notes = match.notes,
                status = match.status,
                homeScore = match.homeScore,
                awayScore = match.awayScore,
            )
            loading.value = false
        }
    }

    fun saveMatch() {
        viewModelScope.launch {
            val input = form.value
            val now = System.currentTimeMillis()
            val matchId = editingMatchId.value ?: 0L
            val createdAt = loadedCreatedAt ?: now

            saving.value = true
            runCatching {
                matchRepository.upsertMatch(
                    Match(
                        id = matchId,
                        date = UkDateTimeFormatter.toStorageIsoDate(input.date),
                        kickoffTime = UkDateTimeFormatter.toUkTimeDisplay(input.kickoffTime),
                        competition = input.competition,
                        homeTeam = input.homeTeam,
                        awayTeam = input.awayTeam,
                        venue = input.venue,
                        isHome = input.isHome,
                        status = input.status,
                        homeScore = input.homeScore,
                        awayScore = input.awayScore,
                        notes = input.notes,
                        opponentBadgeUri = input.opponentBadgeUri,
                        competitionBadgeUri = input.competitionBadgeUri,
                        createdAt = createdAt,
                        updatedAt = now,
                    ),
                )
            }.onSuccess {
                message.value = if (matchId == 0L) "Match created." else "Match updated."
                if (matchId == 0L) {
                    startCreate()
                }
            }.onFailure {
                message.value = "Could not save match: ${it.message ?: "duplicate or invalid input"}"
            }
            saving.value = false
        }
    }

    fun updateDate(value: String) = updateForm { copy(date = value) }
    fun updateKickoff(value: String) = updateForm { copy(kickoffTime = value) }
    fun updateCompetition(value: String) = updateForm { copy(competition = value) }
    fun updateHomeTeam(value: String) = updateForm { copy(homeTeam = value) }
    fun updateAwayTeam(value: String) = updateForm { copy(awayTeam = value) }
    fun selectOpponent(name: String) = updateForm {
        if (isHome) copy(awayTeam = name) else copy(homeTeam = name)
    }
    fun updateVenue(value: String) = updateForm { copy(venue = value) }
    fun updateIsHome(value: Boolean) = updateForm { copy(isHome = value) }
    fun updateNotes(value: String) = updateForm { copy(notes = value) }
    fun updateOpponentBadgeUri(value: String?) = updateForm { copy(opponentBadgeUri = value) }
    fun updateCompetitionBadgeUri(value: String?) = updateForm { copy(competitionBadgeUri = value) }
    fun updateStatus(value: MatchStatus) = updateForm { copy(status = value) }

    fun consumeMessage() {
        message.value = null
    }

    private fun updateForm(block: MatchEditorForm.() -> MatchEditorForm) {
        form.value = form.value.block()
    }
}
