package com.example.mypets.ui.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.navigation.NavController
import com.google.firebase.Firebase
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase



/**
 * Ekran dodawania nowego zwierzęcia:
 * Funkcja umożliwiająca użytkownikowi dodanie nowego zwierzęcia do bazy danych.
 * Pobieranie imienia, gatunku oraz rasy od użytkownika.
 * Pobieranie userID zalogowanego użytkownika.
 * Tworzenie nowego rekordu zawierającego klucz.
 *
 * @param navController Kontroler nawigacji służący do powrotu do poprzedniego ekranu.
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Dodaj swojego pupila") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Imię") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = species,
                onValueChange = { species = it },
                label = { Text("Gatunek (np. Pies, Kot)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Rasa") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val user = Firebase.auth.currentUser
                    val database = FirebaseDatabase.getInstance("https://myappproject-bedb4-default-rtdb.europe-west1.firebasedatabase.app")
                    val myRef = database.getReference("zwierzak").push()

                    if (user != null) {
                        val petData = mapOf(
                            "imie" to name,
                            "gatunek" to species,
                            "rasa" to breed,
                            "ownerId" to user.uid
                        )

                        myRef.setValue(petData).addOnSuccessListener {
                            navController.popBackStack()
                        }
                    }

                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotEmpty()
            ) {
                Text("Zapisz")
            }
        }
    }
}