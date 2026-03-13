package com.matchdaymedia.app.ui.dashboard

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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.ui.common.MatchStatusPill

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onCreateMatch: () -> Unit,
    onOpenMatch: (Long) -> Unit,
    onQuickGraphic: (Long, GraphicType) -> Unit,
    onOpenLeague: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbarHostState)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Matchday Media", style = MaterialTheme.typography.headlineMedium)
                Text("Fast matchday automation for grassroots football.")
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Live Match", style = MaterialTheme.typography.titleMedium)
                            if (state.liveMatch == null) {
                                Text("No match currently marked live.")
                            } else {
                                MatchStatusPill(MatchStatus.LIVE)
                                Text("${state.liveMatch.homeTeam} ${state.liveMatch.homeScore}-${state.liveMatch.awayScore} ${state.liveMatch.awayTeam}")
                                AssistChip(
                                    onClick = { onOpenMatch(state.liveMatch.id) },
                                    label = { Text("Open Live Match") },
                                )
                            }
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Next Fixture", style = MaterialTheme.typography.titleMedium)
                            state.nextMatch?.let { next ->
                                MatchStatusPill(MatchStatus.UPCOMING)
                                Text("${next.date} ${next.kickoffTime} - ${next.competition}")
                                Text("${next.homeTeam} vs ${next.awayTeam}")
                                Text(next.venue)
                                AssistChip(onClick = { onOpenMatch(next.id) }, label = { Text("Open Match") })
                            } ?: Text("No upcoming match in local schedule.")
                        }
                    }
                }
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AssistChip(onClick = onCreateMatch, label = { Text("Create Match") })
                            AssistChip(
                                onClick = { state.nextMatch?.let { onOpenMatch(it.id) } },
                                label = { Text("Import COMET PDF") },
                            )
                            AssistChip(
                                onClick = {
                                    state.nextMatch?.let { onQuickGraphic(it.id, GraphicType.STARTING_XI) }
                                },
                                label = { Text("Starting XI") },
                            )
                            AssistChip(
                                onClick = {
                                    state.nextMatch?.let { onQuickGraphic(it.id, GraphicType.KICK_OFF) }
                                },
                                label = { Text("Kick Off") },
                            )
                            AssistChip(
                                onClick = {
                                    state.nextMatch?.let { onQuickGraphic(it.id, GraphicType.HALF_TIME) }
                                },
                                label = { Text("Half Time") },
                            )
                            AssistChip(
                                onClick = {
                                    state.nextMatch?.let { onQuickGraphic(it.id, GraphicType.FULL_TIME) }
                                },
                                label = { Text("Full Time") },
                            )
                            AssistChip(onClick = viewModel::syncNow, label = { Text("Sync WOSFL") })
                            AssistChip(onClick = onOpenLeague, label = { Text("League View") })
                        }
                        if (state.syncing) {
                            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
            item {
                Text("Recent Matches", style = MaterialTheme.typography.titleMedium)
            }
            items(state.recentMatches) { match ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenMatch(match.id) },
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${match.homeTeam} ${match.homeScore}-${match.awayScore} ${match.awayTeam}")
                        Text("${match.date} ${match.kickoffTime}")
                        MatchStatusPill(match.status)
                    }
                }
            }
            item {
                Text("Recent Graphics", style = MaterialTheme.typography.titleMedium)
            }
            items(state.recentGraphics) { graphic ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${graphic.graphicType} - ${graphic.aspectRatio}")
                        Text(graphic.filePath ?: "Not exported yet")
                    }
                }
            }
        }
    }
}
