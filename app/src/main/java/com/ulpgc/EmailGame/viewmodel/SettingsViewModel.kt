package com.ulpgc.EmailGame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.BuildConfig
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.User
import com.ulpgc.EmailGame.model.AudioSettings
import com.ulpgc.EmailGame.model.repository.AppLanguage
import com.ulpgc.EmailGame.model.repository.LanguageRepository
import com.ulpgc.EmailGame.model.repository.PreferencesRepository
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ventanas que se pueden abrir desde Ajustes (paneles inferiores y diálogos). */
enum class SettingsSheet { LANGUAGE, SOUNDS, FEEDBACK, TERMS, EDIT_NAME }

/** Todo lo que la pantalla de ajustes necesita pintar. */
data class SettingsUiState(
    val userName: String = "",
    val userId: String = "",
    val language: AppLanguage = AppLanguage.DEFAULT,
    val audio: AudioSettings = AudioSettings(),
    /** La ventana abierta ahora mismo, o null si no hay ninguna. */
    val openSheet: SettingsSheet? = null,
    /** true mientras se guarda el nombre nuevo. */
    val isSavingName: Boolean = false,
    /** Error al cambiar el nombre (en rojo dentro del diálogo). */
    val nameError: UiText? = null,
    val appVersion: String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
) {
    /** Letra del avatar: la inicial del nombre. */
    val initial: String
        get() = userName.firstOrNull()?.uppercase() ?: "?"
}

/**
 * Es un AndroidViewModel (y no un ViewModel normal) porque las preferencias del móvil
 * (DataStore) necesitan el contexto de la app para saber dónde guardarse.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository = UserRepository()
    private val languageRepository = LanguageRepository()
    private val preferencesRepository = PreferencesRepository(application)

    private val _uiState = MutableStateFlow(SettingsUiState(language = languageRepository.current()))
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
        // Volúmenes guardados en el móvil (se actualizan solos al cambiarlos)
        viewModelScope.launch {
            preferencesRepository.audioSettings.collect { audio ->
                _uiState.update { it.copy(audio = audio) }
            }
        }
    }

    // --- Abrir y cerrar ventanas ---

    fun onOpenSheet(sheet: SettingsSheet) = _uiState.update { it.copy(openSheet = sheet, nameError = null) }

    fun onCloseSheet() = _uiState.update { it.copy(openSheet = null, nameError = null) }

    // --- Nombre de usuario ---

    /** Guarda el nombre nuevo. Si va bien, cierra el diálogo; si no, muestra el error dentro. */
    fun onSaveName(newName: String) {
        val name = User.cleanName(newName)
        if (!User.isValidName(name)) {
            _uiState.update {
                it.copy(nameError = UiText.Res(R.string.error_name_length, listOf(User.NAME_MIN_LENGTH, User.NAME_MAX_LENGTH)))
            }
            return
        }
        if (name == _uiState.value.userName) { // no ha cambiado nada
            onCloseSheet()
            return
        }

        _uiState.update { it.copy(isSavingName = true, nameError = null) }
        viewModelScope.launch {
            try {
                userRepository.updateName(name)
                _uiState.update { it.copy(userName = name, isSavingName = false, openSheet = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingName = false, nameError = UiText.Res(R.string.error_save_failed)) }
            }
        }
    }

    // --- Idioma ---

    /** Cambia el idioma de la app. Android vuelve a dibujar la pantalla con los textos nuevos. */
    fun onLanguageSelected(language: AppLanguage) {
        _uiState.update { it.copy(language = language, openSheet = null) }
        languageRepository.set(language)
    }

    // --- Sonidos ---

    fun onMusicVolumeChange(volume: Int) {
        _uiState.update { it.copy(audio = it.audio.copy(musicVolume = volume)) } // la barra responde al instante
        viewModelScope.launch { preferencesRepository.setMusicVolume(volume) }
    }

    fun onEffectsVolumeChange(volume: Int) {
        _uiState.update { it.copy(audio = it.audio.copy(effectsVolume = volume)) }
        viewModelScope.launch { preferencesRepository.setEffectsVolume(volume) }
    }
}
