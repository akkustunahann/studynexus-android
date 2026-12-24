package com.example.ctis487_project.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.ctis487_project.R
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.util.DateUtil

//WorkManager runs doWork() in the background, even if the app is closed
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val today = DateUtil.today()
        val items = StudyDB.getInstance(applicationContext).studyDAO().getReminderItems(
            today, today + 2, DateUtil.monday(today), DateUtil.dayOfWeek(today))

        //nothing to remind
        if (items.isEmpty())
            return Result.success()

        //Android 13+ needs notification permission
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            return Result.success()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "study_reminders"
        val channel = NotificationChannel(channelId,
            applicationContext.getString(R.string.notification_channel),
            NotificationManager.IMPORTANCE_DEFAULT)
        manager.createNotificationChannel(channel)

        var text = ""
        for (i in 0 until items.size) {
            if (i < 3)
                text += items[i].course + ": " + items[i].topic + "\n"
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(applicationContext.getString(R.string.notification_title))
            .setContentText(applicationContext.getString(R.string.notification_body, items.size))
            .setStyle(NotificationCompat.BigTextStyle().bigText(text.trim()))
            .setAutoCancel(true)
            .build()
        manager.notify(1, notification)

        return Result.success()
    }
}
