package com.matchdaymedia.app.ui.matches

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.MatchStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchEditorScreen(
    viewModel: MatchEditorViewModel,
    editingMatchId: Long?,
    onBack: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }
    var opponentsExpanded by remember { mutableStateOf(false) }
    var competitionsExpanded by remember { mutableStateOf(false) }

    val opponentBadgePicker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        viewModel.updateOpponentBadgeUri(uri?.toString())
    }
    val competitionBadgePicker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        viewModel.updateCompetitionBadgeUri(uri?.toString())
    }

    LaunchedEffect(editingMatchId) {
        if (editingMatchId == null) {
            viewModel.startCreate()
        } else {
            viewModel.loadForEdit(editingMatchId)
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbars)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (state.isEditing) "Edit Match" else "Create Match",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    AssistChip(onClick = onBack, label = { Text("Back") })
                }
            }
            item {
                Card {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = state.form.date,
                            onValueChange = viewModel::updateDate,
                            label = { Text("Date (DD/MM/YYYY or YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.form.kickoffTime,
                            onValueChange = viewModel::updateKickoff,
                            label = { Text("Kick-off (24h HH:MM)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ExposedDropdownMenuBox(
                            expanded = competitionsExpanded,
                            onExpandedChange = { competitionsExpanded = !competitionsExpanded },
                        ) {
                            OutlinedTextField(
                                value = state.form.competition,
                                onValueChange = viewModel::updateCompetition,
                                label = { Text("Competition") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = competitionsExpanded) },
                            )
                            DropdownMenu(
                                expanded = competitionsExpanded,
                                onDismissRequest = { competitionsExpanded = false },
                            ) {
                                state.competitions.forEach { competition ->
                                    DropdownMenuItem(
                                        text = { Text(competition) },
                                        onClick = {
                                            viewModel.updateCompetition(competition)
                                            competitionsExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = state.form.homeTeam,
                            onValueChange = viewModel::updateHomeTeam,
                            label = { Text("Home Team") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.form.awayTeam,
                            onValueChange = viewModel::updateAwayTeam,
                            label = { Text("Away Team") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ExposedDropdownMenuBox(
                            expanded = opponentsExpanded,
                            onExpandedChange = { opponentsExpanded = !opponentsExpanded },
                        ) {
                            OutlinedTextField(
                                value = if (state.form.isHome) state.form.awayTeam else state.form.homeTeam,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Opponent from WOSFL list") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = opponentsExpanded) },
                            )
                            DropdownMenu(
                                expanded = opponentsExpanded,
                                onDismissRequest = { opponentsExpanded = false },
                            ) {
                                state.opponents.forEach { opponent ->
                                    DropdownMenuItem(
                                        text = { Text(opponent) },
                                        onClick = {
                                            viewModel.selectOpponent(opponent)
                                            opponentsExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = state.form.venue,
                            onValueChange = viewModel::updateVenue,
                            label = { Text("Venue") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.form.notes,
                            onValueChange = viewModel::updateNotes,
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = state.form.isHome,
                                onClick = { viewModel.updateIsHome(true) },
                                label = { Text("Home") },
                            )
                            FilterChip(
                                selected = !state.form.isHome,
                                onClick = { viewModel.updateIsHome(false) },
                                label = { Text("Away") },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MatchStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = state.form.status == status,
                                    onClick = { viewModel.updateStatus(status) },
                                    label = { Text(status.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { opponentBadgePicker.launch(arrayOf("image/*")) },
                                label = { Text("Opponent Badge") },
                            )
                            AssistChip(
                                onClick = { competitionBadgePicker.launch(arrayOf("image/*")) },
                                label = { Text("Competition Badge") },
                            )
                            AssistChip(
                                onClick = viewModel::saveMatch,
                                label = { Text(if (state.isEditing) "Update Match" else "Save Match") },
                            )
                        }
                        if (state.loading || state.saving) {
                            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}
