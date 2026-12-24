package com.example.ctis487_project.util

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.ctis487_project.worker.ReminderWorker
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun schedule(context: Context) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(8, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val wait = Duration.between(now, next).toMillis().coerceAtLeast(0)
        val work = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(wait, TimeUnit.MILLISECONDS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "study_nexus_daily", ExistingPeriodicWorkPolicy.KEEP, work)
    }
    fun testNow(context: Context) = WorkManager.getInstance(context)
        .enqueue(OneTimeWorkRequestBuilder<ReminderWorker>().build())
}
