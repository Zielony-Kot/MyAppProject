package com.example.mypets.ui

/**
 * Klasa reprezentująca strukturę nawigacyjną aplikacji.
 * Wykorzystuje [sealed class] do zdefiniowania wszystkich dostępnych ekranów w sposób bezpieczny typologicznie.
 * * @property route Unikalny ciąg znaków identyfikujący dany ekran w systemie nawigacji Compose.
 */

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AddPet : Screen("add_pet")
}