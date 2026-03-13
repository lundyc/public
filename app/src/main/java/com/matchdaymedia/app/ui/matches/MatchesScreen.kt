package com.matchdaymedia.app.ui.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.ui.common.MatchStatusPill
import com.matchdaymedia.app.util.UkDateTimeFormatter

@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel,
    onOpenMatch: (Long) -> Unit,
    onCreateMatch: () -> Unit,
    onEditMatch: (Long) -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }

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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Matches", style = MaterialTheme.typography.headlineMedium)
                    AssistChip(onClick = onCreateMatch, label = { Text("Create Match") })
                }
            }

            if (state.matches.isEmpty()) {
                item {
                    Text("No matches yet. Tap Create Match to add one.")
                }
            } else {
                item {
                    MatchesHeaderRow()
                }
                itemsIndexed(
                    items = state.matches,
                    key = { _, match -> match.id },
                ) { index, match ->
                    MatchesDataRow(
                        match = match,
                        isDeleting = state.deletingMatchId == match.id,
                        striped = index % 2 == 0,
                        onOpen = { onOpenMatch(match.id) },
                        onEdit = { onEditMatch(match.id) },
                        onDelete = { viewModel.deleteMatch(match.id) },
                        onSetStatus = { status -> viewModel.setStatus(match.id, status) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchesHeaderRow() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderText("Date / Time", modifier = Modifier.weight(0.18f))
            HeaderText("Fixture", modifier = Modifier.weight(0.30f))
            HeaderText("Competition", modifier = Modifier.weight(0.22f))
            HeaderText("Status", modifier = Modifier.weight(0.12f))
            HeaderText("Actions", modifier = Modifier.weight(0.18f))
        }
    }
}

@Composable
private fun MatchesDataRow(
    match: Match,
    isDeleting: Boolean,
    striped: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetStatus: (MatchStatus) -> Unit,
) {
    var statusMenuExpanded by remember(match.id) { mutableStateOf(false) }
    val rowBackground = if (striped) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BodyText(
            text = "${UkDateTimeFormatter.toUkDateDisplay(match.date)}\n" +
                UkDateTimeFormatter.toUkTimeDisplay(match.kickoffTime),
            modifier = Modifier.weight(0.18f),
        )
        BodyText(
            text = "${match.homeTeam} ${match.homeScore}-${match.awayScore} ${match.awayTeam}",
            modifier = Modifier.weight(0.30f),
            bold = true,
        )
        BodyText(
            text = match.competition,
            modifier = Modifier.weight(0.22f),
        )
        Row(
            modifier = Modifier.weight(0.12f),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MatchStatusPill(match.status)
        }
        Row(
            modifier = Modifier.weight(0.18f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onOpen,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "Open match",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Edit match",
                    tint = MaterialTheme.colorScheme.tertiary,
                )
            }
            if (isDeleting) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Delete match",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
            IconButton(
                onClick = { statusMenuExpanded = true },
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    Icons.Outlined.SyncAlt,
                    contentDescription = "Change status",
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }
            DropdownMenu(
                expanded = statusMenuExpanded,
                onDismissRequest = { statusMenuExpanded = false },
            ) {
                MatchStatus.entries.forEach { status ->
                    DropdownMenuItem(
                        text = {
                            Text(status.name.lowercase().replaceFirstChar { it.uppercase() })
                        },
                        onClick = {
                            onSetStatus(status)
                            statusMenuExpanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
