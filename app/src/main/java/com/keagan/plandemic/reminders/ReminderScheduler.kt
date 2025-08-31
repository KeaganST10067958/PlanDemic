package com.keagan.plandemic.reminders

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

object ReminderScheduler {

    private const val MORNING_HOUR = 9   // 09:00 on due date
    private const val EVENING_HOUR = 19  // 19:00 the day before

    /** Schedule both morning-of and evening-before reminders for this task. */
    fun scheduleMorningAndEvening(context: Context, taskId: String, title: String, dueDateMillis: Long) {
        scheduleMorning(context, taskId, title, dueDateMillis)
        scheduleEveningBefore(context, taskId, title, dueDateMillis)
    }

    /** Cancel all reminders associated with this task. */
    fun cancelAllForTask(context: Context, taskId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueNameMorning(taskId))
        WorkManager.getInstance(context).cancelUniqueWork(uniqueNameEvening(taskId))
    }

    private fun scheduleMorning(context: Context, taskId: String, title: String, dueDateMillis: Long) {
        val triggerAt = setTimeOfDay(dueDateMillis, MORNING_HOUR, 0)
        val delayMs = max(0L, triggerAt - System.currentTimeMillis())
        if (delayMs == 0L) return

        val label = "• ${formatDate(dueDateMillis)} at ${pad2(MORNING_HOUR)}:00"
        val data = NotificationWorker.input(title, label)

        val req = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInputData(data)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueNameMorning(taskId),
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    private fun scheduleEveningBefore(context: Context, taskId: String, title: String, dueDateMillis: Long) {
        val prevDay = shiftDays(dueDateMillis, -1)
        val triggerAt = setTimeOfDay(prevDay, EVENING_HOUR, 0)
        val delayMs = max(0L, triggerAt - System.currentTimeMillis())
        if (delayMs == 0L) return

        val label = "• Tomorrow (${formatDate(dueDateMillis)}) — plan tonight"
        val data = NotificationWorker.input(title, label)

        val req = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInputData(data)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueNameEvening(taskId),
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    private fun uniqueNameMorning(taskId: String) = "task_${taskId}_reminder_morning"
    private fun uniqueNameEvening(taskId: String) = "task_${taskId}_reminder_evening"

    /* ---------- time helpers ---------- */

    private fun setTimeOfDay(dayMillis: Long, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = dayMillis
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun shiftDays(dayMillis: Long, deltaDays: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = dayMillis
        cal.add(Calendar.DATE, deltaDays)
        return cal.timeInMillis
    }

    private fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    private fun pad2(v: Int) = v.toString().padStart(2, '0')
}
