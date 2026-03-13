package com.matchdaymedia.app.ui.graphics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.GraphicType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GraphicsHubScreen(
    viewModel: GraphicsHubViewModel,
    onOpenEditor: (Long, GraphicType) -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Graphics", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Match", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.matches.forEach { match ->
                            FilterChip(
                                selected = state.selectedMatchId == match.id,
                                onClick = { viewModel.selectMatch(match.id) },
                                label = { Text("${match.homeTeam} v ${match.awayTeam}") },
                            )
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Templates", style = MaterialTheme.typography.titleMedium)
                    val selectedMatchId = state.selectedMatchId
                    if (selectedMatchId == null) {
                        Text("Create or select a match first.")
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GraphicType.entries.forEach { type ->
                                AssistChip(
                                    onClick = { onOpenEditor(selectedMatchId, type) },
                                    label = { Text(type.name.replace('_', ' ')) },
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Recent Exports", style = MaterialTheme.typography.titleMedium)
        }
        items(state.graphics) { graphic ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${graphic.graphicType} - ${graphic.aspectRatio}")
                    Text(if (graphic.filePath.isNullOrBlank()) "Not exported" else "Exported")
                }
            }
        }
    }
}
