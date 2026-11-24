package com.ulpgc.EmailGame.model

/** Volumen de la música y de los efectos de sonido, de 0 (silencio) a [MAX_VOLUME]. */
data class AudioSettings(
    val musicVolume: Int = DEFAULT_VOLUME,
    val effectsVolume: Int = DEFAULT_VOLUME,
) {
    companion object {
        const val MAX_VOLUME = 10
        const val DEFAULT_VOLUME = 7

        /**
         * Pasa un volumen de Ajustes (0–10) al de los reproductores de Android (0–1).
         * Se eleva al cuadrado porque el oído no percibe el volumen de forma lineal:
         * así cada paso de la barra se nota parecido. Lo usan la música y los efectos.
         */
        fun toPlayerVolume(level: Int): Float {
            val fraction = level.coerceIn(0, MAX_VOLUME).toFloat() / MAX_VOLUME
            return fraction * fraction
        }
    }
}
