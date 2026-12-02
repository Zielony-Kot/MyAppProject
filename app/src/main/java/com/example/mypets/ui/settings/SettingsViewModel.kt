package com.example.mypets.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.repository.AppSettings
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.SettingsRepository
import com.example.mypets.data.repository.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val userEmail: String = authRepository.currentUserEmail.orEmpty()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setRemindersEnabled(enabled) }
    }

    fun setShowTodayPopup(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTodayPopup(enabled) }
    }

    fun logout() = authRepository.logout()
}
