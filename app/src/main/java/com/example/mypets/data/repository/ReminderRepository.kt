package com.example.mypets.data.repository

import com.example.mypets.data.ReminderDao
import com.example.mypets.data.ReminderEntity
import com.example.mypets.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeReminders(ownerId: String): Flow<List<ReminderEntity>>
    suspend fun getById(id: Long): ReminderEntity?
    suspend fun save(reminder: ReminderEntity): Long
    suspend fun setDone(reminder: ReminderEntity, done: Boolean)
    suspend fun delete(reminder: ReminderEntity)
    suspend fun deleteForPet(petId: String)
}

/** Zapis w Room + planowanie powiadomienia w WorkManagerze. */
class RoomReminderRepository(
    private val dao: ReminderDao,
    private val scheduler: ReminderScheduler
) : ReminderRepository {

    override fun observeReminders(ownerId: String) = dao.observeAll(ownerId)

    override suspend fun getById(id: Long) = dao.getById(id)

    override suspend fun save(reminder: ReminderEntity): Long {
        val id = dao.upsert(reminder)
        scheduler.schedule(reminder.copy(id = id))
        return id
    }

    override suspend fun setDone(reminder: ReminderEntity, done: Boolean) {
        dao.setDone(reminder.id, done)
        if (done) scheduler.cancel(reminder.id) else scheduler.schedule(reminder.copy(isDone = false))
    }

    override suspend fun delete(reminder: ReminderEntity) {
        scheduler.cancel(reminder.id)
        dao.delete(reminder)
    }

    override suspend fun deleteForPet(petId: String) {
        dao.getForPet(petId).forEach { scheduler.cancel(it.id) }
        dao.deleteForPet(petId)
    }
}
