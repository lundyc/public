package com.matchdaymedia.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.config.ClubConfig
import com.matchdaymedia.app.data.config.ClubConfigRepository
import com.matchdaymedia.app.domain.repository.BrandingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClubSetupUiState(
    val config: ClubConfig = ClubConfig(
        clubName = "St Peter's",
        fixturesUrl = "",
        resultsUrl = "",
        badgeUri = null,
        primaryColor = "#144A86",
        secondaryColor = "#E5E9F0",
    ),
    val saving: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class ClubConfigViewModel @Inject constructor(
    private val repository: ClubConfigRepository,
    private val brandingRepository: BrandingRepository,
) : ViewModel() {
    private val draft = MutableStateFlow<ClubConfig?>(null)
    private val saving = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ClubSetupUiState> = combine(
        repository.observeClubConfig(),
        draft,
        saving,
        message,
    ) {
            saved: ClubConfig,
            currentDraft: ClubConfig?,
            isSaving: Boolean,
            currentMessage: String?,
        ->
        ClubSetupUiState(
            config = currentDraft ?: saved,
            saving = isSaving,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClubSetupUiState())

    fun updateClubName(value: String) = mutateConfig { copy(clubName = value) }
    fun updateFixturesUrl(value: String) = mutateConfig { copy(fixturesUrl = value) }
    fun updateResultsUrl(value: String) = mutateConfig { copy(resultsUrl = value) }
    fun updateBadgeUri(value: String?) = mutateConfig { copy(badgeUri = value) }
    fun updatePrimaryColor(value: String) = mutateConfig { copy(primaryColor = value) }
    fun updateSecondaryColor(value: String) = mutateConfig { copy(secondaryColor = value) }

    fun save() {
        viewModelScope.launch {
            val config = uiState.value.config
            saving.value = true
            runCatching {
                repository.saveClubConfig(config)
                syncBranding(config)
            }.onSuccess {
                message.value = "Club setup saved."
                draft.value = null
            }.onFailure {
                message.value = "Could not save club setup."
            }
            saving.value = false
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private fun mutateConfig(block: ClubConfig.() -> ClubConfig) {
        val current = draft.value ?: uiState.value.config
        draft.value = current.block()
    }

    private suspend fun syncBranding(config: ClubConfig) {
        val currentBranding = brandingRepository.observeBranding().first()
        brandingRepository.updateBranding(
            currentBranding.copy(
                clubName = config.clubName,
                clubBadgeUri = config.badgeUri,
                primaryColor = parseColor(config.primaryColor, currentBranding.primaryColor),
                secondaryColor = parseColor(config.secondaryColor, currentBranding.secondaryColor),
            ),
        )
    }

    private fun parseColor(input: String, fallback: Long): Long {
        return runCatching {
            val normalized = input.trim().removePrefix("#")
            val parsed = normalized.toLong(16)
            if (normalized.length <= 6) (0xFF000000 or parsed) else parsed
        }.getOrDefault(fallback)
    }
}
