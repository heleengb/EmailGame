package com.ulpgc.EmailGame.model

/** El reto del día que aparece en la pantalla principal. */
data class DailyChallenge(
    val title: String,
    val points: Int,
)

/** De momento el reto es fijo. Más adelante podrá venir de Firestore y cambiar cada día. */
val TODAY_CHALLENGE = DailyChallenge(
    title = "¿Tres victorias seguidas?",
    points = 200,
)
