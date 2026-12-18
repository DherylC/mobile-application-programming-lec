package org.umn.dheryl.dheryl3470week13.work

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class SyncScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context)
    val syncWorkInfos = workManager.getWorkInfosByTagFlow(TAG_SYNC)
    fun syncNow(delaySeconds: Long = 0) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .addTag(TAG_SYNC)
            .build()

        workManager.enqueue(request)
    }
    fun cancelSync() {
        workManager.cancelAllWorkByTag(TAG_SYNC)
    }
    companion object {
        const val TAG_SYNC = "sync"
    }
}