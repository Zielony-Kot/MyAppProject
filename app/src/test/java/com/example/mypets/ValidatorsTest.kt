package com.example.mypets

import com.example.mypets.domain.validation.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ValidatorsTest {

    private val today = LocalDate.of(2026, 11, 30)

    @Test
    fun `poprawny email przechodzi walidację`() {
        assertNull(Validators.email("jan.kowalski@example.pl"))
        assertNull(Validators.email("  ania@vet.com  "))
    }

    @Test
    fun `pusty lub błędny email zwraca błąd`() {
        assertEquals("Podaj adres e-mail", Validators.email(""))
        assertNotNull(Validators.email("jan@"))
        assertNotNull(Validators.email("jan.example.pl"))
        assertNotNull(Validators.email("jan@example"))
    }

    @Test
    fun `hasło musi mieć minimum 6 znaków i cyfrę`() {
        assertNotNull(Validators.password("abc1"))
        assertNotNull(Validators.password("abcdefgh"))
        assertNull(Validators.password("kotek123"))
    }

    @Test
    fun `hasła muszą być takie same`() {
        assertNull(Validators.confirmPassword("kotek123", "kotek123"))
        assertEquals("Hasła nie są takie same", Validators.confirmPassword("kotek123", "kotek124"))
    }

    @Test
    fun `imię zwierzęcia jest wymagane i składa się z liter`() {
        assertNotNull(Validators.petName(""))
        assertNotNull(Validators.petName("   "))
        assertNotNull(Validators.petName("Burek123"))
        assertNotNull(Validators.petName("a".repeat(31)))
        assertNull(Validators.petName("Burek"))
        assertNull(Validators.petName("Pan Mruczek"))
        assertNull(Validators.petName("Żółwik"))
    }

    @Test
    fun `gatunek jest wymagany`() {
        assertNotNull(Validators.species(""))
        assertNull(Validators.species("Pies"))
    }

    @Test
    fun `rasa jest opcjonalna ale ograniczona długością`() {
        assertNull(Validators.breed(""))
        assertNull(Validators.breed("Labrador"))
        assertNotNull(Validators.breed("x".repeat(41)))
    }

    @Test
    fun `data urodzenia - format, przyszłość i daty nieistniejące`() {
        assertNull(Validators.birthDate("", today))
        assertNull(Validators.birthDate("15.03.2021", today))
        assertNotNull(Validators.birthDate("2021-03-15", today))
        assertNotNull(Validators.birthDate("31.02.2021", today)) // nie ma 31 lutego
        assertNotNull(Validators.birthDate("01.12.2026", today)) // jutro
        assertNotNull(Validators.birthDate("01.01.1900", today))
    }

    @Test
    fun `wiadomość kontaktowa ma minimalną długość`() {
        assertNotNull(Validators.message(""))
        assertNotNull(Validators.message("Krótka"))
        assertNull(Validators.message("Chciałbym umówić wizytę"))
    }

    @Test
    fun `termin przypomnienia musi być w przyszłości`() {
        assertNotNull(Validators.reminderDateTime(dateTimeMillis = 1_000, nowMillis = 2_000))
        assertNotNull(Validators.reminderDateTime(dateTimeMillis = 2_000, nowMillis = 2_000))
        assertNull(Validators.reminderDateTime(dateTimeMillis = 3_000, nowMillis = 2_000))
    }
}
