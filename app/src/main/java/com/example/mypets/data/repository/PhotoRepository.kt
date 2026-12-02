package com.example.mypets.data.repository

import android.content.Context
import android.net.Uri
import com.example.mypets.data.PetPhotoDao
import com.example.mypets.data.PetPhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

interface PhotoRepository {
    fun observePhotos(petId: String, ownerId: String): Flow<List<PetPhotoEntity>>
    suspend fun addPhoto(petId: String, ownerId: String, uri: Uri)
    suspend fun deletePhoto(photo: PetPhotoEntity)
    suspend fun deleteAllForPet(petId: String)
}

/**
 * Album zdjęć. Wybrane zdjęcie jest KOPIOWANE do prywatnego katalogu aplikacji:
 * - inne aplikacje nie mają do niego dostępu (bezpieczeństwo),
 * - zdjęcie nie zniknie, gdy użytkownik usunie je z galerii (trwałość).
 * Operacje na plikach wykonujemy na Dispatchers.IO – nie blokujemy wątku UI.
 */
class LocalPhotoRepository(
    private val context: Context,
    private val dao: PetPhotoDao
) : PhotoRepository {

    override fun observePhotos(petId: String, ownerId: String) = dao.observeForPet(petId, ownerId)

    override suspend fun addPhoto(petId: String, ownerId: String, uri: Uri) {
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "photos/$ownerId/$petId").apply { mkdirs() }
            val file = File(dir, "${System.currentTimeMillis()}.jpg")
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Nie udało się odczytać wybranego zdjęcia")
            input.use { source -> file.outputStream().use { target -> source.copyTo(target) } }
            dao.insert(
                PetPhotoEntity(
                    petId = petId,
                    ownerId = ownerId,
                    filePath = file.absolutePath,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun deletePhoto(photo: PetPhotoEntity) {
        withContext(Dispatchers.IO) {
            File(photo.filePath).delete()
            dao.delete(photo)
        }
    }

    override suspend fun deleteAllForPet(petId: String) {
        withContext(Dispatchers.IO) {
            dao.getForPet(petId).forEach { File(it.filePath).delete() }
            dao.deleteForPet(petId)
        }
    }
}
