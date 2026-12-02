package com.example.mypets.domain.validation

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/**
 * Walidacja danych wejściowych. Każda funkcja zwraca komunikat błędu
 * albo `null`, gdy wartość jest poprawna.
 */
object Validators {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME_REGEX = Regex("^[\\p{L} '-]+$")

    val DATE_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)

    const val PASSWORD_MIN = 6
    const val PET_NAME_MAX = 30
    const val BREED_MAX = 40
    const val PERSON_NAME_MAX = 50
    const val SUBJECT_MAX = 100
    const val MESSAGE_MIN = 10
    const val MESSAGE_MAX = 1000
    const val REMINDER_TITLE_MAX = 60

    fun email(value: String): String? = when {
        value.isBlank() -> "Podaj adres e-mail"
        !EMAIL_REGEX.matches(value.trim()) -> "Niepoprawny format adresu e-mail"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Podaj hasło"
        value.length < PASSWORD_MIN -> "Hasło musi mieć co najmniej $PASSWORD_MIN znaków"
        value.none { it.isDigit() } -> "Hasło musi zawierać co najmniej jedną cyfrę"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isBlank() -> "Powtórz hasło"
        confirm != password -> "Hasła nie są takie same"
        else -> null
    }

    fun personName(value: String): String? = when {
        value.isBlank() -> "Podaj imię"
        value.trim().length > PERSON_NAME_MAX -> "Maksymalnie $PERSON_NAME_MAX znaków"
        !NAME_REGEX.matches(value.trim()) -> "Imię może zawierać tylko litery"
        else -> null
    }

    fun petName(value: String): String? = when {
        value.isBlank() -> "Imię zwierzęcia jest wymagane"
        value.trim().length > PET_NAME_MAX -> "Imię może mieć maksymalnie $PET_NAME_MAX znaków"
        !NAME_REGEX.matches(value.trim()) -> "Imię może zawierać tylko litery"
        else -> null
    }

    fun species(value: String): String? =
        if (value.isBlank()) "Wybierz gatunek" else null

    /** Rasa jest opcjonalna – sprawdzamy tylko długość. */
    fun breed(value: String): String? =
        if (value.trim().length > BREED_MAX) "Rasa może mieć maksymalnie $BREED_MAX znaków" else null

    /** Data urodzenia jest opcjonalna; jeśli podana – format DD.MM.RRRR i nie z przyszłości. */
    fun birthDate(value: String, today: LocalDate = LocalDate.now()): String? {
        if (value.isBlank()) return null
        val date = try {
            LocalDate.parse(value.trim(), DATE_FORMAT)
        } catch (e: DateTimeParseException) {
            return "Podaj datę w formacie DD.MM.RRRR"
        }
        return when {
            date.isAfter(today) -> "Data urodzenia nie może być z przyszłości"
            date.isBefore(today.minusYears(60)) -> "Podaj realną datę urodzenia"
            else -> null
        }
    }

    fun subject(value: String): String? = when {
        value.isBlank() -> "Podaj temat wiadomości"
        value.trim().length > SUBJECT_MAX -> "Temat może mieć maksymalnie $SUBJECT_MAX znaków"
        else -> null
    }

    fun message(value: String): String? = when {
        value.isBlank() -> "Wpisz treść wiadomości"
        value.trim().length < MESSAGE_MIN -> "Wiadomość musi mieć co najmniej $MESSAGE_MIN znaków"
        value.trim().length > MESSAGE_MAX -> "Wiadomość może mieć maksymalnie $MESSAGE_MAX znaków"
        else -> null
    }

    fun reminderTitle(value: String): String? = when {
        value.isBlank() -> "Podaj tytuł przypomnienia"
        value.trim().length > REMINDER_TITLE_MAX -> "Maksymalnie $REMINDER_TITLE_MAX znaków"
        else -> null
    }

    fun reminderDateTime(dateTimeMillis: Long, nowMillis: Long): String? =
        if (dateTimeMillis <= nowMillis) "Termin musi być w przyszłości" else null
}
