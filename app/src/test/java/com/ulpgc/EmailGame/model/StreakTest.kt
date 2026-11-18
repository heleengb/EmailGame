package com.ulpgc.EmailGame.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakTest {

    private val today = LocalDate.of(2026, 11, 17)

    @Test
    fun primeraPartida_empiezaEnUno() {
        assertEquals(Streak(1, today), Streak().afterPlaying(today))
    }

    @Test
    fun jugarDiasSeguidos_sumaUno() {
        assertEquals(Streak(4, today), Streak(3, today.minusDays(1)).afterPlaying(today))
    }

    @Test
    fun jugarDosVecesElMismoDia_noCambia() {
        val streak = Streak(3, today)
        assertEquals(streak, streak.afterPlaying(today))
    }

    @Test
    fun saltarseUnDia_reiniciaLaRacha() {
        assertEquals(Streak(1, today), Streak(5, today.minusDays(2)).afterPlaying(today))
    }

    @Test
    fun visibleDays_mantieneLaRachaHastaElFinalDelDiaSiguiente() {
        assertEquals(5, Streak(5, today).visibleDays(today))
        assertEquals(5, Streak(5, today.minusDays(1)).visibleDays(today))
        assertEquals(0, Streak(5, today.minusDays(2)).visibleDays(today))
    }
}
