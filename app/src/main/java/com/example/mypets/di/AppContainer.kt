package com.example.mypets.di

import android.content.Context
import com.example.mypets.data.AppDatabase
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.DataStoreSettingsRepository
import com.example.mypets.data.repository.FirebaseAuthRepository
import com.example.mypets.data.repository.FirestorePetRepository
import com.example.mypets.data.repository.LocalPhotoRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.data.repository.PhotoRepository
import com.example.mypets.data.repository.ReminderRepository
import com.example.mypets.data.repository.RoomReminderRepository
import com.example.mypets.data.repository.SettingsRepository
import com.example.mypets.notifications.ReminderScheduler
import com.example.mypets.notifications.WorkManagerReminderScheduler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Ręczne wstrzykiwanie zależności (manual DI).
 * Tworzy repozytoria raz na całą aplikację.
 * Rozbudowa: można zastąpić Hiltem bez zmian w ViewModelach.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database by lazy { AppDatabase.getDatabase(appContext) }

    val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(FirebaseAuth.getInstance())
    }
    val petRepository: PetRepository by lazy {
        FirestorePetRepository(FirebaseFirestore.getInstance())
    }
    private val reminderScheduler: ReminderScheduler by lazy {
        WorkManagerReminderScheduler(appContext)
    }
    val reminderRepository: ReminderRepository by lazy {
        RoomReminderRepository(database.reminderDao(), reminderScheduler)
    }
    val photoRepository: PhotoRepository by lazy {
        LocalPhotoRepository(appContext, database.petPhotoDao())
    }
    val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(appContext)
    }
}
