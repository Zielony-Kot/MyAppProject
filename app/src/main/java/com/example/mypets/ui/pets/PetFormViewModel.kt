package com.example.mypets.ui.pets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.domain.Pet
import com.example.mypets.domain.validation.Validators
import com.example.mypets.ui.ARG_PET_ID
import com.example.mypets.util.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PetFormUiState(
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val birthDate: String = "",
    val nameError: String? = null,
    val speciesError: String? = null,
    val breedError: String? = null,
    val birthDateError: String? = null,
    val isEdit: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

/**
 * Formularz dodawania i edycji zwierzęcia.
 * POPRAWKA: wcześniej imię/gatunek/rasę przekazywano w trasie nawigacji
 * ("edit_screen/{id}/{name}/...").
 * Teraz przekazujemy tylko id, a dane ładuje ViewModel.
 */
class PetFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val petRepository: PetRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val petId: String? = savedStateHandle.get<String>(ARG_PET_ID)

    private val _uiState = MutableStateFlow(
        PetFormUiState(isEdit = petId != null, isLoading = petId != null)
    )
    val uiState: StateFlow<PetFormUiState> = _uiState.asStateFlow()

    init {
        petId?.let(::loadPet)
    }

    private fun loadPet(id: String) {
        viewModelScope.launch {
            try {
                val pet = petRepository.getPet(id)
                _uiState.update {
                    if (pet == null) it.copy(isLoading = false, errorMessage = "Nie znaleziono zwierzęcia")
                    else it.copy(
                        isLoading = false,
                        name = pet.name,
                        species = pet.species,
                        breed = pet.breed,
                        birthDate = pet.birthDate
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onSpeciesChange(value: String) = _uiState.update { it.copy(species = value, speciesError = null) }
    fun onBreedChange(value: String) = _uiState.update { it.copy(breed = value, breedError = null) }
    fun onBirthDateChange(value: String) =
        _uiState.update { it.copy(birthDate = value, birthDateError = null) }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    fun save() {
        val s = _uiState.value
        if (s.isSaving || s.isLoading) return

        val nameError = Validators.petName(s.name)
        val speciesError = Validators.species(s.species)
        val breedError = Validators.breed(s.breed)
        val birthDateError = Validators.birthDate(s.birthDate)
        if (listOf(nameError, speciesError, breedError, birthDateError).any { it != null }) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    speciesError = speciesError,
                    breedError = breedError,
                    birthDateError = birthDateError
                )
            }
            return
        }

        val ownerId = authRepository.currentUserId
        if (ownerId == null) {
            _uiState.update { it.copy(errorMessage = "Sesja wygasła. Zaloguj się ponownie.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val pet = Pet(
                    id = petId.orEmpty(),
                    ownerId = ownerId,
                    name = s.name.trim(),
                    species = s.species,
                    breed = s.breed.trim(),
                    birthDate = s.birthDate.trim()
                )
                if (petId == null) petRepository.addPet(pet) else petRepository.updatePet(pet)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.toUserMessage()) }
            }
        }
    }
}
