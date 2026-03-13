package com.matchdaymedia.app.ui.fixtures

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.data.fixtures.FixtureEntity
import com.matchdaymedia.app.util.UkDateTimeFormatter
import androidx.compose.foundation.rememberScrollState

@Composable
fun FixturesScreen(
    viewModel: FixturesViewModel,
    onBack: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }
    val horizontalScroll = rememberScrollState()

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbars)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScroll),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Scraped Fixtures", style = MaterialTheme.typography.headlineMedium)
                    AssistChip(onClick = onBack, label = { Text("Back") })
                }
            }
            if (state.fixtures.isEmpty()) {
                item {
                    Text("No local fixtures. Use \"Sync WOSFL Fixtures\" from League screen.")
                }
            }
            if (state.fixtures.isNotEmpty()) {
                item {
                    FixturesTableHeaderRow()
                }
                items(state.fixtures, key = { it.id }) { fixture ->
                    FixturesTableDataRow(
                        fixture = fixture,
                        importing = state.importingFixtureId == fixture.id,
                        onImport = { viewModel.importFixtureAsMatch(fixture) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FixturesTableHeaderRow() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HeaderCell("DATE/TIME", 120.dp, TextAlign.Start)
        HeaderCell("HOME TEAM", 220.dp, TextAlign.End)
        HeaderCell("VS", 72.dp, TextAlign.Center)
        HeaderCell("AWAY TEAM", 220.dp, TextAlign.Start)
        HeaderCell("DETAILS", 260.dp, TextAlign.Start)
        HeaderCell("ACTION", 130.dp, TextAlign.Center)
    }
}

@Composable
private fun FixturesTableDataRow(
    fixture: FixtureEntity,
    importing: Boolean,
    onImport: () -> Unit,
) {
    val neutralBackground = MaterialTheme.colorScheme.surfaceVariant
    val vsBackground = MaterialTheme.colorScheme.secondaryContainer
    val vsText = MaterialTheme.colorScheme.onSecondaryContainer

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BodyCell(
            text = formatFixtureDateTime(fixture),
            width = 120.dp,
            background = neutralBackground,
            align = TextAlign.Start,
        )
        BodyCell(
            text = fixture.homeTeam,
            width = 220.dp,
            background = neutralBackground,
            align = TextAlign.End,
            bold = true,
        )
        BodyCell(
            text = "VS",
            width = 72.dp,
            background = vsBackground,
            textColor = vsText,
            bold = true,
        )
        BodyCell(
            text = fixture.awayTeam,
            width = 220.dp,
            background = neutralBackground,
            align = TextAlign.Start,
            bold = true,
        )
        BodyCell(
            text = formatFixtureDetails(fixture),
            width = 260.dp,
            background = neutralBackground,
            align = TextAlign.Start,
        )
        Box(
            modifier = Modifier
                .width(130.dp)
                .heightIn(min = 48.dp)
                .background(neutralBackground)
                .padding(horizontal = 8.dp),
        ) {
            AssistChip(
                onClick = onImport,
                label = { Text(if (importing) "Importing..." else "Import Match") },
            )
        }
    }
}

private fun formatFixtureDateTime(fixture: FixtureEntity): String {
    val date = UkDateTimeFormatter.toUkDateDisplay(fixture.date)
    val time = UkDateTimeFormatter.toUkTimeDisplay(fixture.kickoff)
    return if (time.isBlank()) date else "$date\n$time"
}

private fun formatFixtureDetails(fixture: FixtureEntity): String {
    val competition = fixture.competition.trim()
    val venue = fixture.venue.trim()
    if (competition.isBlank() && venue.isBlank()) return ""
    return if (venue.isBlank()) {
        competition
    } else if (competition.isBlank()) {
        "@ $venue"
    } else {
        "$competition\n@ $venue"
    }
}

@Composable
private fun HeaderCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    align: TextAlign,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(38.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            textAlign = align,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun BodyCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    align: TextAlign = TextAlign.Center,
    bold: Boolean = false,
) {
    Box(
        modifier = Modifier
            .width(width)
            .heightIn(min = 48.dp)
            .background(background)
            .padding(horizontal = 8.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            textAlign = align,
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
