package com.example.mypets.ui.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mypets.domain.Pet
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

/**
 * Główny ekran aplikacji wyświetlający listę zwierząt zalogowanego użytkownika.
 * Funkcja odpowiada za następujące operacje:
 * 1. Synchronizację z Firebase: Pobiera listę zwierząt przypisanych do bazy.
 * 2. Przechowuje listę obiektów [Pet] oraz stany kontrolujące wyświetlanie
 *   okna dialogowego usuwania ([showDeleteDialog], [petToDelete]).
 * 3. Menu boczne (Drawer): Umożliwia dostęp do profilu i wylogowania.
 * 4. Usuwanie rekordów: Zarządza oknem potwierdzenia [AlertDialog] i usuwa dane.
 * 5. Nawigację: Kieruje do ekranów dodawania [AddPetScreen] oraz edycji [EditPetScreen].
 *
 * @param navController Kontroler nawigacji służący do przełączania się między ekranami aplikacji.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val auth = Firebase.auth
    val userId = auth.currentUser?.uid

    var pets by remember { mutableStateOf(listOf<Pet>()) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var petToDelete by remember { mutableStateOf<Pet?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect((userId)) {
        if (userId == null) return@LaunchedEffect

        val database = FirebaseDatabase.getInstance("https://myappproject-bedb4-default-rtdb.europe-west1.firebasedatabase.app")
        val myRef = database.getReference("zwierzak")

        val query = myRef.orderByChild("ownerId").equalTo(userId)

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val petsList = mutableListOf<Pet>()
                if (snapshot.exists()) {
                    for (postSnapshot in snapshot.children) {
                        val name = postSnapshot.child("imie").value?.toString() ?: "Nieznany"
                        val species = postSnapshot.child("gatunek").value?.toString() ?: "Nieznany"
                        val breed = postSnapshot.child("rasa").value?.toString() ?: "Nieznany"
                        val ownerId = postSnapshot.child("ownerId").value?.toString() ?: ""
                        val firebaseKey = postSnapshot.key ?: ""

                        val cloudPet = Pet(
                            id = firebaseKey,
                            ownerId = ownerId,
                            name = name,
                            species = species,
                            breed = breed
                        )
                        petsList.add(cloudPet)
                    }
                }
                pets = petsList
            }
            override fun onCancelled(error: DatabaseError) {
                // Obsługa błędu
            }
        })
    }

    // okno dialogowe potwierdzenia
    if (showDeleteDialog && petToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = { Text("Potwierdź usunięcie") },
            text = { Text("Czy na pewno chcesz usunąć zwierzaka o imieniu ${petToDelete?.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    val currentPet = petToDelete

                    if (currentPet != null && currentPet.id.isNotBlank()) {
                            val database = FirebaseDatabase.getInstance("https://myappproject-bedb4-default-rtdb.europe-west1.firebasedatabase.app")
                            val myRef = database.getReference("zwierzak").child(currentPet.id)

                            myRef.removeValue().addOnSuccessListener {
                                petToDelete = null
                                showDeleteDialog = false
                            }
                        } else {
                    }
                }) {
                    Text("Usuń", color = Color.Red)
                }
            },

            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    petToDelete = null
                }) {
                    Text("Anuluj")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menu aplikacji", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Mój profil") },
                    selected = false,
                    onClick = { /* tu nawigacja */ }
                )
                NavigationDrawerItem(
                    label = { Text("Wyloguj") },
                    selected = false,
                    onClick = {
                        auth.signOut()
                        navController.navigate("login") { popUpTo(0) }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Twoje zwierzaki") },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            auth.signOut()
                            navController.navigate("login") {
                                popUpTo(0)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Wyloguj"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("add_pet") }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Dodaj")
                }
            }
        ) { padding ->
            if (pets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Dodaj zwierzaka!")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pets) { pet ->
                        PetCard(
                            pet = pet,
                            onDelete = {
                                petToDelete = pet
                                showDeleteDialog = true
                            },
                            onEdit = {
                                navController.navigate("edit_screen/${pet.id}/${pet.name}/${pet.species}/${pet.breed}")
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Komponent interfejsu reprezentujący pojedynczą kartę zwierzaka na liście.
 * @param pet Obiekt typu [Pet] zawierający dane wyświetlane na karcie.
 * @param onDelete Funkcja wywoływana po kliknięciu ikony usuwania.
 * @param onEdit Funkcja wywoływana po kliknięciu w obszar edycji.
 */

@Composable
fun PetCard(pet: Pet, onDelete: () -> Unit, onEdit: () -> Unit) {
    val borderColor = getSpeciesColor(pet.species)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        border = BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = pet.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${pet.species} - ${pet.breed}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Usuń",
                    tint = Color.Red
                )
            }
        }
    }
}



/**
 * Funkcja pomocnicza przypisująca kolor obramowania karty na podstawie gatunku zwierzęcia.
 * @param species Nazwa gatunku (np. "pies", "kot").
 * @return Obiekt [Color] odpowiadający danemu gatunkowi lub [Color.Gray] dla nieznanych wartości gatunku.
 */

fun getSpeciesColor(species: String): Color {
    return when (species.lowercase().trim()) {
        "kot" -> Color(0xFF4CAF50) // zielony
        "pies" -> Color(0xFF2196F3)  // niebieski
        "ptak" -> Color(0xFFFFEB3B) // zółty
        "chomik" -> Color(0xFFFF9800) // pomarańczowy
        else -> Color.Gray          // inne/szary
    }
}
