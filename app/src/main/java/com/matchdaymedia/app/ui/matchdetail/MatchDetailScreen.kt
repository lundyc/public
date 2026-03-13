package com.matchdaymedia.app.ui.matchdetail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.EventType
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.TeamSide
import com.matchdaymedia.app.ui.common.MatchStatusPill
import com.matchdaymedia.app.ui.common.StatusPill

private val tabs = listOf("Events", "Squad", "Graphics", "Sync / Overrides")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchDetailScreen(
    viewModel: MatchDetailViewModel,
    matchId: Long,
    onOpenGraphicEditor: (GraphicType) -> Unit,
) {
    LaunchedEffect(matchId) { viewModel.loadMatch(matchId) }
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbars = remember { SnackbarHostState() }
    val isTablet = LocalConfiguration.current.screenWidthDp >= 840

    val pdfPicker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) viewModel.importCometPdf(uri)
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbars)
        state.match?.let { match ->
            Card(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${match.homeTeam} ${state.displayedHomeScore}-${state.displayedAwayScore} ${match.awayTeam}")
                    Text("${match.date} ${match.kickoffTime} - ${match.competition}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MatchStatusPill(match.status)
                        StatusPill(
                            label = "Source: ${state.source.name.lowercase().replaceFirstChar { it.uppercase() }}",
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    if (state.overrideActive) {
                        StatusPill(
                            label = "Override Active",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { viewModel.setStatus(MatchStatus.UPCOMING) }, label = { Text("Upcoming") })
                        AssistChip(onClick = { viewModel.setStatus(MatchStatus.LIVE) }, label = { Text("Live") })
                        AssistChip(onClick = { viewModel.setStatus(MatchStatus.FINISHED) }, label = { Text("Finished") })
                    }
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, label ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(label) })
            }
        }

        if (isTablet) {
            Row(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        0 -> EventsPane(state, viewModel, onOpenGraphicEditor)
                        1 -> SquadPane(state, viewModel, pdfPickerLauncher = { pdfPicker.launch(arrayOf("application/pdf")) })
                        2 -> GraphicsPane(state, viewModel, onOpenGraphicEditor)
                        else -> SyncOverridePane(state, viewModel)
                    }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TimelinePane(state)
                    GraphicsHistoryPane(state)
                }
            }
        } else {
            when (selectedTab) {
                0 -> EventsPane(state, viewModel, onOpenGraphicEditor)
                1 -> SquadPane(state, viewModel, pdfPickerLauncher = { pdfPicker.launch(arrayOf("application/pdf")) })
                2 -> GraphicsPane(state, viewModel, onOpenGraphicEditor)
                else -> SyncOverridePane(state, viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventsPane(
    state: MatchDetailUiState,
    viewModel: MatchDetailViewModel,
    onOpenGraphicEditor: (GraphicType) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Add", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventType.entries.filter { it != EventType.CUSTOM }.forEach { eventType ->
                            AssistChip(
                                onClick = {
                                    viewModel.addQuickEvent(eventType)
                                    val mapped = when (eventType) {
                                        EventType.KICK_OFF -> GraphicType.KICK_OFF
                                        EventType.HALF_TIME -> GraphicType.HALF_TIME
                                        EventType.FULL_TIME -> GraphicType.FULL_TIME
                                        EventType.MAN_OF_THE_MATCH -> GraphicType.MAN_OF_THE_MATCH
                                        else -> null
                                    }
                                    mapped?.let(onOpenGraphicEditor)
                                },
                                label = { Text(eventType.name.replace('_', ' ')) },
                            )
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Event Draft", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = state.eventDraft.minute,
                        onValueChange = { value -> viewModel.updateEventDraft { copy(minute = value) } },
                        label = { Text("Minute") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.eventDraft.primaryPlayerName,
                        onValueChange = { value -> viewModel.updateEventDraft { copy(primaryPlayerName = value) } },
                        label = { Text("Primary Player") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.eventDraft.secondaryPlayerName,
                        onValueChange = { value -> viewModel.updateEventDraft { copy(secondaryPlayerName = value) } },
                        label = { Text("Secondary Player / Assist") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.eventDraft.notes,
                        onValueChange = { value -> viewModel.updateEventDraft { copy(notes = value) } },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventType.entries.forEach { type ->
                            FilterChip(
                                selected = state.eventDraft.type == type,
                                onClick = { viewModel.updateEventDraft { copy(type = type) } },
                                label = { Text(type.name.replace('_', ' ')) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.eventDraft.teamSide == TeamSide.HOME,
                            onClick = { viewModel.updateEventDraft { copy(teamSide = TeamSide.HOME) } },
                            label = { Text("Home") },
                        )
                        FilterChip(
                            selected = state.eventDraft.teamSide == TeamSide.AWAY,
                            onClick = { viewModel.updateEventDraft { copy(teamSide = TeamSide.AWAY) } },
                            label = { Text("Away") },
                        )
                        AssistChip(onClick = viewModel::addDraftEvent, label = { Text("Add Event") })
                    }
                }
            }
        }
        item {
            TimelinePane(state)
        }
    }
}

@Composable
private fun SquadPane(
    state: MatchDetailUiState,
    viewModel: MatchDetailViewModel,
    pdfPickerLauncher: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("COMET Teamsheet", style = MaterialTheme.typography.titleMedium)
                    Text("Import PDF, review detected names, then apply.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = pdfPickerLauncher, label = { Text("Import COMET PDF") })
                        state.parsedTeamSheet?.let {
                            AssistChip(onClick = viewModel::applyParsedTeamSheet, label = { Text("Apply Parsed Teamline") })
                        }
                    }
                    state.parsedTeamSheet?.let { parsed ->
                        Text("Detected Starters: ${parsed.starters.joinToString()}")
                        Text("Detected Subs: ${parsed.substitutes.joinToString()}")
                        if (parsed.warnings.isNotEmpty()) {
                            Text(parsed.warnings.joinToString(" "), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Starting XI", style = MaterialTheme.typography.titleMedium)
                    val starters = state.squadEntries.filter { it.isStarting }
                    if (starters.isEmpty()) {
                        Text("No starters selected.")
                    } else {
                        starters.forEach { entry ->
                            Text(viewModel.playerName(entry.playerId))
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Substitutes", style = MaterialTheme.typography.titleMedium)
                    val subs = state.squadEntries.filterNot { it.isStarting }
                    if (subs.isEmpty()) {
                        Text("No substitutes selected.")
                    } else {
                        subs.forEach { entry ->
                            Text(viewModel.playerName(entry.playerId))
                        }
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun GraphicsPane(
    state: MatchDetailUiState,
    viewModel: MatchDetailViewModel,
    onOpenGraphicEditor: (GraphicType) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Generate Graphic", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        viewModel.graphicTypesForQuickCreate().forEach { type ->
                            AssistChip(
                                onClick = { onOpenGraphicEditor(type) },
                                label = { Text(type.name.replace('_', ' ')) },
                            )
                        }
                    }
                }
            }
        }
        item {
            GraphicsHistoryPane(state)
        }
    }
}

@Composable
private fun SyncOverridePane(
    state: MatchDetailUiState,
    viewModel: MatchDetailViewModel,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Result Source", style = MaterialTheme.typography.titleMedium)
                    Text("Current source: ${state.source.name}")
                    state.syncedResult?.let {
                        Text("Synced: ${it.homeTeam} ${it.homeScore}-${it.awayScore} ${it.awayTeam} (${it.status})")
                    } ?: Text("No synced WOSFL result found for this fixture yet.")
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Manual Override", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = state.overrideDraft.homeScore,
                        onValueChange = { value -> viewModel.updateOverrideDraft { copy(homeScore = value) } },
                        label = { Text("Home Score") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.overrideDraft.awayScore,
                        onValueChange = { value -> viewModel.updateOverrideDraft { copy(awayScore = value) } },
                        label = { Text("Away Score") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.overrideDraft.status,
                        onValueChange = { value -> viewModel.updateOverrideDraft { copy(status = value) } },
                        label = { Text("Status") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.overrideDraft.notes,
                        onValueChange = { value -> viewModel.updateOverrideDraft { copy(notes = value) } },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = viewModel::saveOverride, label = { Text("Save Override") })
                        AssistChip(onClick = viewModel::clearOverride, label = { Text("Clear Override") })
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelinePane(state: MatchDetailUiState) {
    Card {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Event Timeline", style = MaterialTheme.typography.titleMedium)
            if (state.events.isEmpty()) {
                Text("No events recorded yet.")
            } else {
                state.events.forEach { event ->
                    val minutePrefix = event.minute?.let { "$it' " } ?: ""
                    Text("$minutePrefix${event.type.name.replace('_', ' ')} ${event.primaryPlayerName ?: ""}")
                }
            }
        }
    }
}

@Composable
private fun GraphicsHistoryPane(state: MatchDetailUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Generated Graphics", style = MaterialTheme.typography.titleMedium)
            if (state.graphics.isEmpty()) {
                Text("No graphics generated yet.")
            } else {
                state.graphics.forEach { graphic ->
                    Text("${graphic.graphicType} - ${graphic.aspectRatio} - ${graphic.filePath ?: "Not exported"}")
                }
            }
        }
    }
}
