package com.matchdaymedia.app.ui.graphics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.repository.GraphicRepository
import com.matchdaymedia.app.domain.repository.MatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class GraphicsHubUiState(
    val matches: List<Match> = emptyList(),
    val selectedMatchId: Long? = null,
    val selectedMatch: Match? = null,
    val graphics: List<Graphic> = emptyList(),
)

@HiltViewModel
class GraphicsHubViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val graphicRepository: GraphicRepository,
) : ViewModel() {
    private val selectedMatchId = MutableStateFlow<Long?>(null)

    private val selectedGraphics = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else graphicRepository.observeGraphics(id)
    }

    val uiState: StateFlow<GraphicsHubUiState> = combine(
        matchRepository.observeMatches(),
        selectedMatchId,
        selectedGraphics,
    ) { matches, selectedId, graphics ->
        val chosenId = selectedId ?: matches.firstOrNull()?.id
        GraphicsHubUiState(
            matches = matches.sortedByDescending { "${it.date} ${it.kickoffTime}" },
            selectedMatchId = chosenId,
            selectedMatch = matches.firstOrNull { it.id == chosenId },
            graphics = graphics,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraphicsHubUiState())

    fun selectMatch(matchId: Long) {
        selectedMatchId.value = matchId
    }
}

