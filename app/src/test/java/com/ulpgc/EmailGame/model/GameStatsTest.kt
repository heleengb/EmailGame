package com.ulpgc.EmailGame.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GameStatsTest {

    private val today = LocalDate.of(2026, 11, 24)

    @Test
    fun primeraPartida_cuentaEnTodosLosPeriodos() {
        val stats = GameStats().afterPlaying(30, today)
        assertEquals(30, stats.bestFor(RankingPeriod.DAY, today))
        assertEquals(30, stats.bestFor(RankingPeriod.MONTH, today))
        assertEquals(30, stats.bestFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun seQuedaLaMejorPartida_noLaSuma() {
        val stats = GameStats().afterPlaying(30, today).afterPlaying(20, today).afterPlaying(45, today)
        assertEquals(45, stats.bestFor(RankingPeriod.DAY, today))
        assertEquals(45, stats.bestFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun peorPartida_noBajaElRecord() {
        val stats = GameStats().afterPlaying(50, today).afterPlaying(10, today)
        assertEquals(50, stats.bestFor(RankingPeriod.DAY, today))
    }

    @Test
    fun nuevoDia_empiezaDeCeroPeroMantieneMesYRecord() {
        val stats = GameStats().afterPlaying(80, today.minusDays(1)).afterPlaying(20, today)
        assertEquals(20, stats.bestFor(RankingPeriod.DAY, today))
        assertEquals(80, stats.bestFor(RankingPeriod.MONTH, today))
        assertEquals(80, stats.bestFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun nuevoMes_empiezaDeCeroPeroMantieneRecord() {
        val stats = GameStats().afterPlaying(80, LocalDate.of(2026, 10, 31)).afterPlaying(20, today)
        assertEquals(20, stats.bestFor(RankingPeriod.MONTH, today))
        assertEquals(80, stats.bestFor(RankingPeriod.ALL_TIME, today))
    }

    @Test
    fun sinJugarHoy_elDiaCuentaCero() {
        val stats = GameStats().afterPlaying(30, today.minusDays(3))
        assertEquals(0, stats.bestFor(RankingPeriod.DAY, today))
        assertEquals(30, stats.bestFor(RankingPeriod.MONTH, today))
    }
}
