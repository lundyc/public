package com.matchdaymedia.app.ui.settings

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

@Composable
fun ClubSetupScreen(
    viewModel: ClubConfigViewModel,
    onBack: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }
    val badgePicker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        viewModel.updateBadgeUri(uri?.toString())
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
                Text("Club Setup", style = MaterialTheme.typography.headlineMedium)
                Text("Configure club branding and WOSFL source URLs.")
            }
            item {
                Card {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = state.config.clubName,
                            onValueChange = viewModel::updateClubName,
                            label = { Text("Club Name") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.config.fixturesUrl,
                            onValueChange = viewModel::updateFixturesUrl,
                            label = { Text("WOSFL Fixtures URL") },
                            placeholder = { Text("https://www.wosfl.co.uk/team/...") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.config.resultsUrl,
                            onValueChange = viewModel::updateResultsUrl,
                            label = { Text("WOSFL Results URL") },
                            placeholder = { Text("https://www.wosfl.co.uk/results/...") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.config.primaryColor,
                            onValueChange = viewModel::updatePrimaryColor,
                            label = { Text("Primary Colour") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.config.secondaryColor,
                            onValueChange = viewModel::updateSecondaryColor,
                            label = { Text("Secondary Colour") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { badgePicker.launch(arrayOf("image/*")) },
                                label = { Text("Pick Club Badge") },
                            )
                            AssistChip(onClick = viewModel::save, label = { Text("Save") })
                            AssistChip(onClick = onBack, label = { Text("Back") })
                        }
                        Text("Badge URI: ${state.config.badgeUri ?: "Not set"}")
                        if (state.saving) {
                            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}
