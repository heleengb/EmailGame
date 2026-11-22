package com.ulpgc.EmailGame.model.emailgame

import java.time.LocalDate

/** Un dato que llega de Internet o de la base de datos: cargando, listo o fallido. */
sealed interface Remote<out T> {
    data object Loading : Remote<Nothing>
    data object Failed : Remote<Nothing>
    data class Ready<T>(val value: T) : Remote<T>

    val availability: Availability
        get() = when (this) {
            Loading -> Availability.LOADING
            Failed -> Availability.UNAVAILABLE
            is Ready -> Availability.READY
        }

    fun valueOrNull(): T? = (this as? Ready)?.value
}

/** Foto de un país (colección "countryPhotos" de Firestore). */
data class CountryPhoto(val imageUrl: String, val answers: List<String>)

/** Acertijo (colección "riddles" de Firestore). */
data class Riddle(val questionEs: String, val questionEn: String, val answers: List<String>)

/**
 * Todo lo que las reglas necesitan saber además del texto.
 * Lo prepara el EmailGameViewModel y se va rellenando según llegan los datos.
 */
data class RuleContext(
    val today: LocalDate = LocalDate.now(),
    val captcha: String = "",
    /** Duración (en segundos) que debe tener el vídeo. */
    val videoTargetSeconds: Int = 0,
    /** Duraciones ya consultadas: id del vídeo de YouTube → segundos (null si no existe). */
    val videoDurations: Map<String, Int?> = emptyMap(),
    val countryPhoto: Remote<CountryPhoto> = Remote.Loading,
    val riddle: Remote<Riddle> = Remote.Loading,
    val wordleWord: Remote<String> = Remote.Loading,
    val raeWord: Remote<String> = Remote.Loading,
    val spotifyTopArtist: Remote<String> = Remote.Loading,
    val spotifyTopSong: Remote<String> = Remote.Loading,
)
