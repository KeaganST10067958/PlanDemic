package com.keagan.plandemic.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.keagan.plandemic.R
import kotlin.random.Random

class NotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: return Result.success()
        val dueLabel = inputData.getString(KEY_DUE_LABEL) ?: ""

        createChannelIfNeeded()

        val notifId = Random.nextInt()
        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // use your launcher icon
            .setContentTitle("Task due today")
            .setContentText("$title $dueLabel")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$title $dueLabel"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(applicationContext)) {
            notify(notifId, builder.build())
        }
        return Result.success()
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Due Task Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Notifications for tasks due today" }
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "due_tasks_channel"
        const val KEY_TITLE = "key_title"
        const val KEY_DUE_LABEL = "key_due_label"

        fun input(title: String, dueLabel: String) =
            workDataOf(KEY_TITLE to title, KEY_DUE_LABEL to dueLabel)
    }
}
