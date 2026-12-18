package org.umn.dheryl.dheryl3470week13.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.umn.dheryl.dheryl3470week13.data.NoteRepository
import org.umn.dheryl.dheryl3470week13.work.SyncScheduler

class SyncViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NoteRepository(application)
    private val scheduler = SyncScheduler(application)
    private val refresh = MutableStateFlow(0)
    val uiState: StateFlow<NotesUiState> =
        combine(scheduler.syncWorkInfos, refresh) { workInfos, _ ->
            NotesUiState(
                notes = repository.getNotes(),
                isSyncing = workInfos.any {
                    it.state == WorkInfo.State.RUNNING
                },
                workStates = workInfos.groupingBy { it.state }.eachCount()
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            NotesUiState()
        )
    fun syncNow() = scheduler.syncNow()
    fun syncLater() = scheduler.syncNow(delaySeconds = 10)
    fun cancelSync() = scheduler.cancelSync()
    fun resetSyncStatus() {
        repository.resetSyncStatus()
        refresh.update { it + 1 }
    }
}