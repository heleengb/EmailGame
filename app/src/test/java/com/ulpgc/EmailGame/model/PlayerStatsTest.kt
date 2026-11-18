package com.ulpgc.EmailGame.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PlayerStatsTest {

    private val today = LocalDate.of(2026, 11, 18)

    @Test
    fun primeraPartida_sumaEnTodosLosPeriodos() {
        val stats = PlayerStats().afterPlaying(30, today)
        assertEquals(30, stats.pointsFor(RankingPeriod.DAY, today))
        assertEquals(30, stats.pointsFor(RankingPeriod.MONTH, today))
        assertEquals(30, stats.pointsFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun variasPartidasElMismoDia_seAcumulan() {
        val stats = PlayerStats().afterPlaying(30, today).afterPlaying(20, today)
        assertEquals(50, stats.pointsFor(RankingPeriod.DAY, today))
        assertEquals(50, stats.pointsFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun nuevoDia_reiniciaElDiaPeroNoElMes() {
        val yesterday = today.minusDays(1)
        val stats = PlayerStats().afterPlaying(30, yesterday).afterPlaying(10, today)
        assertEquals(10, stats.pointsFor(RankingPeriod.DAY, today))
        assertEquals(40, stats.pointsFor(RankingPeriod.MONTH, today))
        assertEquals(40, stats.pointsFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun nuevoMes_reiniciaElMesPeroNoElTotal() {
        val lastMonth = LocalDate.of(2026, 10, 31)
        val stats = PlayerStats().afterPlaying(30, lastMonth).afterPlaying(10, today)
        assertEquals(10, stats.pointsFor(RankingPeriod.MONTH, today))
        assertEquals(40, stats.pointsFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun puntosAntiguos_noCuentanHoyAunqueNoSeHayaJugado() {
        val stats = PlayerStats().afterPlaying(30, today.minusDays(3))
        assertEquals(0, stats.pointsFor(RankingPeriod.DAY, today))
        assertEquals(30, stats.pointsFor(RankingPeriod.MONTH, today))
    }
}
