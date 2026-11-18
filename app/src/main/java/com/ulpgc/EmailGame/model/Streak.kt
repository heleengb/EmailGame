package com.ulpgc.EmailGame.model

import java.time.LocalDate

/**
 * Racha: días seguidos que el usuario ha jugado al menos una partida.
 * Se guarda en Firestore en users/{uid} (campos streakDays y streakLastPlayed).
 */
data class Streak(
    val days: Int = 0,
    val lastPlayed: LocalDate? = null,
) {
    /** Cómo queda la racha después de jugar el día [today]. */
    fun afterPlaying(today: LocalDate): Streak = when (lastPlayed) {
        today -> this                                  // ya había jugado hoy: no cambia
        today.minusDays(1) -> Streak(days + 1, today)  // jugó ayer: la racha sigue
        else -> Streak(1, today)                       // primera vez o se rompió: empieza de nuevo
    }

    /** Días que se muestran hoy. Si ayer no jugó, la racha está perdida (0). */
    fun visibleDays(today: LocalDate): Int =
        if (lastPlayed == today || lastPlayed == today.minusDays(1)) days else 0
}
