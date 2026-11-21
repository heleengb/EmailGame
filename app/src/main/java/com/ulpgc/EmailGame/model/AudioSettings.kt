package com.ulpgc.EmailGame.model

/** Volumen de la música y de los efectos de sonido, de 0 (silencio) a [MAX_VOLUME]. */
data class AudioSettings(
    val musicVolume: Int = DEFAULT_VOLUME,
    val effectsVolume: Int = DEFAULT_VOLUME,
) {
    companion object {
        const val MAX_VOLUME = 10
        const val DEFAULT_VOLUME = 7
    }
}
