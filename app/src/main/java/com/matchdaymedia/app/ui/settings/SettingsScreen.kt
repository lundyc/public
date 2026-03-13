package com.matchdaymedia.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.AspectRatioType

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenClubSetup: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }

    val badgePicker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        viewModel.updateBadgeUri(uri?.toString())
    }
    val folderPicker = rememberLauncherForActivityResult(OpenDocumentTree()) { uri ->
        viewModel.updateStorageUri(uri?.toString())
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(snackbars)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Settings / Branding", style = MaterialTheme.typography.headlineMedium)
            }
            item {
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Club Setup", style = MaterialTheme.typography.titleMedium)
                        AssistChip(onClick = onOpenClubSetup, label = { Text("Open") })
                    }
                }
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.draft.clubName,
                            onValueChange = viewModel::updateClubName,
                            label = { Text("Club Name") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = "#${state.draft.primaryColor.toString(16).uppercase()}",
                            onValueChange = viewModel::updatePrimaryColor,
                            label = { Text("Primary Color (#AARRGGBB)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = "#${state.draft.secondaryColor.toString(16).uppercase()}",
                            onValueChange = viewModel::updateSecondaryColor,
                            label = { Text("Secondary Color") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = "#${state.draft.accentColor.toString(16).uppercase()}",
                            onValueChange = viewModel::updateAccentColor,
                            label = { Text("Accent Color") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.draft.defaultSponsorName,
                            onValueChange = viewModel::updateSponsor,
                            label = { Text("Default Sponsor Placeholder") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.draft.socialHandle.orEmpty(),
                            onValueChange = viewModel::updateSocialHandle,
                            label = { Text("Social Handle (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { badgePicker.launch(arrayOf("image/*")) }, label = { Text("Pick Club Badge") })
                            AssistChip(onClick = { folderPicker.launch(null) }, label = { Text("Pick Export Folder") })
                        }
                        Text("Badge URI: ${state.draft.clubBadgeUri ?: "Not set"}")
                        Text("Export Folder: ${state.draft.defaultStorageFolderUri ?: "Not set"}")
                    }
                }
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Default Export Size", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AspectRatioType.entries.forEach { aspect ->
                                FilterChip(
                                    selected = state.draft.defaultExportAspect == aspect,
                                    onClick = { viewModel.updateExportAspect(aspect) },
                                    label = { Text(aspect.name) },
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = viewModel::save, label = { Text("Save Settings") })
                            AssistChip(onClick = viewModel::resetDraft, label = { Text("Reset") })
                        }
                    }
                }
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Competitions & Seasons", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = state.competitionNameInput,
                            onValueChange = viewModel::updateCompetitionNameInput,
                            label = { Text("Competition Name") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.seasonInput,
                            onValueChange = viewModel::updateSeasonInput,
                            label = { Text("Season") },
                            placeholder = { Text("2026/27") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.standingsUrlInput,
                            onValueChange = viewModel::updateStandingsUrlInput,
                            label = { Text("Standings URL") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AssistChip(
                            onClick = viewModel::addCompetitionSeason,
                            label = { Text("Add Competition Season") },
                        )

                        if (state.competitions.isEmpty()) {
                            Text("No competition seasons added yet.")
                        } else {
                            state.competitions.forEach { config ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text("${config.competitionName} (${config.season})")
                                        Text(config.standingsUrl)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            AssistChip(
                                                onClick = { viewModel.setActiveCompetition(config.id) },
                                                label = { Text(if (config.isActive) "Active" else "Set Active") },
                                            )
                                            AssistChip(
                                                onClick = { viewModel.removeCompetition(config.id) },
                                                label = { Text("Remove") },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
