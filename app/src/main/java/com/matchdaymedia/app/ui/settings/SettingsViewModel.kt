package com.matchdaymedia.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.config.CompetitionConfigRepository
import com.matchdaymedia.app.data.config.CompetitionSeasonConfig
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.repository.BrandingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val draft: BrandingConfig = BrandingConfig(),
    val saved: BrandingConfig = BrandingConfig(),
    val competitions: List<CompetitionSeasonConfig> = emptyList(),
    val competitionNameInput: String = "",
    val seasonInput: String = "",
    val standingsUrlInput: String = "",
    val message: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val brandingRepository: BrandingRepository,
    private val competitionConfigRepository: CompetitionConfigRepository,
) : ViewModel() {
    private val draft = MutableStateFlow<BrandingConfig?>(null)
    private val competitionNameInput = MutableStateFlow("")
    private val seasonInput = MutableStateFlow("")
    private val standingsUrlInput = MutableStateFlow("")
    private val message = MutableStateFlow<String?>(null)

    private data class CompetitionInput(
        val competitionName: String,
        val season: String,
        val standingsUrl: String,
    )

    private val competitionInput = combine(
        competitionNameInput,
        seasonInput,
        standingsUrlInput,
    ) { competitionName: String, season: String, standingsUrl: String ->
        CompetitionInput(
            competitionName = competitionName,
            season = season,
            standingsUrl = standingsUrl,
        )
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        brandingRepository.observeBranding(),
        competitionConfigRepository.observeConfigs(),
        draft,
        competitionInput,
        message,
    ) {
            saved: BrandingConfig,
            competitions: List<CompetitionSeasonConfig>,
            currentDraft: BrandingConfig?,
            input: CompetitionInput,
            currentMessage: String?,
        ->
        SettingsUiState(
            draft = currentDraft ?: saved,
            saved = saved,
            competitions = competitions,
            competitionNameInput = input.competitionName,
            seasonInput = input.season,
            standingsUrlInput = input.standingsUrl,
            message = currentMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun resetDraft() {
        draft.value = uiState.value.saved
    }

    fun updateClubName(value: String) = mutateDraft { copy(clubName = value) }
    fun updatePrimaryColor(value: String) = mutateDraft { copy(primaryColor = parseColorLong(value, primaryColor)) }
    fun updateSecondaryColor(value: String) = mutateDraft { copy(secondaryColor = parseColorLong(value, secondaryColor)) }
    fun updateAccentColor(value: String) = mutateDraft { copy(accentColor = parseColorLong(value, accentColor)) }
    fun updateBadgeUri(value: String?) = mutateDraft { copy(clubBadgeUri = value) }
    fun updateSponsor(value: String) = mutateDraft { copy(defaultSponsorName = value) }
    fun updateSocialHandle(value: String) = mutateDraft { copy(socialHandle = value) }
    fun updateStorageUri(value: String?) = mutateDraft { copy(defaultStorageFolderUri = value) }
    fun updateExportAspect(value: AspectRatioType) = mutateDraft { copy(defaultExportAspect = value) }
    fun updateCompetitionNameInput(value: String) {
        competitionNameInput.value = value
    }
    fun updateSeasonInput(value: String) {
        seasonInput.value = value
    }
    fun updateStandingsUrlInput(value: String) {
        standingsUrlInput.value = value
    }

    fun save() {
        viewModelScope.launch {
            val branding = draft.value ?: BrandingConfig()
            runCatching { brandingRepository.updateBranding(branding) }
                .onSuccess { message.value = "Branding settings saved." }
                .onFailure { message.value = "Could not save settings." }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    fun addCompetitionSeason() {
        viewModelScope.launch {
            val competitionName = competitionNameInput.value.trim()
            val season = seasonInput.value.trim()
            val standingsUrl = standingsUrlInput.value.trim()
            if (competitionName.isBlank() || season.isBlank() || standingsUrl.isBlank()) {
                message.value = "Enter competition name, season and standings URL."
                return@launch
            }
            runCatching {
                competitionConfigRepository.saveConfig(
                    CompetitionSeasonConfig(
                        competitionName = competitionName,
                        season = season,
                        standingsUrl = standingsUrl,
                    ),
                )
            }.onSuccess {
                competitionNameInput.value = ""
                seasonInput.value = ""
                standingsUrlInput.value = ""
                message.value = "Competition/season saved."
            }.onFailure {
                message.value = "Could not save competition/season."
            }
        }
    }

    fun setActiveCompetition(configId: String) {
        viewModelScope.launch {
            competitionConfigRepository.setActive(configId)
            message.value = "Active competition updated."
        }
    }

    fun removeCompetition(configId: String) {
        viewModelScope.launch {
            competitionConfigRepository.removeConfig(configId)
            message.value = "Competition removed."
        }
    }

    private fun mutateDraft(block: BrandingConfig.() -> BrandingConfig) {
        val base = draft.value ?: uiState.value.saved
        draft.value = base.block()
    }

    private fun parseColorLong(input: String, fallback: Long): Long {
        return runCatching {
            val clean = input.removePrefix("#")
            val value = clean.toLong(16)
            if (clean.length <= 6) (0xFF000000 or value) else value
        }.getOrDefault(fallback)
    }
}
