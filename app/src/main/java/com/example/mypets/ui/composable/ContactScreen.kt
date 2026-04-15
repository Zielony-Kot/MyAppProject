package com.example.mypets.ui.composable

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat


/**
 * Ekran kontakt wyświetlający informacje o gabinecie weterynaryjnym.
 *
 * Funkcja realizuje następujące zadania:
 * - wyświetla mapę z lokalizacją kliniki przy użyciu Google Maps SDK.
 * - zarządza funkcją lokalizacji użytkownika na mapie, sprawdzając uprawnienia
 * - umożliwia wyświetlenie i edycję danych kontaktowych (numer telefonu, adres e-mail).
 * - udostępnia przyciski akcji wykorzystujące systemowe intencje:
 * - [Intent.ACTION_DIAL] do nawiązywania połączeń telefonicznych.
 * - [Intent.ACTION_SENDTO] do wysyłania wiadomości e-mail.
 * - [Intent.ACTION_VIEW] do otwierania lokalizacji w zewnętrznej aplikacji map.
 */


@Composable
fun ContactScreen() {
    val context = LocalContext.current

    val hasLocationPermission = remember(context) {
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    // mapa
    val clinicLocation = LatLng(52.2297, 21.0122) // Wwspolrzedne W-wa
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(clinicLocation, 15f)
    }
    // zmienna - obsługa przycisku "Moja lokalizacja"

    var phoneNumber by rememberSaveable { mutableStateOf("123 456 789") }
    var emailAddress by rememberSaveable { mutableStateOf("kontakt@vet.pl") }
    var isEditing by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // MAPa
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                // bieżąca lokalizacja i przycisk
                properties = MapProperties(
                    isMyLocationEnabled = hasLocationPermission,
                    ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = hasLocationPermission,
                    )
            ) {

                Marker(
                    state = rememberMarkerState(position = clinicLocation),
                    title = "Gabinet weterynaryjny",
                    snippet = "ul. Weterynaryjna 1, Warszawa"
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kontakt do Twojego weterynarza",
                style = MaterialTheme.typography.headlineMedium
            )

            IconButton(onClick = {
                if (isEditing) {
                    //edycja
                }
                isEditing = !isEditing
            }) {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (isEditing) {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Numer telefonu Twojego weterynarza") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
            )

            OutlinedTextField(
                value = emailAddress,
                onValueChange = { emailAddress = it },
                label = { Text("Email do Twojego weterynarza") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
            )
        } else {
            // dialer
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phoneNumber.replace(" ", "")}"))
                    launchSafeIntent(context, intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Phone, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Zadzwoń: $phoneNumber")
            }

            // mail
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$emailAddress"))
                    launchSafeIntent(context, intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Email, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Email: $emailAddress")
            }

            // otwieranie map Google
            TextButton(
                onClick = {
                    val gmmIntentUri = Uri.parse("geo:${clinicLocation.latitude},${clinicLocation.longitude}?q=Przychodnia+Weterynaryjna")
                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                    launchSafeIntent(context, mapIntent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Otwórz w Mapach Google")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = "Wskazówka: Użyj ikony edycji, jeśli Twój weterynarz zmienił dane kontaktowe.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}



/**
 * Funkcja próbuje otworzyć zewnętrzną aktywność na podstawie przekazanego [intent].
 * W przypadku braku aplikacji obsługującej dany typ akcji (np. brak klienta e-mail),
 * przechwytuje wyjątek i wyświetla komunikat typu [Toast] dla użytkownika.
 *
 * @param context Kontekst [Context] wymagany do uruchomienia aktywności.
 * @param intent Przygotowany obiekt [Intent] do wykonania akcji.
 */


fun launchSafeIntent(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Nie znaleziono aplikacji do tej akcji", Toast.LENGTH_SHORT).show()
    }
}