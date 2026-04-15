package com.example.mypets.domain

/**
 * Model danych reprezentujący zwierzę w aplikacji.
 *
 * @property id Unikalny klucz zwierzęcia.
 * @property name Imię zwierzęcia.
 * @property species Gatunek zwierzęcia(np. pies, kot).
 * @property breed Rasa zwierzęcia.
 * @property ownerId Identyfikator użytkownika, do którego należy zwierzę.
 */
data class Pet(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = ""
)