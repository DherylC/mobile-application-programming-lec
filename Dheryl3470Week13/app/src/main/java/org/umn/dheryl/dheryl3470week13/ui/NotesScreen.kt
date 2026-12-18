package org.umn.dheryl.dheryl3470week13.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.dheryl.dheryl3470week13.data.Note

@Composable
private fun SyncButtons(viewModel: SyncViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { viewModel.syncNow() }) {
            Text("Sync now")
        }
        Button(onClick = { viewModel.syncLater() }) {
            Text("Sync in 10 s")
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { viewModel.cancelSync() }) {
            Text("Cancel sync")
        }
        OutlinedButton(onClick = { viewModel.resetSyncStatus() }) {
            Text("Reset status")
        }
    }
}

private fun workStatesText(uiState: NotesUiState): String =
    if (uiState.workStates.isEmpty()) {
        "no work yet"
    } else {
        uiState.workStates.entries.joinToString { "${it.key}: ${it.value}" }
    }


@Composable
private fun NoteCard(note: Note) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleMedium)
            Text(note.content)
            Text(
                text = if (note.isSynced) "Synced" else "Pending sync",
                color = if (note.isSynced) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun NotesScreen(viewModel: SyncViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Notes App", style = MaterialTheme.typography.headlineMedium)

            SyncButtons(viewModel)

            Text("Work states: " + workStatesText(uiState))

            if (uiState.isSyncing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.notes, key = { it.id }) { note ->
                    NoteCard(note)
                }
            }
        }
    }
}