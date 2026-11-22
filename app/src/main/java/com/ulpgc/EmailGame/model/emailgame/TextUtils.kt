package com.ulpgc.EmailGame.model.emailgame

import java.text.Normalizer

// Funciones de ayuda que usan varias reglas.

/**
 * Deja el texto en minúsculas, sin tildes y solo con letras y números.
 * Así "Bad Bunny", "bad-bunny" y "BÁDBUNNY" se comparan igual: "badbunny".
 */
fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "") // quita las tildes
        .lowercase()
        .filter { it in 'a'..'z' || it in '0'..'9' } // la ñ ya ha pasado a ser "n"

/** true si el texto contiene alguna de las respuestas (comparando con [normalized]). */
fun String.containsAnyNormalized(answers: Collection<String>): Boolean {
    val text = normalized()
    return answers.map { it.normalized() }.any { it.isNotEmpty() && it in text }
}

/** Reconoce un enlace a un vídeo de YouTube y captura su id (11 caracteres). */
val YOUTUBE_URL = Regex(
    "(?:https?://)?(?:www\\.|m\\.)?(?:youtube\\.com/(?:watch\\?v=|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})"
)

/** Ids de los vídeos de YouTube que aparecen en el texto. */
fun String.youtubeIds(): List<String> = YOUTUBE_URL.findAll(this).map { it.groupValues[1] }.toList()

/**
 * El texto sin los enlaces de YouTube. Las reglas de dígitos y números romanos lo usan,
 * porque si no el id del vídeo (letras y números al azar) haría casi imposible cumplirlas.
 * (La de los elementos químicos sí cuenta el enlace.)
 */
fun String.withoutVideoUrls(): String = replace(YOUTUBE_URL, " ")
