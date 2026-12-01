package com.example.mypets

import com.example.mypets.fakes.FakeAuthRepository
import com.example.mypets.fakes.MainDispatcherRule
import com.example.mypets.ui.auth.AuthViewModel
import com.example.mypets.ui.contact.ContactEvent
import com.example.mypets.ui.contact.ContactViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ContactAndAuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // --- Kontakt ---

    @Test
    fun `email użytkownika jest wstępnie wpisany`() {
        val vm = ContactViewModel(FakeAuthRepository(currentUserEmail = "ola@example.com"))
        assertEquals("ola@example.com", vm.uiState.value.email)
    }

    @Test
    fun `niepełny formularz kontaktowy pokazuje błędy`() {
        val vm = ContactViewModel(FakeAuthRepository())
        vm.submit()
        val s = vm.uiState.value
        assertNotNull(s.nameError)
        assertNotNull(s.subjectError)
        assertNotNull(s.messageError)
    }

    @Test
    fun `poprawny formularz emituje zdarzenie wysłania maila`() = runTest {
        val vm = ContactViewModel(FakeAuthRepository())
        vm.onNameChange("Jan Kowalski")
        vm.onSubjectChange("Szczepienie Burka")
        vm.onMessageChange("Chciałbym umówić szczepienie na przyszły tydzień.")

        vm.submit()

        val event = vm.events.first() as ContactEvent.SendEmail
        assertEquals("Szczepienie Burka", event.subject)
        assertTrue(event.body.contains("Jan Kowalski"))
    }

    // --- Logowanie ---

    @Test
    fun `logowanie z błędnym emailem nie wywołuje repozytorium`() {
        val auth = FakeAuthRepository()
        val vm = AuthViewModel(auth)
        vm.onEmailChange("zly-email")
        vm.onPasswordChange("haslo123")

        vm.login()

        assertNotNull(vm.uiState.value.emailError)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `udane logowanie ustawia sukces`() {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.onEmailChange("jan@example.com")
        vm.onPasswordChange("haslo123")

        vm.login()

        assertTrue(vm.uiState.value.isSuccess)
    }

    @Test
    fun `błąd logowania pokazuje komunikat`() {
        val vm = AuthViewModel(FakeAuthRepository().apply { failWith = RuntimeException("Złe hasło") })
        vm.onEmailChange("jan@example.com")
        vm.onPasswordChange("haslo123")

        vm.login()

        assertFalse(vm.uiState.value.isSuccess)
        assertEquals("Złe hasło", vm.uiState.value.errorMessage)
    }
}
