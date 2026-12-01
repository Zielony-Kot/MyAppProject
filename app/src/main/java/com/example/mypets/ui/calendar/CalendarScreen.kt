package com.example.mypets.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mypets.data.ReminderEntity
import com.example.mypets.domain.ReminderType
import com.example.mypets.ui.AppViewModelProvider
import com.example.mypets.ui.common.SectionTitle
import com.example.mypets.util.DateFormats
import com.example.mypets.util.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Kalendarz") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openNewReminder,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Przypomnienie") }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Układ responsywny: na szerokim ekranie (tablet, poziomo) kalendarz i lista obok siebie
            if (maxWidth >= 720.dp) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    LazyColumn(Modifier.weight(1f)) {
                        item { CalendarSection(state, viewModel) }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dayReminders(state, viewModel)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { CalendarSection(state, viewModel) }
                    dayReminders(state, viewModel)
                }
            }
        }
    }

    state.form?.let { form ->
        ReminderDialog(
            form = form,
            pets = state.pets,
            onPetSelected = viewModel::onPetSelected,
            onTypeSelected = viewModel::onTypeSelected,
            onTitleChange = viewModel::onTitleChange,
            onNoteChange = viewModel::onNoteChange,
            onDateChange = viewModel::onDateChange,
            onTimeChange = viewModel::onTimeChange,
            onSave = viewModel::saveReminder,
            onDismiss = viewModel::dismissForm
        )
    }
}

@Composable
private fun CalendarSection(state: CalendarUiState, viewModel: CalendarViewModel) {
    MonthCalendar(
        month = state.month,
        selectedDate = state.selectedDate,
        daysWithReminders = state.daysWithReminders,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onDateSelected = viewModel::selectDate,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
    )
}

private fun LazyListScope.dayReminders(state: CalendarUiState, viewModel: CalendarViewModel) {
    item { SectionTitle(state.selectedDate.format(DateFormats.DATE)) }
    if (state.remindersForDay.isEmpty()) {
        item { Text("Brak zaplanowanych działań w tym dniu.") }
    }
    items(state.remindersForDay, key = { it.id }) { r ->
        ReminderCard(
            reminder = r,
            onClick = { viewModel.editReminder(r) },
            onToggleDone = { viewModel.toggleDone(r) },
            onDelete = { viewModel.deleteReminder(r) }
        )
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderEntity,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = reminder.isDone, onCheckedChange = { onToggleDone() })
            Icon(reminder.type.icon(), contentDescription = reminder.type.label, tint = MaterialTheme.colorScheme.primary)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (reminder.isDone) TextDecoration.LineThrough else null
                )
                Text(
                    "${reminder.dateTimeMillis.toLocalDateTime().format(DateFormats.TIME)} • ${reminder.petName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (reminder.note.isNotBlank()) {
                    Text(reminder.note, style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Usuń przypomnienie")
            }
        }
    }
}

fun ReminderType.icon(): ImageVector = when (this) {
    ReminderType.VACCINATION -> Icons.Default.Vaccines
    ReminderType.CHECKUP -> Icons.Default.MedicalServices
    ReminderType.FOOD -> Icons.Default.ShoppingCart
    ReminderType.MEDICINE -> Icons.Default.Medication
    ReminderType.OTHER -> Icons.Default.Event
}
