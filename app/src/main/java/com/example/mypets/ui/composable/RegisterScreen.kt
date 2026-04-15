package com.example.mypets.ui.composable

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mypets.ui.Screen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

/**
 * Ekran rejestracji nowego użytkownika w aplikacji.
 * * Funkcja realizuje następujące zadania:
 * 1. Gromadzenie danych: Obsługuje pola wprowadzania adresu email oraz hasła (z walidacją długości).
 * 2. Tworzenie konta do rejestracji nowego profilu.
 * 3. Obsługa błędów: Wyświetla komunikaty o błędach.
 * 4. Nawigacja: Po pomyślnym utworzeniu konta przenosi użytkownika do ekranu głównego [Screen.Home].
 * 5. Powrót: Umożliwia cofnięcie się do ekranu logowania.
 *
 * @param navController Kontroler nawigacji do przełączania między ekranem rejestracji a resztą aplikacji.
 */

@Composable
fun RegisterScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val auth = Firebase.auth

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Utwórz konto", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Hasło (min. 6 znaków)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorText.isNotEmpty()) {
            Text(text = errorText, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                navController.navigate(Screen.Home.route)
                            } else {
                                errorText = task.exception?.message ?: "Błąd rejestracji"
                            }
                        }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zarejestruj się")
        }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Masz już konto? Zaloguj się")
        }
    }
}