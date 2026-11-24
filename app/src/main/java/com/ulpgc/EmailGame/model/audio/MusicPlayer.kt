package com.ulpgc.EmailGame.model.audio

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import androidx.annotation.RawRes

/**
 * Reproduce la música de fondo: una canción de res/raw/ en bucle.
 * Usa el MediaPlayer que ya trae Android (no hace falta ninguna librería).
 *
 * Solo suena una canción a la vez: al pedir otra, la anterior se para.
 */
class MusicPlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    @RawRes private var currentTrack: Int? = null
    private var volume = 1f
    private var isAppVisible = true

    /** Pone [track] en bucle. Si ya estaba sonando, no la reinicia. null = silencio. */
    fun play(@RawRes track: Int?) {
        if (track == currentTrack) return
        stop()
        currentTrack = track
        if (track == null) return

        player = MediaPlayer.create(context, track)?.apply {
            isLooping = true
            setVolume(volume, volume)
            if (isAppVisible) start()
        } ?: run {
            Log.w("EmailGame", "No se pudo cargar la música $track")
            null
        }
    }

    /** Volumen de 0 (silencio) a 1 (máximo). */
    fun setVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        player?.setVolume(volume, volume)
    }

    /** La app pasa a segundo plano (otra app, pantalla bloqueada...): se pausa. */
    fun pause() {
        isAppVisible = false
        player?.takeIf { it.isPlaying }?.pause()
    }

    /** La app vuelve a verse: sigue por donde iba. */
    fun resume() {
        isAppVisible = true
        player?.takeIf { !it.isPlaying }?.start()
    }

    /** Para la música y libera el reproductor. */
    fun stop() {
        player?.release()
        player = null
        currentTrack = null
    }
}
