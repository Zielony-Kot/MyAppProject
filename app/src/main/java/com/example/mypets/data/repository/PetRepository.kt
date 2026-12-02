package com.example.mypets.data.repository

import com.example.mypets.domain.Pet
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Operacje CRUD na zwierzętach. */
interface PetRepository {
    fun observePets(ownerId: String): Flow<List<Pet>>
    suspend fun getPet(petId: String): Pet?
    suspend fun addPet(pet: Pet): String
    suspend fun updatePet(pet: Pet)
    suspend fun deletePet(petId: String)
}

/**
 * Implementacja na Cloud Firestore.
 * Firestore ma domyślnie włączony cache offline – dane są dostępne po ponownym
 * uruchomieniu aplikacji także bez internetu.
 * Dostęp do cudzych danych blokują reguły bezpieczeństwa (plik firestore.rules).
 */
class FirestorePetRepository(private val db: FirebaseFirestore) : PetRepository {

    private val pets get() = db.collection(COLLECTION)

    /** Strumień aktualizowany na żywo przy każdej zmianie w bazie. */
    override fun observePets(ownerId: String): Flow<List<Pet>> = callbackFlow {
        val registration = pets
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Pet::class.java)?.copy(id = doc.id) }
                    .orEmpty()
                    .sortedBy { it.name.lowercase() }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getPet(petId: String): Pet? {
        val doc = pets.document(petId).get().await()
        return doc.toObject(Pet::class.java)?.copy(id = doc.id)
    }

    override suspend fun addPet(pet: Pet): String {
        val ref = pets.document()
        ref.set(pet.copy(id = ref.id)).await()
        return ref.id
    }

    override suspend fun updatePet(pet: Pet) {
        require(pet.id.isNotBlank()) { "Brak identyfikatora zwierzęcia" }
        pets.document(pet.id).set(pet).await()
    }

    override suspend fun deletePet(petId: String) {
        pets.document(petId).delete().await()
    }

    private companion object {
        const val COLLECTION = "pets"
    }
}
