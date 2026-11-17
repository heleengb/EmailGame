package com.ulpgc.EmailGame.core.data.model

/** La mejor puntuación de un usuario en un minijuego. Se guarda en scores/{uid}_{gameId}. */
data class Score(
    val uid: String,
    val gameId: String,
    val points: Int,
)
