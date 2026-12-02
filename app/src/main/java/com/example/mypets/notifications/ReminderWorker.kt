package com.example.mypets.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mypets.MyPetsApplication
import com.example.mypets.util.DateFormats
import com.example.mypets.util.toLocalDateTime
import kotlinx.coroutines.flow.first

/** Uruchamiany przez WorkManager w terminie przypomnienia – pokazuje powiadomienie. */
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getLong(KEY_REMINDER_ID, -1L)
        if (id < 0) return Result.failure()

        val container = (applicationContext as MyPetsApplication).container
        val reminder = container.reminderRepository.getById(id) ?: return Result.success()

        // Kontrola dostępu: nie pokazujemy przypomnień innego (wylogowanego) użytkownika
        if (reminder.isDone || reminder.ownerId != container.authRepository.currentUserId) {
            return Result.success()
        }
        if (!container.settingsRepository.settings.first().remindersEnabled) {
            return Result.success()
        }

        val time = reminder.dateTimeMillis.toLocalDateTime().format(DateFormats.TIME)
        NotificationHelper.showReminder(
            context = applicationContext,
            notificationId = id.toInt(),
            title = "${reminder.type.label}: ${reminder.petName}",
            text = "${reminder.title} (godz. $time)" +
                if (reminder.note.isNotBlank()) "\n${reminder.note}" else ""
        )
        return Result.success()
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
    }
}
