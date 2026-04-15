package com.example.mypets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mypets.ui.theme.MyAppProjectTheme
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import android.content.Context
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mypets.ui.composable.AddPetScreen
import com.example.mypets.ui.composable.EditPetScreen
import com.example.mypets.ui.composable.HomeScreen
import com.example.mypets.ui.composable.LoginScreen
import com.example.mypets.ui.composable.RegisterScreen
import com.example.mypets.ui.Screen
import com.example.mypets.ui.composable.ContactScreen
import com.example.mypets.ui.composable.SettingsScreen

/**
 * Główny punkt wejściowy aplikacji.
 * Klasa integruje system powiadomień Androida z interfejsem Jetpack Compose.
 * Odpowiada za sprawdzanie uprawnień systemowych [POST_NOTIFICATIONS],
 * Inicjalizuje Splash Screen
 * Definiuje główny graf nawigacji [NavHost].
 *  */

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val notificationsGranted = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissions[android.Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else true

        if (fineLocationGranted || coarseLocationGranted) {
            // lokalizacja przyznana
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // prośba o uprawnienia
        val permissionsToRequest = mutableListOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())

        //kanał powiadmień
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channelId = "PET_NOTES_CHANNEL"
            val name = "Notatki"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance)

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }


        setContent {
            MyAppProjectTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // menu boczne
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            Text("Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
                            HorizontalDivider()
                            NavigationDrawerItem(
                                label = { Text("Strona główna") },
                                selected = false,
                                onClick = {
                                    navController.navigate(Screen.Home.route)
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) }
                            )
                        }
                    }
                ) {
                    // szkielet z dolnym paskiem
                    Scaffold(
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                    label = { Text("Home") },
                                    selected = false,
                                    onClick = { navController.navigate(Screen.Home.route) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    label = { Text("Ustawienia") },
                                    selected = false,
                                    onClick = { navController.navigate("settings") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Email, contentDescription = null) },
                                    label = { Text("Kontakt") },
                                    selected = false,
                                    onClick = { navController.navigate("contact") }
                                )
                            }
                        }
                    ) { paddingValues ->
                        // NavHost dla całej aplikacji
                        Box(modifier = Modifier.padding(paddingValues)) {
                            // pobranie aktualnego usera
                            val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                            val currentUser = auth.currentUser

                            // start
                            val startRoute = if (currentUser != null) Screen.Home.route else Screen.Login.route
                            NavHost(
                                navController = navController,
                                startDestination = startRoute
                            ) {
                                // ekran logowania
                                composable(Screen.Login.route) {
                                    LoginScreen(navController)
                                }

                                // ekran rejestracji
                                composable(Screen.Register.route) {
                                    RegisterScreen(navController)
                                }

                                // ekran glowny
                                composable(Screen.Home.route) {
                                    HomeScreen(navController)
                                }

                                //ekran dodawania zwierzka
                                composable(Screen.AddPet.route) {
                                    AddPetScreen(navController)
                                }

                                // edycja danych zwierzaka
                                composable(
                                    route = "edit_screen/{id}/{name}/{species}/{breed}",
                                    arguments = listOf(
                                        navArgument("id") { type = NavType.StringType },
                                        navArgument("name") { type = NavType.StringType },
                                        navArgument("species") { type = NavType.StringType },
                                        navArgument("breed") { type = NavType.StringType }
                                    )
                                ) { backStackEntry ->
                                    val id = backStackEntry.arguments?.getString("id") ?: ""
                                    val name = backStackEntry.arguments?.getString("name") ?: ""
                                    val species = backStackEntry.arguments?.getString("species") ?: ""
                                    val breed = backStackEntry.arguments?.getString("breed") ?: ""

                                    EditPetScreen(navController, id, name, species, breed)
                                }

                                // ekran settings
                                composable("settings") { SettingsScreen() }
                                //ekran contact
                                composable("contact") { ContactScreen() }
                            }
                        }
                    }
                }
            }
        }
    }
}



/**
 * Funkcja sendNotification wysyła standardowe powiadomienie systemowe.
 * Tworzy kanał powiadomień.
 *
 * @param context Kontekst niezbędny do uzyskania dostępu do [NotificationManager].
 * @param title Tytuł wyświetlany w powiadomieniu.
 * @param message Treść powiadomienia.
 */

fun sendNotification(context: Context, title: String, message: String) {
    val channelId = "notifications"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Przypomnienia",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Kanał powiadomień"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
}

