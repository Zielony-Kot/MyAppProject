package com.example.mypets.ui.composable

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage



/**
 * Ekran ustawień aplikacji umożliwiający konfigurację preferencji powiadomień oraz zarządzanie galerią.
 *
 * Główne funkcjonalności:
 * - wybór zdjęć
 * - dostęp do multimediów
 * - podgląd obrazu
 * - preferencje użytkownika - zarządzanie stanem powiadomień lokalnych
 */

@Composable
fun SettingsScreen() {
    val context = LocalContext.current

    //zdjęcia
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            // po wybraniu zdjęcia...
            selectedImageUri = uri
        }
    )

    //powiadomienia
    val sharedPreferences = remember {
        context.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
    }
    var isNotificationsEnabled by remember {
        mutableStateOf(sharedPreferences.getBoolean("notifications_enabled", true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ustawienia i galeria",
            style = MaterialTheme.typography.headlineMedium
        )

        // wyświetlania zdjęcia (jesli istnieje)
        if (selectedImageUri != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Wybrane zdjęcie",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f) // proporcje stałe 16:9
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop // przycinanie
                )
            }
        } else {
            // bez zdjęcia, gdy nie ma go
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Brak zdjęcia. Dodaj nowe.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider()

        // dodanie zdjecia
        ListItem(
            headlineContent = { Text("Dodaj zdjęcie") },
            supportingContent = { Text("Wybierz zdjęcie lub skan z galerii") },
            leadingContent = {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            modifier = Modifier
                .clickable {
                    // wywolanie systemowych obrazow
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .padding(vertical = 8.dp)
        )

        HorizontalDivider()

        //powiadomienia /popupy
        ListItem(
            headlineContent = { Text("Powiadomienia") },
            supportingContent = { Text("Przypomnienia") },
            leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) },
            trailingContent = {
                Switch(
                    checked = isNotificationsEnabled,
                    onCheckedChange = { newValue ->
                        isNotificationsEnabled = newValue
                        sharedPreferences.edit()
                            .putBoolean("notifications_enabled", newValue)
                            .apply()
                    }
                )
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Wersja 1.0.0",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

