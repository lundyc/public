package com.matchdaymedia.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.repository.GraphicRepository
import com.matchdaymedia.app.domain.repository.MatchRepository
import com.matchdaymedia.app.domain.repository.WosflRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val nextMatch: Match? = null,
    val liveMatch: Match? = null,
    val recentMatches: List<Match> = emptyList(),
    val recentGraphics: List<Graphic> = emptyList(),
    val syncing: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val graphicRepository: GraphicRepository,
    private val wosflRepository: WosflRepository,
) : ViewModel() {
    private val syncing = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        matchRepository.observeMatches(),
        graphicRepository.observeRecentGraphics(limit = 8),
        syncing,
        message,
    ) { matches, graphics, isSyncing, currentMessage ->
        val nextMatch = matches
            .filter { it.status == MatchStatus.UPCOMING }
            .sortedBy { "${it.date} ${it.kickoffTime}" }
            .firstOrNull()
        val liveMatch = matches.firstOrNull { it.status == MatchStatus.LIVE }
        DashboardUiState(
            nextMatch = nextMatch,
            liveMatch = liveMatch,
            recentMatches = matches.sortedByDescending { "${it.date} ${it.kickoffTime}" }.take(5),
            recentGraphics = graphics,
            syncing = isSyncing,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    fun syncNow() {
        viewModelScope.launch {
            syncing.value = true
            message.value = null
            runCatching { wosflRepository.syncAll() }
                .onSuccess { message.value = "WOSFL sync complete." }
                .onFailure { message.value = "Sync failed: ${it.message ?: "Unknown error"}" }
            syncing.value = false
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    fun defaultQuickGraphicType(): GraphicType = GraphicType.KICK_OFF
}
