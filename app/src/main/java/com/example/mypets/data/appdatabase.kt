package com.example.mypets.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Główna klasa bazy danych Room dla aplikacji.
 * Definiuje listę encji, wersję bazy oraz dostarcza obiekty DAO
 * do wykonywania operacji na danych.
 * Klasa dziedziczy po [RoomDatabase] i stanowi centralny punkt dostępu
 * do lokalnej bazy danych.
 */

@Database(entities = [PetNote::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Zwraca obiekt DAO do obsługi notatek o zwierzętach.
     * @return Instancja [PetNoteDao] umożliwiająca operacje na tabeli notatek.
     */
    abstract fun petNoteDao(): PetNoteDao



    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Zwraca istniejącą instancję lokalnej bazy danych Room lub tworzy nową, jeśli jeszcze nie istnieje.
         * Funkcja implementuje wzorzec Singleton, zapewniając jeden punkt dostępu do danych lokalnych,
         * co jest kluczowe dla zachowania spójności notatek przechowywanych offline obok danych z Firebase.
         * @param context Kontekst aplikacji wymagany do inicjalizacji bazy danych w pamięci urządzenia.
         * @return Instancja [AppDatabase] zarządzająca lokalnym magazynem danych.
         */

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pet_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

