package org.umn.dheryl.dheryl3470week13.ui

import androidx.work.WorkInfo
import org.umn.dheryl.dheryl3470week13.data.Note

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val isSyncing: Boolean = false,
    val workStates: Map<WorkInfo.State, Int> = emptyMap()
)