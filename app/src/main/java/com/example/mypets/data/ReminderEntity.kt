package com.example.mypets.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mypets.domain.ReminderType

/**
 * Zaplanowane działanie (szczepienie, badanie, zakup karmy...) zapisane lokalnie w Room.
 *
 * @property dateTimeMillis termin w milisekundach od epoki (strefa lokalna przy przeliczaniu).
 * @property petName kopia imienia – żeby powiadomienie nie musiało pytać Firestore.
 */
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,
    val petId: String,
    val petName: String,
    val type: ReminderType,
    val title: String,
    val note: String = "",
    val dateTimeMillis: Long,
    val isDone: Boolean = false
)
