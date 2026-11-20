package com.ulpgc.EmailGame.model

import androidx.annotation.StringRes
import com.ulpgc.EmailGame.R

/** El reto del día que aparece en la pantalla principal. [title] es una clave de strings.xml. */
data class DailyChallenge(
    @StringRes val title: Int,
    val points: Int,
)

/** De momento el reto es fijo. Más adelante podrá venir de Firestore y cambiar cada día. */
val TODAY_CHALLENGE = DailyChallenge(
    title = R.string.challenge_three_wins,
    points = 200,
)
