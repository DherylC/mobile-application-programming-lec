package org.umn.dheryl.dheryl3470week13.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.umn.dheryl.dheryl3470week13.data.NoteRepository

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Sync started, runAttemptCount=$runAttemptCount")

        val repository = NoteRepository(applicationContext)
        val uploaded = repository.syncPending()

        Log.d(TAG, "Sync finished, $uploaded note(s) uploaded")
        return Result.success()
    }

    companion object {
        private const val TAG = "SyncWorker"
    }
}