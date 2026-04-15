package com.example.mypets.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mypets.ui.Screen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

/**
 * Ekran logowania użytkownika do aplikacji przy użyciu Firebase Authentication.
 * * Funkcja odpowiada za:
 * 1. Zarządzanie stanem formularza (email i hasło).
 * 2. Uwierzytelnianie użytkownika (metodą [signInWithEmailAndPassword]).
 * 3. Obsługę błędów logowania (np. błędne hasło) i wyświetlanie ich użytkownikowi w formie tekstu [errorText].
 * 4. Nawigację: Po pomyślnym zalogowaniu przenosi użytkownika do ekranu głównego.
 *
 * @param navController Kontroler nawigacji służący do przełączania między ekranem logowania,
 * rejestracji oraz pulpitem głównym.
 */

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val auth = Firebase.auth

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Witaj!", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Hasło") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorText.isNotEmpty()) {
                Text(
                    text = errorText,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty()) {
                        auth.signInWithEmailAndPassword(email.trim(), password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                } else {
                                    errorText = task.exception?.message ?: "Błąd logowania"
                                }
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = email.isNotEmpty() && password.length >= 6
            ) {
                Text("Zaloguj")
            }

            TextButton(onClick = { navController.navigate(Screen.Register.route) }) {
                Text("Nie masz konta? Zarejestruj się")
            }
        }
    }
}