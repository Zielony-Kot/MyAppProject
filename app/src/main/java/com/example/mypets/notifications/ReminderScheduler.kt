package com.example.mypets.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.mypets.data.ReminderEntity
import java.util.concurrent.TimeUnit

interface ReminderScheduler {
    fun schedule(reminder: ReminderEntity)
    fun cancel(reminderId: Long)
}

/**
 * Planuje powiadomienie na termin przypomnienia.
 * WorkManager przeżywa zamknięcie aplikacji i restart telefonu.
 */
class WorkManagerReminderScheduler(context: Context) : ReminderScheduler {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun schedule(reminder: ReminderEntity) {
        val delay = reminder.dateTimeMillis - System.currentTimeMillis()
        if (delay <= 0 || reminder.isDone) return

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_REMINDER_ID to reminder.id))
            .build()

        workManager.enqueueUniqueWork(workName(reminder.id), ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(reminderId: Long) {
        workManager.cancelUniqueWork(workName(reminderId))
    }

    private fun workName(id: Long) = "reminder_$id"
}
