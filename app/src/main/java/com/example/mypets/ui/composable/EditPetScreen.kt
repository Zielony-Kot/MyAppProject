package com.example.mypets.ui.composable

import android.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.Icons
import com.example.mypets.data.AppDatabase
import com.example.mypets.data.PetNote
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import android.content.Context
import com.google.firebase.auth.FirebaseAuth

/**
 * Ekran edycji danych zwierzęcia oraz zarządzania jego lokalnymi notatkami.
 *
 * Funkcja pobiera dane z Firebase na podstawie [petId] i umożliwia ich aktualizację.
 * @param navController Kontroler nawigacji służący do powrotu na poprzedni ekran.
 * @param petId Unikalne ID zwierzęcia, którego dane edytujemy.
 * @param initialName Początkowe imię przekazane z listy.
 * @param initialSpecies Początkowy gatunek przekazany z listy.
 * @param initialBreed Początkowa rasa przekazana z listy.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPetScreen(
    navController: NavController,
    petId: String,
    initialName: String,
    initialSpecies: String,
    initialBreed: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    // Room
    val roomDb = remember { AppDatabase.getDatabase(context) }
    val noteDao = roomDb.petNoteDao()
    val notes by noteDao.getNotesForPet(petId, userId).collectAsState(initial = emptyList())

    // Firebase
    var name by remember { mutableStateOf(initialName) }
    var species by remember { mutableStateOf(initialSpecies) }
    var breed by remember { mutableStateOf(initialBreed) }
    var isLoading by remember { mutableStateOf(true) }

    // nowa notatka
    var newNoteContent by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val database = FirebaseDatabase.getInstance("https://myappproject-bedb4-default-rtdb.europe-west1.firebasedatabase.app")
        val myRef = database.getReference("zwierzak").child(petId)

        // aplikacja ma "słuchać" zmian  wprzeglądarce
        myRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                name = snapshot.child("imie").value?.toString() ?: ""
                species = snapshot.child("gatunek").value?.toString() ?: ""
                breed = snapshot.child("rasa").value?.toString() ?: ""

                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edytuj, notatki") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Wróć")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. formularz Firebase
                item {
                    Text("Dane zwierzaka(Cloud)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Imię") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = species,
                        onValueChange = { species = it },
                        label = { Text("Gatunek") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = { Text("Rasa") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Button(
                        onClick = {
                            val database = FirebaseDatabase.getInstance("https://myappproject-bedb4-default-rtdb.europe-west1.firebasedatabase.app")
                            val myRef = database.getReference("zwierzak").child(petId)

                            val updatedData = mapOf(
                                "imie" to name,
                                "gatunek" to species,
                                "rasa" to breed
                            )

                            myRef.updateChildren(updatedData).addOnSuccessListener {
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = name.isNotEmpty()
                    ) {
                        Text("Zapisz zmiany")
                    }
                }

                item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }

                // 2. dodawanie notatki (Room)
                item {
                    Text("Notatki (Room)", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newNoteContent,
                            onValueChange = { newNoteContent = it },
                            label = { Text("Nowa notatka") },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            if (newNoteContent.isNotBlank()) {
                                val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                                val currentDate = sdf.format(Date())
                                scope.launch(Dispatchers.IO) {
                                    noteDao.insertNote(
                                        PetNote(
                                            petId = petId,
                                            content = newNoteContent,
                                            date = currentDate,
                                            ownerId = userId
                                        )
                                    )
                                    sendNoteNotification(context, name, newNoteContent)
                                    newNoteContent = ""
                                }
                            }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Dodaj")
                        }
                    }
                }

                // 3. notatki z Room
                items(notes) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = note.date, style = MaterialTheme.typography.labelSmall)
                                Text(text = note.content, style = MaterialTheme.typography.bodyLarge)
                            }
                            IconButton(onClick = {
                                scope.launch(Dispatchers.IO) {
                                    noteDao.deleteNote(note)
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Usuń")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Wysyła systemowe powiadomienie o nowej notatce.
 * Funkcja najpierw sprawdza preferencje uzytkownika oraz stan przełącznika w [SharedPreferences].
 * Jeśli powiadomienia są wyłączone, proces jest przerywany. W przeciwnym razie tworzone jest powiadomienie
 * przypisane do kanału "PET_NOTES_CHANNEL".
 *
 * @param context Kontekst wymagany do dostępu do usług systemowych i ustawień.
 * @param petName Imię zwierzęcia, które pojawi się w tytule powiadomienia.
 * @param noteText Treść notatki wewnątrz powiadomienia.
 */

fun sendNoteNotification(context: Context, petName: String, noteText: String) {
    //sprawdzić preferencje usera
    val sharedPreferences = context.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
    val isEnabled = sharedPreferences.getBoolean("notifications_enabled", true)
    //jesli wlaczone - nic nie pokazuje
    if (!isEnabled) return
    //jesli wlaczone
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val builder = NotificationCompat.Builder(context, "PET_NOTES_CHANNEL")
        .setSmallIcon(R.drawable.ic_dialog_info)
        .setContentTitle("Nowa notatka: $petName")
        .setContentText(noteText)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
}

