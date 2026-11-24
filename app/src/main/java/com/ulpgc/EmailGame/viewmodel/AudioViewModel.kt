package com.ulpgc.EmailGame.viewmodel

import android.app.Application
import androidx.annotation.RawRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.AudioSettings
import com.ulpgc.EmailGame.model.audio.MusicPlayer
import com.ulpgc.EmailGame.model.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Sonido de toda la app: la música de fondo y el volumen de los efectos.
 *
 * Vive mientras la app está abierta (también al girar el móvil o cambiar de idioma),
 * así la música no se corta ni vuelve a empezar al cambiar de pantalla.
 */
class AudioViewModel(application: Application) : AndroidViewModel(application) {

    private val player = MusicPlayer(application)
    private val preferencesRepository = PreferencesRepository(application)

    /** Volumen de los efectos de sonido (0–1), listo para el reproductor. */
    val effectsVolume: StateFlow<Float> = preferencesRepository.audioSettings
        .map { AudioSettings.toPlayerVolume(it.effectsVolume) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AudioSettings.toPlayerVolume(AudioSettings.DEFAULT_VOLUME))

    init {
        // El volumen de música de Ajustes se aplica al momento cada vez que cambia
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
