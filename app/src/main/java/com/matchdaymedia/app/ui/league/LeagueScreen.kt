package com.matchdaymedia.app.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matchdaymedia.app.util.UkDateTimeFormatter

@Composable
fun LeagueScreen(
    viewModel: LeagueViewModel,
    onOpenFixtures: () -> Unit,
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbars = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbars)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("WOSFL Sync", style = MaterialTheme.typography.headlineMedium)
            state.activeCompetitionLabel?.let {
                Text("Active competition: $it")
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(onClick = viewModel::syncNow, label = { Text("Sync Now") })
                AssistChip(
                    onClick = viewModel::syncWosflFixtures,
                    label = { Text("Sync WOSFL Fixtures") },
                )
                AssistChip(
                    onClick = viewModel::syncWosflResults,
                    label = { Text("Sync WOSFL Results") },
                )
                AssistChip(
                    onClick = viewModel::syncStandingsFromActiveCompetition,
                    label = { Text("Sync Standings URL") },
                )
                AssistChip(onClick = onOpenFixtures, label = { Text("Open Fixtures") })
            }
            Text("Local scraped fixtures: ${state.localFixtureCount}")
            if (state.syncing || state.syncingFixtures || state.syncingStandings) CircularProgressIndicator()
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Fixtures") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Results") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Table") })
        }

        when (selectedTab) {
            0 -> FixturesTableContent(state.fixtures)

            1 -> ResultsTableContent(state.results)

            else -> LeagueTableContent(state.table)
        }
    }
}

@Composable
private fun FixturesTableContent(fixtures: List<SyncedFixture>) {
    val horizontalScroll = rememberScrollState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(horizontalScroll),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FixturesTableHeaderRow()
        }
        items(fixtures) { fixture ->
            FixturesTableDataRow(fixture)
        }
    }
}

@Composable
private fun FixturesTableHeaderRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HeaderCell("DATE/TIME", 120.dp, align = TextAlign.Start)
        HeaderCell("HOME TEAM", 220.dp, align = TextAlign.End)
        HeaderCell("VS", 72.dp, align = TextAlign.Center)
        HeaderCell("AWAY TEAM", 220.dp, align = TextAlign.Start)
        HeaderCell("DETAILS", 260.dp, align = TextAlign.Start)
    }
}

@Composable
private fun FixturesTableDataRow(fixture: SyncedFixture) {
    val neutralBackground = MaterialTheme.colorScheme.surfaceVariant
    val vsBackground = MaterialTheme.colorScheme.secondaryContainer
    val vsText = MaterialTheme.colorScheme.onSecondaryContainer

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
    }
}

private fun formatFixtureDateTime(fixture: SyncedFixture): String {
    val date = UkDateTimeFormatter.toUkDateDisplay(fixture.date)
    val time = UkDateTimeFormatter.toUkTimeDisplay(fixture.kickoffTime)
    return if (time.isBlank()) date else "$date\n$time"
}

private fun formatFixtureDetails(fixture: SyncedFixture): String {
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
private fun ResultsTableContent(results: List<SyncedResult>) {
    val horizontalScroll = rememberScrollState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(horizontalScroll),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            ResultsTableHeaderRow()
        }
        items(results) { result ->
            ResultsTableDataRow(result)
        }
    }
}

@Composable
private fun ResultsTableHeaderRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HeaderCell("DATE/TIME", 120.dp, align = TextAlign.Start)
        HeaderCell("HOME TEAM", 220.dp, align = TextAlign.End)
        HeaderCell("SCORE", 92.dp, align = TextAlign.Center)
        HeaderCell("AWAY TEAM", 220.dp, align = TextAlign.Start)
        HeaderCell("COMPETITION", 250.dp, align = TextAlign.Start)
    }
}

