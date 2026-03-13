package com.matchdaymedia.app.ui.graphics

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.util.graphics.GraphicRenderPayload

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GraphicEditorScreen(
    viewModel: GraphicEditorViewModel,
    matchId: Long,
    graphicTypeName: String,
    onBack: () -> Unit,
) {
    LaunchedEffect(matchId, graphicTypeName) {
        viewModel.load(matchId, graphicTypeName)
    }
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbars = remember { SnackbarHostState() }
    val folderPicker = rememberLauncherForActivityResult(OpenDocumentTree()) { uri ->
        viewModel.setExportFolder(uri?.toString())
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbars.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val payload = viewModel.buildPayload(state)

    Column(modifier = Modifier.fillMaxSize()) {
        SnackbarHost(hostState = snackbars)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Graphic Editor", style = MaterialTheme.typography.headlineMedium)
                Text(state.match?.let { "${it.homeTeam} vs ${it.awayTeam}" } ?: "Match unavailable")
            }
            item {
                Card {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Template Type", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GraphicType.entries.forEach { type ->
                                FilterChip(
                                    selected = state.graphicType == type,
                                    onClick = { viewModel.setType(type) },
                                    label = { Text(type.name.replace('_', ' ')) },
                                )
                            }
                        }
                        Text("Aspect Ratio", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AspectRatioType.entries.forEach { aspect ->
                                FilterChip(
                                    selected = state.aspectRatio == aspect,
                                    onClick = { viewModel.setAspect(aspect) },
                                    label = { Text(aspect.name) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = state.headline,
                            onValueChange = viewModel::setHeadline,
                            label = { Text("Headline") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.scoreLine,
                            onValueChange = viewModel::setScore,
                            label = { Text("Score Line (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = state.body,
                            onValueChange = viewModel::setBody,
                            label = { Text("Body Lines (one per line)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Export Folder: ${state.exportFolderUri ?: "Not selected"}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { folderPicker.launch(null) }, label = { Text("Pick Folder") })
                            AssistChip(onClick = viewModel::exportOne, label = { Text("Export PNG") })
                            AssistChip(onClick = viewModel::batchExportAll, label = { Text("Batch Export Match") })
                            AssistChip(onClick = onBack, label = { Text("Back") })
                        }
                        if (state.exporting) CircularProgressIndicator()
                    }
                }
            }
            item {
                Text("Live Preview", style = MaterialTheme.typography.titleMedium)
                GraphicPreviewCard(
                    payload = payload,
                    aspectRatio = state.aspectRatio,
                    primaryColor = Color(state.branding.primaryColor),
                    secondaryColor = Color(state.branding.secondaryColor),
                )
            }
        }
    }
}

@Composable
private fun GraphicPreviewCard(
    payload: GraphicRenderPayload,
    aspectRatio: AspectRatioType,
    primaryColor: Color,
    secondaryColor: Color,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio.width.toFloat() / aspectRatio.height.toFloat()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(primaryColor, secondaryColor)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(payload.headline, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(payload.fixtureLine, color = Color.White, style = MaterialTheme.typography.titleMedium)
                payload.scoreLine?.let {
                    Text(it, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                AsyncImage(
                    model = payload.clubBadgeUri,
                    contentDescription = "Club badge",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.small),
                )
                Column(horizontalAlignment = Alignment.End) {
                    payload.bodyLines.take(4).forEach { line ->
                        Text(line, color = Color.White)
                    }
                    Text(payload.venueAndDate ?: "", color = Color.White)
                    Text(payload.sponsorText ?: "", color = Color.White)
                }
            }
        }
    }
}
