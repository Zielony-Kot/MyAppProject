package com.example.mypets.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.ReminderEntity
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.data.repository.ReminderRepository
import com.example.mypets.domain.Pet
import com.example.mypets.domain.ReminderType
import com.example.mypets.domain.validation.Validators
import com.example.mypets.util.toLocalDate
import com.example.mypets.util.toLocalDateTime
import com.example.mypets.util.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

/** Stan formularza przypomnienia (dialog). null w CalendarUiState = dialog zamknięty. */
data class ReminderForm(
    val editingId: Long? = null,
    val petId: String? = null,
    val type: ReminderType = ReminderType.VACCINATION,
    val title: String = "",
    val note: String = "",
    val date: LocalDate,
    val time: LocalTime = LocalTime.of(9, 0),
    val petError: String? = null,
    val titleError: String? = null,
    val dateTimeError: String? = null,
    val isSaving: Boolean = false
)

data class CalendarUiState(
    val month: YearMonth,
    val selectedDate: LocalDate,
    val remindersForDay: List<ReminderEntity> = emptyList(),
    val daysWithReminders: Set<LocalDate> = emptySet(),
    val pets: List<Pet> = emptyList(),
    val form: ReminderForm? = null,
    val message: String? = null
)

/**
 * Kalendarz z przypomnieniami.
 */
class CalendarViewModel(
    private val reminderRepository: ReminderRepository,
    petRepository: PetRepository,
    authRepository: AuthRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val ownerId = authRepository.currentUserId.orEmpty()
    private val today = LocalDate.now(clock)

    private data class Selection(val month: YearMonth, val date: LocalDate)

    private val selection = MutableStateFlow(Selection(YearMonth.from(today), today))
    private val form = MutableStateFlow<ReminderForm?>(null)
    private val message = MutableStateFlow<String?>(null)

    private val pets: StateFlow<List<Pet>> = petRepository.observePets(ownerId)
        .catch {
            message.value = it.toUserMessage()
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<CalendarUiState> = combine(
        reminderRepository.observeReminders(ownerId),
        pets,
        selection,
        form,
        message
    ) { reminders, pets, sel, form, msg ->
        val zone = clock.zone
        CalendarUiState(
            month = sel.month,
            selectedDate = sel.date,
            remindersForDay = reminders.filter { it.dateTimeMillis.toLocalDate(zone) == sel.date },
            daysWithReminders = reminders.filter { !it.isDone }
                .map { it.dateTimeMillis.toLocalDate(zone) }
                .toSet(),
            pets = pets,
            form = form,
            message = msg
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CalendarUiState(YearMonth.from(today), today)
    )

    // --- Nawigacja po kalendarzu ---

    fun previousMonth() = selection.update { it.copy(month = it.month.minusMonths(1)) }
    fun nextMonth() = selection.update { it.copy(month = it.month.plusMonths(1)) }
    fun selectDate(date: LocalDate) = selection.update { Selection(YearMonth.from(date), date) }

    // --- Formularz ---

    fun openNewReminder() {
        val pets = pets.value
        if (pets.isEmpty()) {
            message.value = "Najpierw dodaj zwierzę na ekranie „Zwierzęta”."
            return
        }
        val date = selection.value.date.let { if (it.isBefore(today)) today else it }
        form.value = ReminderForm(
            petId = pets.singleOrNull()?.id,
            title = ReminderType.VACCINATION.label,
            date = date
        )
    }

    fun editReminder(reminder: ReminderEntity) {
        val dt = reminder.dateTimeMillis.toLocalDateTime(clock.zone)
        form.value = ReminderForm(
            editingId = reminder.id,
            petId = reminder.petId,
            type = reminder.type,
            title = reminder.title,
            note = reminder.note,
            date = dt.toLocalDate(),
            time = dt.toLocalTime()
        )
    }

    fun onPetSelected(petId: String) = form.update { it?.copy(petId = petId, petError = null) }

    /** Jeśli tytuł był domyślny (nazwa typu) – podmieniamy go na nowy typ. */
    fun onTypeSelected(type: ReminderType) = form.update { f ->
        f?.copy(
            type = type,
            title = if (f.title.isBlank() || f.title == f.type.label) type.label else f.title,
            titleError = null
        )
    }

    fun onTitleChange(value: String) = form.update { it?.copy(title = value, titleError = null) }
    fun onNoteChange(value: String) = form.update { it?.copy(note = value) }
    fun onDateChange(date: LocalDate) = form.update { it?.copy(date = date, dateTimeError = null) }
    fun onTimeChange(time: LocalTime) = form.update { it?.copy(time = time, dateTimeError = null) }
    fun dismissForm() {
        form.value = null
    }

    fun saveReminder() {
        val f = form.value ?: return
        if (f.isSaving) return
        val pet = pets.value.firstOrNull { it.id == f.petId }
        val millis = LocalDateTime.of(f.date, f.time).atZone(clock.zone).toInstant().toEpochMilli()

        val petError = if (pet == null) "Wybierz zwierzę" else null
        val titleError = Validators.reminderTitle(f.title)
        val dateTimeError = Validators.reminderDateTime(millis, clock.millis())
        if (pet == null || titleError != null || dateTimeError != null) {
            form.value = f.copy(petError = petError, titleError = titleError, dateTimeError = dateTimeError)
            return
        }

        viewModelScope.launch {
            form.update { it?.copy(isSaving = true) }
            try {
                reminderRepository.save(
                    ReminderEntity(
                        id = f.editingId ?: 0,
                        ownerId = ownerId,
                        petId = pet.id,
                        petName = pet.name,
                        type = f.type,
                        title = f.title.trim(),
                        note = f.note.trim(),
                        dateTimeMillis = millis
                    )
                )
                form.value = null
                selectDate(f.date)
                message.value = "Zapisano przypomnienie"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                form.update { it?.copy(isSaving = false) }
                message.value = e.toUserMessage()
            }
        }
    }

    fun toggleDone(reminder: ReminderEntity) = launchSafely {
        reminderRepository.setDone(reminder, !reminder.isDone)
    }

    fun deleteReminder(reminder: ReminderEntity) = launchSafely {
        reminderRepository.delete(reminder)
        message.value = "Usunięto przypomnienie"
    }

    fun messageShown() {
        message.value = null
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message.value = e.toUserMessage()
            }
        }
    }
}
