package com.example.mypets.ui.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.ReminderEntity
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.data.repository.ReminderRepository
import com.example.mypets.data.repository.SettingsRepository
import com.example.mypets.domain.Pet
import com.example.mypets.util.toLocalDate
import com.example.mypets.util.toUserMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class PetListUiState(
    val isLoading: Boolean = true,
    val pets: List<Pet> = emptyList(),
    val errorMessage: String? = null,
    val todayReminders: List<ReminderEntity> = emptyList(),
    val showTodayPopup: Boolean = false
)

class PetListViewModel(
    petRepository: PetRepository,
    reminderRepository: ReminderRepository,
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val ownerId = authRepository.currentUserId.orEmpty()
    private val retryTrigger = MutableStateFlow(0)
    private val popupDismissed = MutableStateFlow(false)

    /** Błąd sieci/bazy nie zabija strumienia – zamieniamy go na Result. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val petsResult: Flow<Result<List<Pet>>> = retryTrigger.flatMapLatest {
        petRepository.observePets(ownerId)
            .map { Result.success(it) }
            .catch { emit(Result.failure(it)) }
    }

    val uiState: StateFlow<PetListUiState> = combine(
        petsResult,
        reminderRepository.observeReminders(ownerId),
        settingsRepository.settings,
        popupDismissed
    ) { pets, reminders, settings, dismissed ->
        val today = LocalDate.now()
        val todayReminders = reminders.filter { !it.isDone && it.dateTimeMillis.toLocalDate() == today }
        PetListUiState(
            isLoading = false,
            pets = pets.getOrDefault(emptyList()),
            errorMessage = pets.exceptionOrNull()?.toUserMessage(),
            todayReminders = todayReminders,
            showTodayPopup = settings.showTodayPopup && !dismissed && todayReminders.isNotEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PetListUiState())

    fun retry() = retryTrigger.update { it + 1 }

    /** Popup "Dziś zaplanowane" pokazujemy raz – stan w ViewModelu przeżywa obrót ekranu. */
    fun dismissTodayPopup() {
        popupDismissed.value = true
    }
}
