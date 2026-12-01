package com.example.mypets.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Zdjęcie w albumie zwierzęcia. Sam plik leży w prywatnym katalogu aplikacji
 * (filesDir), w bazie trzymamy tylko jego ścieżkę.
 */
@Entity(tableName = "pet_photos")
data class PetPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: String,
    val ownerId: String,
    val filePath: String,
    val addedAt: Long
)

@Dao
interface PetPhotoDao {
    @Query("SELECT * FROM pet_photos WHERE petId = :petId AND ownerId = :ownerId ORDER BY addedAt DESC")
    fun observeForPet(petId: String, ownerId: String): Flow<List<PetPhotoEntity>>

    @Query("SELECT * FROM pet_photos WHERE petId = :petId")
    suspend fun getForPet(petId: String): List<PetPhotoEntity>

    @Insert
    suspend fun insert(photo: PetPhotoEntity): Long

    @Delete
    suspend fun delete(photo: PetPhotoEntity)

    @Query("DELETE FROM pet_photos WHERE petId = :petId")
    suspend fun deleteForPet(petId: String)
}
