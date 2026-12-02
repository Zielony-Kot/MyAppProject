package com.example.mypets.ui.pets

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.PetPhotoEntity
import com.example.mypets.data.ReminderEntity
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.data.repository.PhotoRepository
import com.example.mypets.data.repository.ReminderRepository
import com.example.mypets.domain.Pet
import com.example.mypets.ui.ARG_PET_ID
import com.example.mypets.util.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PetDetailUiState(
    val isLoading: Boolean = true,
    val pet: Pet? = null,
    val photos: List<PetPhotoEntity> = emptyList(),
    val upcomingReminders: List<ReminderEntity> = emptyList(),
    val errorMessage: String? = null,
    val isWorking: Boolean = false,
    val isDeleted: Boolean = false
)

/** Szczegóły zwierzęcia: dane, najbliższe przypomnienia i album zdjęć. */
class PetDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val petRepository: PetRepository,
    private val photoRepository: PhotoRepository,
    private val reminderRepository: ReminderRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val petId: String = checkNotNull(savedStateHandle[ARG_PET_ID])
    private val ownerId = authRepository.currentUserId.orEmpty()

    private data class Transient(
        val message: String? = null,
        val working: Boolean = false,
        val deleted: Boolean = false
    )

    private val transient = MutableStateFlow(Transient())

    val uiState: StateFlow<PetDetailUiState> = combine(
        petRepository.observePets(ownerId)
            .map { list -> Result.success(list.firstOrNull { it.id == petId }) }
            .catch { emit(Result.failure(it)) },
        photoRepository.observePhotos(petId, ownerId),
        reminderRepository.observeReminders(ownerId),
        transient
    ) { petResult, photos, reminders, t ->
        val now = System.currentTimeMillis()
        PetDetailUiState(
            isLoading = false,
            pet = petResult.getOrNull(),
            photos = photos,
            upcomingReminders = reminders
                .filter { it.petId == petId && !it.isDone && it.dateTimeMillis >= now }
                .take(5),
            errorMessage = t.message ?: petResult.exceptionOrNull()?.toUserMessage(),
            isWorking = t.working,
            isDeleted = t.deleted
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PetDetailUiState())

    fun addPhoto(uri: Uri) = runAction { photoRepository.addPhoto(petId, ownerId, uri) }

    fun deletePhoto(photo: PetPhotoEntity) = runAction { photoRepository.deletePhoto(photo) }

    /** Usuwa zwierzę wraz z jego przypomnieniami i zdjęciami. */
    fun deletePet() = runAction {
        petRepository.deletePet(petId)
        reminderRepository.deleteForPet(petId)
        photoRepository.deleteAllForPet(petId)
        transient.update { it.copy(deleted = true) }
    }

    fun messageShown() = transient.update { it.copy(message = null) }

    private fun runAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            transient.update { it.copy(working = true) }
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                transient.update { it.copy(message = e.toUserMessage()) }
            } finally {
                transient.update { it.copy(working = false) }
            }
        }
    }
}
