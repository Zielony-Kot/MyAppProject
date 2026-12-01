package com.example.mypets.ui.pets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mypets.data.PetPhotoEntity
import com.example.mypets.domain.Pet
import com.example.mypets.ui.AppViewModelProvider
import com.example.mypets.ui.common.ConfirmDialog
import com.example.mypets.ui.common.EmptyState
import com.example.mypets.ui.common.LoadingBox
import com.example.mypets.ui.common.SectionTitle
import com.example.mypets.util.DateFormats
import com.example.mypets.util.toLocalDateTime
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: () -> Unit,
    viewModel: PetDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var previewPhotoId by rememberSaveable { mutableStateOf<Long?>(null) }

    // Systemowy Photo Picker – nie wymaga uprawnień do całej galerii
    val pickPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(viewModel::addPhoto) }

    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onDeleted() }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    val pet = state.pet
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pet?.name ?: "Szczegóły") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                    }
                },
                actions = {
                    if (pet != null) {
                        IconButton(onClick = { onEdit(pet.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edytuj dane")
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Usuń zwierzę")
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
            if (state.isWorking) LinearProgressIndicator(Modifier.fillMaxWidth())
            when {
                state.isLoading -> LoadingBox()
                pet == null -> EmptyState(Icons.Default.Delete, "Nie znaleziono zwierzęcia.")
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) { PetInfoCard(pet) }

                    item(span = { GridItemSpan(maxLineSpan) }) { SectionTitle("Najbliższe zaplanowane") }
                    if (state.upcomingReminders.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Brak – dodasz je w zakładce Kalendarz.")
                        }
                    }
                    items(state.upcomingReminders, key = { "r${it.id}" }, span = { GridItemSpan(maxLineSpan) }) { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Event, contentDescription = null)
                            Text(
                                "${r.dateTimeMillis.toLocalDateTime().format(DateFormats.DATE_TIME)} – " +
                                    "${r.type.label}: ${r.title}",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SectionTitle("Album (${state.photos.size})", Modifier.weight(1f))
                            FilledTonalButton(onClick = {
                                pickPhoto.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                                Text("Dodaj zdjęcie", Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                    if (state.photos.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Album jest pusty.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    items(state.photos, key = { "p${it.id}" }) { photo ->
                        AsyncImage(
                            model = File(photo.filePath),
                            contentDescription = "Zdjęcie ${pet.name}, dotknij aby powiększyć",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { previewPhotoId = photo.id }
                        )
                    }
                }
            }
        }
    }

    if (confirmDelete && pet != null) {
        ConfirmDialog(
            title = "Usunąć ${pet.name}?",
            text = "Zostaną usunięte również przypomnienia i zdjęcia tego zwierzęcia. Tej operacji nie można cofnąć.",
            confirmLabel = "Usuń",
            onConfirm = {
                confirmDelete = false
                viewModel.deletePet()
            },
            onDismiss = { confirmDelete = false }
        )
    }

    state.photos.firstOrNull { it.id == previewPhotoId }?.let { photo ->
        PhotoPreviewDialog(
            photo = photo,
            onDelete = {
                previewPhotoId = null
                viewModel.deletePhoto(photo)
            },
            onDismiss = { previewPhotoId = null }
        )
    }
}

@Composable
private fun PetInfoCard(pet: Pet) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(pet.name, style = MaterialTheme.typography.headlineSmall)
            InfoRow("Gatunek", pet.species)
            if (pet.breed.isNotBlank()) InfoRow("Rasa", pet.breed)
            if (pet.birthDate.isNotBlank()) InfoRow("Data urodzenia", pet.birthDate)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text("$label: ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PhotoPreviewDialog(photo: PetPhotoEntity, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            AsyncImage(
                model = File(photo.filePath),
                contentDescription = "Powiększone zdjęcie",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Zamknij") } },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Usuń zdjęcie", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
