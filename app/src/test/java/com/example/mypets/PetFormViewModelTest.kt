package com.example.mypets

import androidx.lifecycle.SavedStateHandle
import com.example.mypets.domain.Pet
import com.example.mypets.fakes.FakeAuthRepository
import com.example.mypets.fakes.FakePetRepository
import com.example.mypets.fakes.MainDispatcherRule
import com.example.mypets.ui.ARG_PET_ID
import com.example.mypets.ui.pets.PetFormViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PetFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val petRepository = FakePetRepository()
    private val authRepository = FakeAuthRepository(currentUserId = "user-1")

    private fun newViewModel(petId: String? = null) = PetFormViewModel(
        SavedStateHandle(if (petId != null) mapOf(ARG_PET_ID to petId) else emptyMap()),
        petRepository,
        authRepository
    )

    @Test
    fun `pusty formularz pokazuje błędy i nic nie zapisuje`() {
        val vm = newViewModel()

        vm.save()

        val state = vm.uiState.value
        assertNotNull(state.nameError)
        assertNotNull(state.speciesError)
        assertFalse(state.isSaved)
        assertTrue(petRepository.pets.isEmpty())
    }

    @Test
    fun `poprawny formularz zapisuje zwierzę z identyfikatorem właściciela`() {
        val vm = newViewModel()
        vm.onNameChange("  Burek ")
        vm.onSpeciesChange("Pies")
        vm.onBreedChange("Labrador")

        vm.save()

        assertTrue(vm.uiState.value.isSaved)
        val saved = petRepository.pets.single()
        assertEquals("Burek", saved.name)
        assertEquals("user-1", saved.ownerId)
        assertEquals("Labrador", saved.breed)
    }

    @Test
    fun `tryb edycji wczytuje dane i zapisuje zmiany`() {
        petRepository.seed(Pet(id = "p1", ownerId = "user-1", name = "Mruczek", species = "Kot"))
        val vm = newViewModel(petId = "p1")

        assertTrue(vm.uiState.value.isEdit)
        assertEquals("Mruczek", vm.uiState.value.name)

        vm.onBreedChange("Maine Coon")
        vm.save()

        assertEquals("Maine Coon", petRepository.pets.single().breed)
    }

    @Test
    fun `błąd repozytorium wyświetla komunikat zamiast zapisu`() {
        petRepository.shouldFail = true
        val vm = newViewModel()
        vm.onNameChange("Burek")
        vm.onSpeciesChange("Pies")

        vm.save()

        assertFalse(vm.uiState.value.isSaved)
        assertNotNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun `brak zalogowanego użytkownika blokuje zapis`() {
        authRepository.currentUserId = null
        val vm = newViewModel()
        vm.onNameChange("Burek")
        vm.onSpeciesChange("Pies")

        vm.save()

        assertFalse(vm.uiState.value.isSaved)
        assertTrue(petRepository.pets.isEmpty())
    }
}
