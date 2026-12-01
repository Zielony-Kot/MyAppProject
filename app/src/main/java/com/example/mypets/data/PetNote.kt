package com.example.mypets.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Klasa danych reprezentująca pojedynczą notatkę przypisaną do konkretnego zwierzęcia.
 *
 * @property id Unikalny klucz notatki (generowany automatycznie).
 * @property petId Identyfikator zwierzęcia, z którym powiązana jest notatka.
 * @property content Treść tekstowa notatki.
 * @property date Data utworzenia lub edycji notatki.
 * @property ownerId Identyfikator właściciela notatki.
 */
@Entity(tableName = "pet_notes")
data class PetNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val petId: String,
    val content: String,
    val date: String,
    val ownerId: String
)
