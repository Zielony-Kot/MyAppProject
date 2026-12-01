package com.example.mypets.util

import android.database.sqlite.SQLiteException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException

/** Zamienia wyjątek techniczny na zrozumiały komunikat dla użytkownika. */
fun Throwable.toUserMessage(): String = when (this) {
    is FirebaseNetworkException ->
        "Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie."
    is FirebaseAuthWeakPasswordException ->
        "Hasło jest zbyt słabe."
    is FirebaseAuthInvalidUserException ->
        "Nie znaleziono konta o podanym adresie e-mail."
    is FirebaseAuthInvalidCredentialsException ->
        "Nieprawidłowy e-mail lub hasło."
    is FirebaseAuthUserCollisionException ->
        "Konto z tym adresem e-mail już istnieje."
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Brak uprawnień do tych danych."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "Serwer jest niedostępny. Sprawdź połączenie z internetem."
        else -> "Błąd bazy danych (${code.name}). Spróbuj ponownie."
    }
    is SQLiteException -> "Błąd lokalnej bazy danych."
    is IOException -> "Błąd odczytu lub zapisu pliku."
    else -> message ?: "Wystąpił nieoczekiwany błąd."
}
