package com.example.mypets.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mypets.config.ClinicConfig
import com.example.mypets.util.ClinicIntents
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.launch

/**
 * Mapa z lokalizacją przychodni i przyciskiem nawigacji.
 * Ekran nie potrzebuje ViewModelu – nie ma własnych danych (stałe z ClinicConfig).
 * O lokalizację pytamy dopiero tutaj, w kontekście, a nie przy starcie aplikacji.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicMapScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val clinic = remember { LatLng(ClinicConfig.LATITUDE, ClinicConfig.LONGITUDE) }

    fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    var locationGranted by remember { mutableStateOf(hasLocationPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        locationGranted = result.values.any { it }
        if (!locationGranted) {
            scope.launch { snackbar.showSnackbar("Bez zgody na lokalizację mapa nie pokaże Twojej pozycji.") }
        }
    }

    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(clinic, 15f)
    }
    val markerState = rememberUpdatedMarkerState(position = clinic)

    fun showError(text: String) = scope.launch { snackbar.showSnackbar(text) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa przychodni") },
                actions = {
                    if (!locationGranted) {
                        IconButton(onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Pokaż moją lokalizację")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .semantics { contentDescription = "Mapa z lokalizacją przychodni ${ClinicConfig.NAME}" }
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraState,
                    properties = MapProperties(isMyLocationEnabled = locationGranted),
                    uiSettings = MapUiSettings(zoomControlsEnabled = true, myLocationButtonEnabled = locationGranted)
                ) {
                    Marker(state = markerState, title = ClinicConfig.NAME, snippet = ClinicConfig.ADDRESS)
                }
            }
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(ClinicConfig.NAME, style = MaterialTheme.typography.titleMedium)
                    Text(ClinicConfig.ADDRESS, style = MaterialTheme.typography.bodyMedium)
                    Text(ClinicConfig.OPENING_HOURS, style = MaterialTheme.typography.bodySmall)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!ClinicIntents.navigateToClinic(context)) {
                                    showError("Brak aplikacji do nawigacji")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null)
                            Text("Nawiguj", Modifier.padding(start = 8.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                if (!ClinicIntents.dialClinic(context)) showError("Brak aplikacji telefonu")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Text("Zadzwoń", Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        }
    }
}
