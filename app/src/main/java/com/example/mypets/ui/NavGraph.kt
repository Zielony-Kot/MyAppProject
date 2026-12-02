package com.example.mypets.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.ui.auth.LoginScreen
import com.example.mypets.ui.auth.RegisterScreen
import com.example.mypets.ui.calendar.CalendarScreen
import com.example.mypets.ui.contact.ContactScreen
import com.example.mypets.ui.map.ClinicMapScreen
import com.example.mypets.ui.pets.HomeScreen
import com.example.mypets.ui.pets.PetDetailScreen
import com.example.mypets.ui.pets.PetFormScreen
import com.example.mypets.ui.settings.SettingsScreen

const val ARG_PET_ID = "petId"

/** Wszystkie trasy nawigacji w jednym miejscu. */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Calendar : Screen("calendar")
    data object ClinicMap : Screen("map")
    data object Contact : Screen("contact")
    data object Settings : Screen("settings")

    /** Dodawanie (bez argumentu) i edycja (z petId) – jeden formularz. */
    data object PetForm : Screen("pet_form?$ARG_PET_ID={$ARG_PET_ID}") {
        fun createRoute(petId: String? = null) =
            if (petId == null) "pet_form" else "pet_form?$ARG_PET_ID=$petId"
    }

    data object PetDetail : Screen("pet/{$ARG_PET_ID}") {
        fun createRoute(petId: String) = "pet/$petId"
    }
}

private data class BottomItem(val screen: Screen, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Screen.Home, "Zwierzęta", Icons.Default.Pets),
    BottomItem(Screen.Calendar, "Kalendarz", Icons.Default.CalendarMonth),
    BottomItem(Screen.ClinicMap, "Mapa", Icons.Default.Map),
    BottomItem(Screen.Contact, "Kontakt", Icons.Default.Email),
    BottomItem(Screen.Settings, "Ustawienia", Icons.Default.Settings)
)

/** Główny szkielet: dolny pasek nawigacji + NavHost. */
@Composable
fun MyPetsRoot(
    authRepository: AuthRepository,
    openCalendar: Boolean,
    navController: NavHostController = rememberNavController()
) {
    // Ustalane raz – nie przy każdej rekompozycji
    val startDestination = remember {
        if (authRepository.currentUserId != null) Screen.Home.route else Screen.Login.route
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = bottomItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
    }

    // Kliknięcie w powiadomienie otwiera kalendarz
    LaunchedEffect(openCalendar) {
        if (openCalendar && authRepository.currentUserId != null) {
            navController.navigateToTab(Screen.Calendar.route)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTab(item.screen.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoggedIn = { navController.navigateHomeClearingAuth() },
                    onRegisterClick = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegistered = { navController.navigateHomeClearingAuth() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onAddPet = { navController.navigate(Screen.PetForm.createRoute()) },
                    onPetClick = { id -> navController.navigate(Screen.PetDetail.createRoute(id)) },
                    onOpenCalendar = { navController.navigateToTab(Screen.Calendar.route) }
                )
            }
            composable(
                route = Screen.PetForm.route,
                arguments = listOf(navArgument(ARG_PET_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) {
                PetFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.PetDetail.route,
                arguments = listOf(navArgument(ARG_PET_ID) { type = NavType.StringType })
            ) {
                PetDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Screen.PetForm.createRoute(id)) },
                    onDeleted = { navController.popBackStack() }
                )
            }
            composable(Screen.Calendar.route) { CalendarScreen() }
            composable(Screen.ClinicMap.route) { ClinicMapScreen() }
            composable(Screen.Contact.route) { ContactScreen() }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

/** Przełączanie zakładek bez mnożenia ekranów na stosie i z zachowaniem ich stanu. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Po zalogowaniu usuwamy ekrany logowania ze stosu – "wstecz" nie wraca do logowania. */
private fun NavHostController.navigateHomeClearingAuth() {
    navigate(Screen.Home.route) {
        popUpTo(graph.id) { inclusive = true }
    }
}
