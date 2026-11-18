package com.ulpgc.EmailGame.model

import java.time.LocalDate
import java.time.YearMonth

/** Periodos del ranking. */
enum class RankingPeriod { DAY, MONTH, ALL_TIME }

/**
 * Puntos acumulados por un jugador. Se guarda en Firestore en users/{uid}
 * (campos totalPoints, dayKey, dayPoints, monthKey, monthPoints).
 *
 * dayKey / monthKey dicen a qué día ("2026-11-18") y mes ("2026-11") corresponden
 * dayPoints y monthPoints. Si ya no son el día o el mes actual, esos puntos cuentan como 0.
 */
data class PlayerStats(
    val totalPoints: Int = 0,
    val dayKey: String? = null,
    val dayPoints: Int = 0,
    val monthKey: String? = null,
    val monthPoints: Int = 0,
) {
    /** Cómo quedan los puntos tras ganar [points] el día [today]. */
    fun afterPlaying(points: Int, today: LocalDate): PlayerStats {
        val day = dayKeyOf(today)
        val month = monthKeyOf(today)
        return PlayerStats(
            totalPoints = totalPoints + points,
            dayKey = day,
            dayPoints = (if (dayKey == day) dayPoints else 0) + points,
            monthKey = month,
            monthPoints = (if (monthKey == month) monthPoints else 0) + points,
        )
    }

    /** Puntos que cuentan para el ranking de [period] el día [today]. */
    fun pointsFor(period: RankingPeriod, today: LocalDate): Int = when (period) {
        RankingPeriod.DAY -> if (dayKey == dayKeyOf(today)) dayPoints else 0
        RankingPeriod.MONTH -> if (monthKey == monthKeyOf(today)) monthPoints else 0
        RankingPeriod.ALL_TIME -> totalPoints
    }

    companion object {
        fun dayKeyOf(date: LocalDate): String = date.toString()                  // "2026-11-18"
        fun monthKeyOf(date: LocalDate): String = YearMonth.from(date).toString() // "2026-11"
    }
}

/** Una fila del ranking: un jugador y sus puntos en el periodo elegido. */
data class RankingEntry(
    val user: User,
    val points: Int,
)
