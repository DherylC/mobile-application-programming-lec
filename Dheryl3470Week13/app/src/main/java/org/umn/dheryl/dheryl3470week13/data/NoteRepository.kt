package org.umn.dheryl.dheryl3470week13.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.*
import kotlinx.coroutines.withContext

class NoteRepository(context: Context) {
    private val prefs =
        context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val sampleNotes = listOf(
        Note("1", "Submit report", "Practicum report is due at 23:59."),
        Note("2", "Buy groceries", "Milk, eggs and bread."),
        Note("3", "Team meeting", "Discuss the final project.")
    )
    fun getNotes(): List<Note> = sampleNotes.map { note ->
        note.copy(isSynced = prefs.getBoolean(note.id, false))
    }
    suspend fun syncPending(): Int = withContext(Dispatchers.IO) {
        val pending = getNotes().filter { !it.isSynced }
        delay(5_000)
        prefs.edit {
            pending.forEach { putBoolean(it.id, true) }
        }
        pending.size
    }
    fun resetSyncStatus() {
        prefs.edit { clear() }
    }
}