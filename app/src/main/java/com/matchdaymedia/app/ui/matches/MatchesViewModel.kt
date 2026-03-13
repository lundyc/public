package com.matchdaymedia.app.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class MatchesUiState(
    val matches: List<Match> = emptyList(),
    val deletingMatchId: Long? = null,
    val message: String? = null,
)

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
) : ViewModel() {
    private val deletingMatchId = MutableStateFlow<Long?>(null)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MatchesUiState> = combine(
        matchRepository.observeMatches(),
        deletingMatchId,
        message,
    ) { matches, deletingId, currentMessage ->
        MatchesUiState(
            matches = sortMatches(matches),
            deletingMatchId = deletingId,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MatchesUiState())

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            deletingMatchId.value = matchId
            runCatching {
                matchRepository.deleteMatch(matchId)
            }.onSuccess {
                message.value = "Match deleted."
            }.onFailure {
                message.value = "Could not delete match: ${it.message ?: "unknown error"}"
            }
            deletingMatchId.value = null
        }
    }

    fun setStatus(matchId: Long, status: MatchStatus) {
        viewModelScope.launch {
            matchRepository.setMatchStatus(matchId, status)
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private fun sortMatches(matches: List<Match>): List<Match> {
        return matches.sortedBy { match ->
            UkDateTimeFormatter.toEpochMillis(
                dateInput = match.date,
                timeInput = match.kickoffTime,
            ) ?: Long.MAX_VALUE
        }
    }
}
