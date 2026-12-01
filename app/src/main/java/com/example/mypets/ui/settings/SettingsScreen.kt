package com.example.mypets.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mypets.data.repository.ThemeMode
import com.example.mypets.ui.AppViewModelProvider
import com.example.mypets.ui.common.ConfirmDialog
import com.example.mypets.ui.common.SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Ustawienia") }) }) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SectionTitle("Wygląd")
                Column(Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.themeMode == mode, onClick = null)
                            Text(mode.label, Modifier.padding(start = 16.dp))
                        }
                    }
                }
                HorizontalDivider()

                SectionTitle("Powiadomienia")
                SwitchRow(
                    title = "Przypomnienia o terminach",
                    subtitle = "Powiadomienie w chwili zaplanowanego działania",
                    checked = settings.remindersEnabled,
                    onCheckedChange = viewModel::setRemindersEnabled
                )
                SwitchRow(
                    title = "Okienko „Na dziś” po otwarciu",
                    subtitle = "Pokazuj listę dzisiejszych działań na ekranie głównym",
                    checked = settings.showTodayPopup,
                    onCheckedChange = viewModel::setShowTodayPopup
                )
                HorizontalDivider()

                SectionTitle("Konto")
                Text("Zalogowano jako: ${viewModel.userEmail}", style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = { confirmLogout = true },
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Text("Wyloguj się", Modifier.padding(start = 8.dp))
                }
                HorizontalDivider()

                SectionTitle("O aplikacji")
                Text("MyPets 1.0 – aplikacja dla opiekunów zwierząt", style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Wylogować się?",
            text = "Przypomnienia nie będą wyświetlane, dopóki nie zalogujesz się ponownie.",
            confirmLabel = "Wyloguj",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
                onLoggedOut()
            },
            onDismiss = { confirmLogout = false }
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // Cały wiersz jest przełącznikiem – większy obszar dotyku (dostępność)
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Switch)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
