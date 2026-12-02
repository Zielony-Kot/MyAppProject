package com.example.mypets.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Interfejs DAO (Data Access Object) dla lokalnych notatek.
 * Zawiera funkcje do pobierania, wstawiania oraz usuwania notatek dla użytkownika.
 */
@Dao
interface PetNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: PetNote)

    @Query("SELECT * FROM pet_notes WHERE petId = :petId AND ownerId = :userId ORDER BY date DESC")
    fun getNotesForPet(petId: String, userId: String): Flow<List<PetNote>>

    @Delete
    suspend fun deleteNote(note: PetNote)

    @Query("DELETE FROM pet_notes WHERE petId = :petId")
    suspend fun deleteNotesForPet(petId: String)
}
