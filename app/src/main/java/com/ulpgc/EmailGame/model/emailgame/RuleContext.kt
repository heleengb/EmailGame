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

/**
 * Foto de un país (colección "countryPhotos" de Firestore).
 * @param is360 true si es una foto panorámica 360º (equirectangular, el doble de ancha que de alta).
 */
data class CountryPhoto(val imageUrl: String, val answers: List<String>, val is360: Boolean = false)

/** Acertijo (colección "riddles" de Firestore). */
data class Riddle(val questionEs: String, val questionEn: String, val answers: List<String>)

/**
 * Posición de ajedrez (colección "chessPuzzles" de Firestore).
 * El tablero se dibuja a partir de [fen]; si no hay FEN, se enseña la foto de [imageUrl].
 * @param answers jugadas válidas en notación algebraica ("Qxf7#", "Dxf7#"...).
 */
data class ChessPuzzle(
    val fen: String?,
    val imageUrl: String?,
    val playerIsWhite: Boolean,
    val answers: List<String>,
)

/**
 * Trozo de canción para continuar (colección "songLyrics" de Firestore).
 * @param prompt lo que se le enseña al jugador.
 * @param answer cómo sigue la canción (al menos [MIN_SONG_WORDS] palabras).
 */
data class SongLyric(val artist: String, val song: String, val prompt: String, val answer: String)

/** Palabras mínimas que tiene que escribir el jugador para continuar la canción. */
const val MIN_SONG_WORDS = 5

/**
 * Lo que las reglas necesitan saber además del texto.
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
    val chessPuzzle: Remote<ChessPuzzle> = Remote.Loading,
    val songLyric: Remote<SongLyric> = Remote.Loading,
    /** Nombre de cada serie → su nota en IMDb (colección "series" de Firestore). */
    val seriesRatings: Remote<Map<String, Double>> = Remote.Loading,
    /** Palabra que hay que escribir en morse (sale al azar de [MORSE_WORDS] o [MORSE_WORDS_EN]). */
    val morseWord: String = "",
    /** Tipos que tiene que tener el Pokémon (salen al azar de [POKEMON_TYPE_PAIRS]). */
    val pokemonTypes: PokemonTypePair = POKEMON_TYPE_PAIRS.first(),
    /** Palabra de hoy del Wordle (en el idioma de la app). */
    val wordleWord: Remote<String> = Remote.Loading,
    /** Palabra del día del diccionario: RAE (español) o Merriam-Webster (inglés). */
    val wordOfTheDay: Remote<String> = Remote.Loading,
    val spotifyTopArtist: Remote<String> = Remote.Loading,
    val spotifyTopSong: Remote<String> = Remote.Loading,
)
