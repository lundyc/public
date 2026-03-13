package com.matchdaymedia.app.ui.matchdetail

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.domain.model.EventType
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchEvent
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.MatchSquadEntry
import com.matchdaymedia.app.domain.model.ParsedTeamSheet
import com.matchdaymedia.app.domain.model.Player
import com.matchdaymedia.app.domain.model.ResultOverride
import com.matchdaymedia.app.domain.model.ResultSource
import com.matchdaymedia.app.domain.model.SyncedResult
import com.matchdaymedia.app.domain.model.TeamSide
import com.matchdaymedia.app.domain.repository.GraphicRepository
import com.matchdaymedia.app.domain.repository.MatchRepository
import com.matchdaymedia.app.domain.repository.PlayerRepository
import com.matchdaymedia.app.domain.repository.WosflRepository
import com.matchdaymedia.app.domain.usecase.ResolveDisplayedResultUseCase
import com.matchdaymedia.app.util.pdf.CometPdfParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EventDraft(
    val minute: String = "",
    val type: EventType = EventType.GOAL,
    val primaryPlayerName: String = "",
    val secondaryPlayerName: String = "",
    val teamSide: TeamSide = TeamSide.HOME,
    val notes: String = "",
)

data class ScoreOverrideDraft(
    val homeScore: String = "",
    val awayScore: String = "",
    val status: String = "FT",
    val notes: String = "",
)

