package com.ulpgc.EmailGame.viewmodel

import android.app.Application
import androidx.annotation.RawRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.AudioSettings
import com.ulpgc.EmailGame.model.audio.MusicPlayer
import com.ulpgc.EmailGame.model.repository.PreferencesRepository
import kotlinx.coroutines.launch

/**
 * Controla la música de fondo de toda la app.
 *
 * Vive mientras la app está abierta (también al girar el móvil o cambiar de idioma),
 * así la música no se corta ni vuelve a empezar al cambiar de pantalla.
 */
class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val player = MusicPlayer(application)
    private val preferencesRepository = PreferencesRepository(application)

    init {
        // El volumen de Ajustes se aplica al momento cada vez que cambia
        viewModelScope.launch {
            preferencesRepository.audioSettings.collect { audio ->
                player.setVolume(AudioSettings.toPlayerVolume(audio.musicVolume))
            }
        }
    }

    /** La canción que debe sonar ahora (null = ninguna, p. ej. en el login). */
    fun onTrackChange(@RawRes track: Int?) = player.play(track)

    fun onAppVisible() = player.resume()

    fun onAppHidden() = player.pause()

    override fun onCleared() = player.stop()
}
