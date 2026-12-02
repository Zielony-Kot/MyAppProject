package com.example.mypets.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Główna klasa bazy danych Room dla aplikacji.
 * Przechowuje lokalnie: notatki, przypomnienia (kalendarz) oraz album zdjęć.
 * Dane zwierząt są w Firestore (synchronizacja między urządzeniami + cache offline).
 */
@Database(
    entities = [PetNote::class, ReminderEntity::class, PetPhotoEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun petNoteDao(): PetNoteDao
    abstract fun reminderDao(): ReminderDao
    abstract fun petPhotoDao(): PetPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Singleton – jeden punkt dostępu do bazy.
         */
        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pet_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
