package com.example.mypets.domain

/**
 * Model danych reprezentujący zwierzę w aplikacji (dokument w kolekcji Firestore "pets").
 *
 * Wszystkie pola mają wartości domyślne – Firestore potrzebuje bezargumentowego konstruktora.
 *
 * @property id Unikalny klucz zwierzęcia (id dokumentu).
 * @property ownerId Identyfikator użytkownika (Firebase Auth UID), do którego należy zwierzę.
 * @property name Imię zwierzęcia.
 * @property species Gatunek zwierzęcia (np. pies, kot).
 * @property breed Rasa zwierzęcia (opcjonalna).
 * @property birthDate Data urodzenia w formacie DD.MM.RRRR (opcjonalna).
 */
data class Pet(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val birthDate: String = ""
)

/** Gatunki do wyboru w formularzu. */
val PET_SPECIES = listOf("Pies", "Kot", "Królik", "Chomik", "Świnka morska", "Ptak", "Gad", "Inne")
