package com.example.mypets

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mypets.data.repository.AppSettings
import com.example.mypets.data.repository.ThemeMode
import com.example.mypets.notifications.NotificationHelper
import com.example.mypets.ui.MyPetsRoot
import com.example.mypets.ui.theme.MyAppProjectTheme

/**
 * Główny punkt wejściowy aplikacji.
 * Tylko: splash screen, prośba o uprawnienie do powiadomień, motyw i nawigacja.
 * Logika jest w ViewModelach, dostęp do danych w repozytoriach (MVVM).
 */
class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* brak akcji */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.canPostNotifications(this)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val container = (application as MyPetsApplication).container
        val openCalendar = intent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_CALENDAR, false) == true

        setContent {
            val settings by container.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            MyAppProjectTheme(darkTheme = darkTheme) {
                MyPetsRoot(
                    authRepository = container.authRepository,
                    openCalendar = openCalendar
                )
            }
        }
    }
}