@Composable
private fun ResultsTableDataRow(result: SyncedResult) {
    val neutralBackground = MaterialTheme.colorScheme.surfaceVariant
    val scoreBackground = MaterialTheme.colorScheme.primary

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        BodyCell(
            text = formatResultDateTime(result.date),
            width = 120.dp,
            background = neutralBackground,
            align = TextAlign.Start,
        )
        BodyCell(
            text = result.homeTeam,
            width = 220.dp,
            background = neutralBackground,
            align = TextAlign.End,
            bold = true,
        )
        BodyCell(
            text = formatResultScore(result),
            width = 92.dp,
            background = scoreBackground,
            textColor = MaterialTheme.colorScheme.onPrimary,
            bold = true,
        )
        BodyCell(
            text = result.awayTeam,
            width = 220.dp,
            background = neutralBackground,
            align = TextAlign.Start,
            bold = true,
        )
        BodyCell(
            text = result.competition,
            width = 250.dp,
            background = neutralBackground,
            align = TextAlign.Start,
        )
    }
}

private fun formatResultDateTime(raw: String): String {
    val input = raw.trim()
    if (input.isBlank()) return input
    val date = RESULT_DATE_REGEX.find(input)?.value
    val time = RESULT_TIME_REGEX.find(input)?.value
    if (date != null && time != null) {
        return "${UkDateTimeFormatter.toUkDateDisplay(date)}\n${UkDateTimeFormatter.toUkTimeDisplay(time)}"
    }
    if (date != null) {
        return UkDateTimeFormatter.toUkDateDisplay(date)
    }
    return input
}

private fun formatResultScore(result: SyncedResult): String {
    val base = "${result.homeScore} - ${result.awayScore}"
    val status = result.status.trim()
    return if (status.isBlank() || status.equals("FT", ignoreCase = true)) {
        base
    } else {
        "$base\n$status"
    }
}

@Composable
private fun LeagueTableContent(rows: List<SyncedLeagueRow>) {
    val horizontalScroll = rememberScrollState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(horizontalScroll),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            LeagueTableHeaderRow()
        }
        items(rows) { row ->
            LeagueTableDataRow(row)
        }
    }
}

private val RESULT_DATE_REGEX =
    Regex("""\b\d{1,2}[/-]\d{1,2}[/-]\d{2,4}\b|\b\d{1,2}\s+[A-Za-z]{3,9}\s+\d{2,4}\b""")
private val RESULT_TIME_REGEX = Regex("""\b\d{1,2}:\d{2}\b""")

@Composable
private fun LeagueTableHeaderRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HeaderCell("#", 52.dp, align = TextAlign.Center)
        HeaderCell("TEAM", 240.dp, align = TextAlign.Start)
        HeaderCell("P", 60.dp, align = TextAlign.Center)
        HeaderCell("W", 60.dp, align = TextAlign.Center)
        HeaderCell("D", 60.dp, align = TextAlign.Center)
        HeaderCell("L", 60.dp, align = TextAlign.Center)
        HeaderCell("F", 60.dp, align = TextAlign.Center)
        HeaderCell("A", 60.dp, align = TextAlign.Center)
        HeaderCell("+/-", 70.dp, align = TextAlign.Center)
        HeaderCell("PTS", 76.dp, align = TextAlign.Center)
    }
}

@Composable
private fun LeagueTableDataRow(row: SyncedLeagueRow) {
    val cellBackground = MaterialTheme.colorScheme.surfaceVariant
    val teamBackground = MaterialTheme.colorScheme.primary
    val pointsBackground = MaterialTheme.colorScheme.primary

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        BodyCell(row.position.toString(), 52.dp, cellBackground)
        BodyCell(
            text = row.team,
            width = 240.dp,
            background = teamBackground,
            textColor = MaterialTheme.colorScheme.onPrimary,
            align = TextAlign.Start,
            bold = true,
        )
        BodyCell(row.played.toString(), 60.dp, cellBackground)
        BodyCell(row.won.toString(), 60.dp, cellBackground)
        BodyCell(row.drawn.toString(), 60.dp, cellBackground)
        BodyCell(row.lost.toString(), 60.dp, cellBackground)
        BodyCell(row.goalsFor.toString(), 60.dp, cellBackground)
        BodyCell(row.goalsAgainst.toString(), 60.dp, cellBackground)
        BodyCell(row.goalDifference.toString(), 70.dp, cellBackground)
        BodyCell(
            text = row.points.toString(),
            width = 76.dp,
            background = pointsBackground,
            textColor = MaterialTheme.colorScheme.onPrimary,
            bold = true,
        )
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
