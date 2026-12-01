package com.example.mypets.ui.pets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mypets.data.ReminderEntity
import com.example.mypets.domain.Pet
import com.example.mypets.ui.AppViewModelProvider
import com.example.mypets.ui.common.EmptyState
import com.example.mypets.ui.common.ErrorState
import com.example.mypets.ui.common.LoadingBox
import com.example.mypets.util.DateFormats
import com.example.mypets.util.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddPet: () -> Unit,
    onPetClick: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    viewModel: PetListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Moje zwierzęta") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPet,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Dodaj zwierzę") }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            val error = state.errorMessage
            when {
                state.isLoading -> LoadingBox()
                error != null && state.pets.isEmpty() -> ErrorState(error, onRetry = viewModel::retry)
                state.pets.isEmpty() -> EmptyState(
                    Icons.Default.Pets,
                    "Nie masz jeszcze żadnych zwierząt.\nDodaj pierwszego pupila przyciskiem poniżej."
                )
                else -> LazyVerticalGrid(
                    // Adaptacyjna siatka: 1 kolumna na telefonie, 2–3 na tablecie/poziomo
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.todayReminders.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TodayBanner(state.todayReminders.size, onOpenCalendar)
                        }
                    }
                    items(state.pets, key = { it.id }) { pet ->
                        PetCard(pet, onClick = { onPetClick(pet.id) })
                    }
                }
            }
        }
    }

    if (state.showTodayPopup) {
        TodayRemindersDialog(
            reminders = state.todayReminders,
            onDismiss = viewModel::dismissTodayPopup,
            onOpenCalendar = {
                viewModel.dismissTodayPopup()
                onOpenCalendar()
            }
        )
    }
}

@Composable
private fun PetCard(pet: Pet, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(pet.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(pet.species, pet.breed).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Szczegóły")
        }
    }
}

@Composable
private fun TodayBanner(count: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null)
            Text(
                "Zaplanowane na dziś: $count. Dotknij, aby otworzyć kalendarz.",
                modifier = Modifier.padding(start = 12.dp),
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

/** Wyskakujące okienko z dzisiejszymi przypomnieniami (wymaganie: "popup"). */
@Composable
private fun TodayRemindersDialog(
    reminders: List<ReminderEntity>,
    onDismiss: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
        title = { Text("Na dziś zaplanowano") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                reminders.take(5).forEach { r ->
                    Text(
                        "• ${r.dateTimeMillis.toLocalDateTime().format(DateFormats.TIME)} – " +
                            "${r.type.label}: ${r.title} (${r.petName})"
                    )
                }
                if (reminders.size > 5) Text("…i ${reminders.size - 5} więcej")
            }
        },
        confirmButton = { TextButton(onClick = onOpenCalendar) { Text("Otwórz kalendarz") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Zamknij") } }
    )
}
