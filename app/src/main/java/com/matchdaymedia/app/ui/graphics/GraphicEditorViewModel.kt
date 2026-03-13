package com.matchdaymedia.app.ui.graphics

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.repository.BrandingRepository
import com.matchdaymedia.app.domain.repository.GraphicRepository
import com.matchdaymedia.app.domain.repository.MatchRepository
import com.matchdaymedia.app.util.export.GraphicExportEngine
import com.matchdaymedia.app.util.export.SafeFilenameGenerator
import com.matchdaymedia.app.util.graphics.GraphicBitmapRenderer
import com.matchdaymedia.app.util.graphics.GraphicRenderPayload
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GraphicEditorUiState(
    val match: Match? = null,
    val branding: BrandingConfig = BrandingConfig(),
    val graphicType: GraphicType = GraphicType.KICK_OFF,
    val aspectRatio: AspectRatioType = AspectRatioType.SQUARE,
    val headline: String = "",
    val body: String = "",
    val scoreLine: String = "",
    val exportFolderUri: String? = null,
    val exporting: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class GraphicEditorViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val graphicRepository: GraphicRepository,
    private val brandingRepository: BrandingRepository,
    private val renderer: GraphicBitmapRenderer,
    private val exportEngine: GraphicExportEngine,
) : ViewModel() {
    private data class TypeAndAspect(
        val type: GraphicType,
        val aspect: AspectRatioType,
    )

    private data class TextInputs(
        val headline: String,
        val body: String,
        val score: String,
    )

    private data class EditorInputs(
        val typeAndAspect: TypeAndAspect,
        val textInputs: TextInputs,
        val folder: String?,
        val exporting: Boolean,
        val message: String?,
    )

    private val selectedMatchId = MutableStateFlow<Long?>(null)
    private val selectedType = MutableStateFlow(GraphicType.KICK_OFF)
    private val selectedAspect = MutableStateFlow(AspectRatioType.SQUARE)
    private val headline = MutableStateFlow("")
    private val body = MutableStateFlow("")
    private val scoreLine = MutableStateFlow("")
    private val folderUri = MutableStateFlow<String?>(null)
    private val exporting = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    private val matchFlow = selectedMatchId.flatMapLatest { id ->
        if (id == null) flowOf(null) else matchRepository.observeMatch(id)
    }

    private val typeAndAspectFlow = combine(
        selectedType,
        selectedAspect,
    ) { type: GraphicType, aspect: AspectRatioType ->
        TypeAndAspect(type = type, aspect = aspect)
    }

    private val textInputsFlow = combine(
        headline,
        body,
        scoreLine,
    ) { currentHeadline: String, currentBody: String, currentScore: String ->
        TextInputs(
            headline = currentHeadline,
            body = currentBody,
            score = currentScore,
        )
    }

    private val editorInputsFlow = combine(
        typeAndAspectFlow,
        textInputsFlow,
        folderUri,
        exporting,
        message,
    ) {
            typeAndAspect: TypeAndAspect,
            textInputs: TextInputs,
            folder: String?,
            isExporting: Boolean,
            currentMessage: String?,
        ->
        EditorInputs(
            typeAndAspect = typeAndAspect,
            textInputs = textInputs,
            folder = folder,
            exporting = isExporting,
            message = currentMessage,
        )
    }

    val uiState: StateFlow<GraphicEditorUiState> = combine(
        matchFlow,
        brandingRepository.observeBranding(),
        editorInputsFlow,
    ) { match: Match?, branding: BrandingConfig, inputs: EditorInputs ->
        val type = inputs.typeAndAspect.type
        val aspect = inputs.typeAndAspect.aspect
        val currentHeadline = inputs.textInputs.headline
        val currentBody = inputs.textInputs.body
        val currentScore = inputs.textInputs.score
        GraphicEditorUiState(
            match = match,
            branding = branding,
            graphicType = type,
            aspectRatio = aspect,
            headline = if (currentHeadline.isBlank()) defaultHeadline(type) else currentHeadline,
            body = currentBody,
            scoreLine = if (currentScore.isBlank()) defaultScore(match) else currentScore,
            exportFolderUri = inputs.folder ?: branding.defaultStorageFolderUri,
            exporting = inputs.exporting,
            message = inputs.message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraphicEditorUiState())

    fun load(matchId: Long, typeName: String) {
        selectedMatchId.value = matchId
        selectedType.value = runCatching { GraphicType.valueOf(typeName) }.getOrDefault(GraphicType.KICK_OFF)
    }

    fun setAspect(aspect: AspectRatioType) {
        selectedAspect.value = aspect
    }

    fun setType(type: GraphicType) {
        selectedType.value = type
        if (headline.value.isBlank()) {
            headline.value = defaultHeadline(type)
        }
    }

    fun setHeadline(value: String) {
        headline.value = value
    }

    fun setBody(value: String) {
        body.value = value
    }

    fun setScore(value: String) {
        scoreLine.value = value
    }

    fun setExportFolder(uri: String?) {
        folderUri.value = uri
    }

    fun consumeMessage() {
        message.value = null
    }

    fun buildPayload(state: GraphicEditorUiState): GraphicRenderPayload {
        val match = state.match
        val fixture = if (match == null) "Fixture Unavailable" else "${match.homeTeam} vs ${match.awayTeam}"
        return GraphicRenderPayload(
            competition = match?.competition ?: "WOSFL",
            fixtureLine = fixture,
            scoreLine = state.scoreLine.ifBlank { null },
            headline = state.headline.ifBlank { defaultHeadline(state.graphicType) },
            bodyLines = state.body.lines().map { it.trim() }.filter { it.isNotBlank() },
            venueAndDate = match?.let { "${it.venue} - ${it.date} ${it.kickoffTime}" },
            sponsorText = state.branding.defaultSponsorName,
            clubBadgeUri = state.branding.clubBadgeUri,
            opponentBadgeUri = match?.opponentBadgeUri,
        )
    }

    fun exportOne() {
        val state = uiState.value
        val match = state.match ?: return
        val folder = state.exportFolderUri?.let(Uri::parse)
        if (folder == null) {
            message.value = "Pick an export folder in Settings or here before exporting."
            return
        }

        viewModelScope.launch {
            exporting.value = true
            val payload = buildPayload(state)
            val bitmap = renderer.render(state.graphicType, state.aspectRatio, state.branding, payload)
            val filename = SafeFilenameGenerator.graphicFileName(state.graphicType, state.aspectRatio)
            val matchFolder = SafeFilenameGenerator.matchFolderName(match.date, match.homeTeam, match.awayTeam)

            exportEngine.exportPng(folder, matchFolder, filename, bitmap)
                .onSuccess { uri ->
                    val id = graphicRepository.addGraphic(
                        Graphic(
                            matchId = match.id,
                            graphicType = state.graphicType,
                            aspectRatio = state.aspectRatio,
                            filePath = uri.toString(),
                            createdAt = System.currentTimeMillis(),
                            exportedAt = System.currentTimeMillis(),
                        ),
                    )
                    graphicRepository.markExported(id, uri.toString(), System.currentTimeMillis())
                    message.value = "Exported $filename"
                }
                .onFailure {
                    message.value = "Export failed: ${it.message ?: "Unknown error"}"
                }
            exporting.value = false
        }
    }

    fun batchExportAll() {
        val state = uiState.value
        val match = state.match ?: return
        val folder = state.exportFolderUri?.let(Uri::parse)
        if (folder == null) {
            message.value = "Pick an export folder in Settings or here before batch export."
            return
        }
        viewModelScope.launch {
            exporting.value = true
            val matchFolder = SafeFilenameGenerator.matchFolderName(match.date, match.homeTeam, match.awayTeam)
            var success = 0
            GraphicType.entries.forEach { type ->
                val payload = buildPayload(state.copy(graphicType = type, headline = defaultHeadline(type)))
                val bitmap = renderer.render(type, state.aspectRatio, state.branding, payload)
                val filename = SafeFilenameGenerator.graphicFileName(type, state.aspectRatio)
                exportEngine.exportPng(folder, matchFolder, filename, bitmap)
                    .onSuccess { uri ->
                        val id = graphicRepository.addGraphic(
                            Graphic(
                                matchId = match.id,
                                graphicType = type,
                                aspectRatio = state.aspectRatio,
                                filePath = uri.toString(),
                                createdAt = System.currentTimeMillis(),
                                exportedAt = System.currentTimeMillis(),
                            ),
                        )
                        graphicRepository.markExported(id, uri.toString(), System.currentTimeMillis())
                        success++
                    }
            }
            exporting.value = false
            message.value = "Batch export complete ($success/${GraphicType.entries.size})."
        }
    }

    private fun defaultScore(match: Match?): String {
        return if (match == null) "" else "${match.homeScore}-${match.awayScore}"
    }

    private fun defaultHeadline(type: GraphicType): String {
        return when (type) {
            GraphicType.STARTING_XI -> "Starting XI"
            GraphicType.KICK_OFF -> "Kick Off"
            GraphicType.GOAL -> "GOAL"
            GraphicType.SUBSTITUTION -> "Substitution"
            GraphicType.YELLOW_CARD -> "Yellow Card"
            GraphicType.RED_CARD -> "Red Card"
            GraphicType.HALF_TIME -> "Half Time"
            GraphicType.FULL_TIME -> "Full Time"
            GraphicType.MAN_OF_THE_MATCH -> "Man of the Match"
            GraphicType.RESULT_UPDATE -> "Results Update"
            GraphicType.LEAGUE_TABLE -> "League Table"
        }
    }
}