data class MatchDetailUiState(
    val match: Match? = null,
    val events: List<MatchEvent> = emptyList(),
    val squadEntries: List<MatchSquadEntry> = emptyList(),
    val players: List<Player> = emptyList(),
    val graphics: List<Graphic> = emptyList(),
    val syncedResult: SyncedResult? = null,
    val override: ResultOverride? = null,
    val parsedTeamSheet: ParsedTeamSheet? = null,
    val message: String? = null,
    val eventDraft: EventDraft = EventDraft(),
    val overrideDraft: ScoreOverrideDraft = ScoreOverrideDraft(),
    val displayedHomeScore: Int = 0,
    val displayedAwayScore: Int = 0,
    val displayedStatus: String? = null,
    val overrideActive: Boolean = false,
    val source: ResultSource = ResultSource.LOCAL,
)

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val playerRepository: PlayerRepository,
    private val graphicRepository: GraphicRepository,
    private val wosflRepository: WosflRepository,
    private val parser: CometPdfParser,
    private val resolveDisplayedResult: ResolveDisplayedResultUseCase,
) : ViewModel() {
    private val selectedMatchId = MutableStateFlow<Long?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val parsedTeamSheet = MutableStateFlow<ParsedTeamSheet?>(null)
    private val eventDraft = MutableStateFlow(EventDraft())
    private val overrideDraft = MutableStateFlow(ScoreOverrideDraft())

    private val matchFlow: Flow<Match?> = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(null) else matchRepository.observeMatch(id)
    }
    private val eventsFlow: Flow<List<MatchEvent>> = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else matchRepository.observeEvents(id)
    }
    private val squadFlow: Flow<List<MatchSquadEntry>> = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else matchRepository.observeSquad(id)
    }
    private val graphicsFlow: Flow<List<Graphic>> = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else graphicRepository.observeGraphics(id)
    }
    private val overrideFlow: Flow<ResultOverride?> = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(null) else matchRepository.observeOverride(id)
    }
    private val playersFlow = playerRepository.observePlayers(activeOnly = false)

    private val syncedResultFlow: Flow<SyncedResult?> = matchFlow.flatMapLatest { match ->
        if (match == null) {
            flowOf(null)
        } else {
            wosflRepository.observeResultForFixture(match.homeTeam, match.awayTeam)
        }
    }

    private data class CoreData(
        val match: Match?,
        val events: List<MatchEvent>,
        val squadEntries: List<MatchSquadEntry>,
        val players: List<Player>,
        val graphics: List<Graphic>,
    )

    private data class SecondaryData(
        val syncedResult: SyncedResult?,
        val override: ResultOverride?,
        val parsedTeamSheet: ParsedTeamSheet?,
        val message: String?,
        val eventDraft: EventDraft,
    )

    private val coreDataFlow = combine(
        matchFlow,
        eventsFlow,
        squadFlow,
        playersFlow,
        graphicsFlow,
    ) {
            match: Match?,
            events: List<MatchEvent>,
            squadEntries: List<MatchSquadEntry>,
            players: List<Player>,
            graphics: List<Graphic>,
        ->
        CoreData(
            match = match,
            events = events,
            squadEntries = squadEntries,
            players = players,
            graphics = graphics,
        )
    }

    private val secondaryDataFlow = combine(
        syncedResultFlow,
        overrideFlow,
        parsedTeamSheet,
        message,
        eventDraft,
    ) {
            syncedResult: SyncedResult?,
            resultOverride: ResultOverride?,
            currentParsedTeamSheet: ParsedTeamSheet?,
            currentMessage: String?,
            currentEventDraft: EventDraft,
        ->
        SecondaryData(
            syncedResult = syncedResult,
            override = resultOverride,
            parsedTeamSheet = currentParsedTeamSheet,
            message = currentMessage,
            eventDraft = currentEventDraft,
        )
    }

    val uiState: StateFlow<MatchDetailUiState> = combine(
        coreDataFlow,
        secondaryDataFlow,
        overrideDraft,
    ) {
            core: CoreData,
            secondary: SecondaryData,
            overrideInput: ScoreOverrideDraft,
        ->
        if (core.match == null) {
            MatchDetailUiState(message = secondary.message)
        } else {
            val resolved = resolveDisplayedResult(core.match, secondary.override, secondary.syncedResult)
            MatchDetailUiState(
                match = core.match,
                events = core.events,
                squadEntries = core.squadEntries,
                players = core.players,
                graphics = core.graphics,
                syncedResult = secondary.syncedResult,
                override = secondary.override,
                parsedTeamSheet = secondary.parsedTeamSheet,
                message = secondary.message,
                eventDraft = secondary.eventDraft,
                overrideDraft = if (secondary.override != null) {
                    ScoreOverrideDraft(
                        homeScore = secondary.override.homeScoreOverride.toString(),
                        awayScore = secondary.override.awayScoreOverride.toString(),
                        status = secondary.override.overrideStatus ?: "FT",
                        notes = secondary.override.note.orEmpty(),
                    )
                } else {
                    overrideInput
                },
                displayedHomeScore = resolved.homeScore,
                displayedAwayScore = resolved.awayScore,
                displayedStatus = resolved.status,
                overrideActive = resolved.source == ResultSource.OVERRIDE,
                source = resolved.source,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MatchDetailUiState())

    fun loadMatch(matchId: Long) {
        if (selectedMatchId.value == matchId) return
        selectedMatchId.value = matchId
    }

    fun setStatus(status: MatchStatus) {
        viewModelScope.launch {
            selectedMatchId.value?.let { matchRepository.setMatchStatus(it, status) }
        }
    }

    fun updateScore(home: Int, away: Int) {
        viewModelScope.launch {
            selectedMatchId.value?.let { matchRepository.updateScore(it, home, away) }
        }
    }

    fun updateEventDraft(update: EventDraft.() -> EventDraft) {
        eventDraft.value = eventDraft.value.update()
    }

    fun addDraftEvent() {
        val match = uiState.value.match ?: return
        val current = eventDraft.value
        viewModelScope.launch {
            val minute = current.minute.toIntOrNull()
            val updatedHome = if (current.type == EventType.GOAL && current.teamSide == TeamSide.HOME) {
                uiState.value.displayedHomeScore + 1
            } else {
                uiState.value.displayedHomeScore
            }
            val updatedAway = if (current.type == EventType.GOAL && current.teamSide == TeamSide.AWAY) {
                uiState.value.displayedAwayScore + 1
            } else {
                uiState.value.displayedAwayScore
            }
            val event = MatchEvent(
                matchId = match.id,
                minute = minute,
                type = current.type,
                primaryPlayerName = current.primaryPlayerName.ifBlank { null },
                secondaryPlayerName = current.secondaryPlayerName.ifBlank { null },
                teamSide = current.teamSide,
                homeScoreAfter = if (current.type == EventType.GOAL) updatedHome else null,
                awayScoreAfter = if (current.type == EventType.GOAL) updatedAway else null,
                notes = current.notes,
                createdAt = System.currentTimeMillis(),
            )
            matchRepository.addEvent(event)
            if (current.type == EventType.GOAL) {
                matchRepository.updateScore(match.id, updatedHome, updatedAway)
            }
            eventDraft.value = EventDraft(type = current.type, teamSide = current.teamSide)
        }
    }

    fun addQuickEvent(type: EventType) {
        val match = uiState.value.match ?: return
        viewModelScope.launch {
            val event = MatchEvent(
                matchId = match.id,
                minute = null,
                type = type,
                teamSide = TeamSide.HOME,
                homeScoreAfter = if (type == EventType.HALF_TIME || type == EventType.FULL_TIME) uiState.value.displayedHomeScore else null,
                awayScoreAfter = if (type == EventType.HALF_TIME || type == EventType.FULL_TIME) uiState.value.displayedAwayScore else null,
                notes = "",
                createdAt = System.currentTimeMillis(),
            )
            matchRepository.addEvent(event)
            when (type) {
                EventType.KICK_OFF -> matchRepository.setMatchStatus(match.id, MatchStatus.LIVE)
                EventType.FULL_TIME -> matchRepository.setMatchStatus(match.id, MatchStatus.FINISHED)
                else -> Unit
            }
        }
    }

    fun importCometPdf(uri: Uri) {
        viewModelScope.launch {
            parser.parse(uri)
                .onSuccess { parsed ->
                    parsedTeamSheet.value = parsed
                    message.value = if (parsed.warnings.isEmpty()) {
                        "Teamsheet parsed. Confirm before applying."
                    } else {
                        parsed.warnings.joinToString(" ")
                    }
                }
                .onFailure {
                    message.value = "Could not parse PDF. You can still edit squad manually."
                }
        }
    }

    fun applyParsedTeamSheet() {
        val match = uiState.value.match ?: return
        val parsed = parsedTeamSheet.value ?: return
        val allPlayers = uiState.value.players
        val starters = parsed.starters.mapNotNull { name ->
            allPlayers.find { it.name.equals(name, ignoreCase = true) || it.name.contains(name, true) }
        }
        val subs = parsed.substitutes.mapNotNull { name ->
            allPlayers.find { it.name.equals(name, ignoreCase = true) || it.name.contains(name, true) }
        }
        viewModelScope.launch {
            val squad = buildList {
                starters.forEach { player ->
                    add(MatchSquadEntry(matchId = match.id, playerId = player.id, isStarting = true))
                }
                subs.forEachIndexed { index, player ->
                    add(
                        MatchSquadEntry(
                            matchId = match.id,
                            playerId = player.id,
                            isStarting = false,
                            benchOrder = index + 1,
                        ),
                    )
                }
            }
            if (squad.isEmpty()) {
                message.value = "No player names could be mapped. Please edit manually."
            } else {
                matchRepository.replaceMatchSquad(match.id, squad)
                message.value = "Squad imported from PDF. Review and adjust if needed."
            }
            parsedTeamSheet.value = null
        }
    }

    fun updateOverrideDraft(update: ScoreOverrideDraft.() -> ScoreOverrideDraft) {
        overrideDraft.value = overrideDraft.value.update()
    }

    fun saveOverride() {
        val match = uiState.value.match ?: return
        val input = overrideDraft.value
        val home = input.homeScore.toIntOrNull()
        val away = input.awayScore.toIntOrNull()
        if (home == null || away == null) {
            message.value = "Override scores must be valid numbers."
            return
        }
        viewModelScope.launch {
            matchRepository.upsertOverride(
                ResultOverride(
                    matchId = match.id,
                    homeScoreOverride = home,
                    awayScoreOverride = away,
                    overrideStatus = input.status.ifBlank { null },
                    note = input.notes.ifBlank { null },
                    updatedAt = System.currentTimeMillis(),
                ),
            )
            message.value = "Manual override saved."
        }
    }

    fun clearOverride() {
        viewModelScope.launch {
            selectedMatchId.value?.let {
                matchRepository.clearOverride(it)
                message.value = "Override removed."
            }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    fun teamName(side: TeamSide): String {
        val match = uiState.value.match ?: return side.name
        return if (side == TeamSide.HOME) match.homeTeam else match.awayTeam
    }

    fun playerName(playerId: Long): String {
        return uiState.value.players.firstOrNull { it.id == playerId }?.name ?: "Unknown"
    }

    fun graphicTypesForQuickCreate(): List<GraphicType> {
        return listOf(
            GraphicType.STARTING_XI,
            GraphicType.KICK_OFF,
            GraphicType.GOAL,
            GraphicType.HALF_TIME,
            GraphicType.FULL_TIME,
            GraphicType.MAN_OF_THE_MATCH,
        )
    }
}
