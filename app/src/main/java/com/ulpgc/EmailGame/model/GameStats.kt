package com.ulpgc.EmailGame.model

import java.time.LocalDate
import java.time.YearMonth

/** Periodos del ranking. */
enum class RankingPeriod { DAY, MONTH, ALL_TIME }

/**
 * Mejores partidas de un jugador en UN minijuego. Cada juego tiene su propio ranking.
 * Se guarda en Firestore en leaderboards/{gameId}/players/{uid}.
 *
 * dayKey / monthKey dicen a qué día ("2026-11-18") y mes ("2026-11") corresponden
 * dayBest y monthBest. Si ya no son el día o el mes actual, cuentan como 0.
 */
data class GameStats(
    val bestScore: Int = 0,
    val dayKey: String? = null,
    val dayBest: Int = 0,
    val monthKey: String? = null,
    val monthBest: Int = 0,
) {
    /** Cómo quedan las mejores partidas tras jugar una con [score] puntos el día [today]. */
    fun afterPlaying(score: Int, today: LocalDate): GameStats {
        val day = dayKeyOf(today)
        val month = monthKeyOf(today)
        return GameStats(
            bestScore = maxOf(bestScore, score),
            dayKey = day,
            dayBest = maxOf(if (dayKey == day) dayBest else 0, score),
            monthKey = month,
            monthBest = maxOf(if (monthKey == month) monthBest else 0, score),
        )
    }

    /** La mejor partida que cuenta para el ranking de [period] el día [today]. */
    fun bestFor(period: RankingPeriod, today: LocalDate): Int = when (period) {
        RankingPeriod.DAY -> if (dayKey == dayKeyOf(today)) dayBest else 0
        RankingPeriod.MONTH -> if (monthKey == monthKeyOf(today)) monthBest else 0
        RankingPeriod.ALL_TIME -> bestScore
    }

    companion object {
        fun dayKeyOf(date: LocalDate): String = date.toString()                  // "2026-11-18"
        fun monthKeyOf(date: LocalDate): String = YearMonth.from(date).toString() // "2026-11"
    }
}

/** Una fila del ranking: un jugador y su mejor partida en el periodo elegido. */
data class RankingEntry(
    val user: User,
    val points: Int,
)
