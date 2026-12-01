package com.example.mypets.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mypets.MyPetsApplication
import com.example.mypets.di.AppContainer
import com.example.mypets.ui.auth.AuthViewModel
import com.example.mypets.ui.calendar.CalendarViewModel
import com.example.mypets.ui.contact.ContactViewModel
import com.example.mypets.ui.pets.PetDetailViewModel
import com.example.mypets.ui.pets.PetFormViewModel
import com.example.mypets.ui.pets.PetListViewModel
import com.example.mypets.ui.settings.SettingsViewModel

/** Fabryka wszystkich ViewModeli – przekazuje im repozytoria z AppContainer. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(container().authRepository) }
        initializer {
            PetListViewModel(
                container().petRepository,
                container().reminderRepository,
                container().authRepository,
                container().settingsRepository
            )
        }
        initializer {
            PetFormViewModel(
                createSavedStateHandle(),
                container().petRepository,
                container().authRepository
            )
        }
        initializer {
            PetDetailViewModel(
                createSavedStateHandle(),
                container().petRepository,
                container().photoRepository,
                container().reminderRepository,
                container().authRepository
            )
        }
        initializer {
            CalendarViewModel(
                container().reminderRepository,
                container().petRepository,
                container().authRepository
            )
        }
        initializer { ContactViewModel(container().authRepository) }
        initializer { SettingsViewModel(container().settingsRepository, container().authRepository) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyPetsApplication).container
