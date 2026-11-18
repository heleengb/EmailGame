package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.BuildConfig
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Todo lo que la pantalla de ajustes necesita pintar. */
data class SettingsUiState(
    val userName: String = "",
    val userId: String = "",
    val language: String = "Español",
    val soundsEnabled: Boolean = true,
    val appVersion: String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
) {
    /** Letra del avatar: la inicial del nombre. */
    val initial: String
        get() = userName.firstOrNull()?.uppercase() ?: "?"
}

class SettingsViewModel(
    private val userRepository: UserRepository = UserRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = runCatching { userRepository.getCurrentUser() }.getOrNull() ?: return@launch
            _uiState.update {
                it.copy(
                    // Si no tiene nombre guardado, usamos lo que va antes de la @ del email
                    userName = user.name.ifBlank { user.email.substringBefore("@") },
                    userId = user.publicId,
                )
            }
        }
    }

    // TODO: guardar la preferencia (p. ej. en DataStore) y usarla al reproducir sonidos
    fun onSoundsChange(enabled: Boolean) = _uiState.update { it.copy(soundsEnabled = enabled) }
}
