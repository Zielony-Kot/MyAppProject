package com.example.mypets

import com.example.mypets.domain.Pet
import com.example.mypets.domain.ReminderType
import com.example.mypets.fakes.FakeAuthRepository
import com.example.mypets.fakes.FakePetRepository
import com.example.mypets.fakes.FakeReminderRepository
import com.example.mypets.fakes.MainDispatcherRule
import com.example.mypets.ui.calendar.CalendarViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // "Dziś" = 30.11.2026, 10:00 UTC
    private val clock = Clock.fixed(Instant.parse("2026-11-30T10:00:00Z"), ZoneOffset.UTC)
    private val reminders = FakeReminderRepository()
    private val pets = FakePetRepository().apply {
        seed(Pet(id = "p1", ownerId = "user-1", name = "Burek", species = "Pies"))
    }
    // lazy: ViewModel musi powstać PO podmianie Dispatchers.Main przez regułę
    private val vm by lazy { CalendarViewModel(reminders, pets, FakeAuthRepository("user-1"), clock) }

    @Test
    fun `przypomnienie w przeszłości jest odrzucane`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.openNewReminder()
        vm.onTimeChange(LocalTime.of(8, 0)) // dziś 8:00 – już minęło

        vm.saveReminder()

        assertNotNull(vm.uiState.value.form?.dateTimeError)
        assertTrue(reminders.reminders.isEmpty())
    }

    @Test
    fun `poprawne przypomnienie zostaje zapisane i dialog się zamyka`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.openNewReminder()
        // jedyne zwierzę wybierane jest automatycznie
        assertEquals("p1", vm.uiState.value.form?.petId)
        vm.onTypeSelected(ReminderType.CHECKUP)
        vm.onDateChange(LocalDate.of(2026, 12, 5))

        vm.saveReminder()

        assertNull(vm.uiState.value.form)
        val saved = reminders.reminders.single()
        assertEquals("Badanie kontrolne", saved.title)
        assertEquals("Burek", saved.petName)
        assertTrue(LocalDate.of(2026, 12, 5) in vm.uiState.value.daysWithReminders)
    }

    @Test
    fun `pusty tytuł pokazuje błąd walidacji`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.openNewReminder()
        vm.onTitleChange("")
        vm.onDateChange(LocalDate.of(2026, 12, 5))

        vm.saveReminder()

        assertNotNull(vm.uiState.value.form?.titleError)
    }
}
