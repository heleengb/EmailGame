package com.ulpgc.EmailGame.model.emailgame

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyChallengesTest {

    private companion object {
        const val ANA = "uid-de-ana"
        const val LUIS = "uid-de-luis"
    }

    private val start = LocalDate.of(2026, 11, 25)
    private val year = (0L until 365L).map { start.plusDays(it) }

    @Test
    fun cadaDiaSalen15RetosDistintos() {
        for (day in year) {
            val daily = DailyChallenges.forDay(day, ANA)
            assertEquals(DailyChallenges.PER_DAY, daily.take(DailyChallenges.PER_DAY).toSet().size)
            assertEquals(ALL_RULES.toSet(), daily.toSet()) // detrás van todos los de reserva, sin repetir
            assertEquals(ALL_RULES.size, daily.size)
        }
    }

    @Test
    fun elMismoDiaSalenLosMismos() {
        assertEquals(DailyChallenges.forDay(start, ANA), DailyChallenges.forDay(start, ANA))
    }

    @Test
    fun cadaJugadorTieneRetosDistintos() {
        // Algún día podrían coincidir por casualidad, pero casi siempre son distintos
        val sameDays = year.count { DailyChallenges.picksForDay(it, ANA) == DailyChallenges.picksForDay(it, LUIS) }
        assertTrue("coinciden $sameDays días", sameDays < 5)
    }

    @Test
    fun losFijosSalenSiempreLosPrimeros() {
        for (day in year) {
            val daily = DailyChallenges.forDay(day, ANA)
            assertEquals(DailyChallenges.FIXED, daily.take(DailyChallenges.FIXED.size))
        }
    }

    @Test
    fun losDelAzarVanDeFacilADificil() {
        val picks = DailyChallenges.forDay(start, ANA).take(DailyChallenges.PER_DAY).drop(DailyChallenges.FIXED.size)
        assertEquals(picks.sortedBy { ALL_RULES.indexOf(it) }, picks)
    }

    @Test
    fun noSeRepitenDosDiasSeguidos() {
        // Solo se repiten los fijos, que salen todos los días
        val allowed = DailyChallenges.FIXED.toSet()
        year.zipWithNext().forEach { (a, b) ->
            val repeated = DailyChallenges.picksForDay(a, ANA) intersect DailyChallenges.picksForDay(b, ANA)
            assertTrue("$a → $b: $repeated", (repeated - allowed).isEmpty())
        }
    }

    @Test
    fun todosSalenCadaSemana() {
        year.windowed(7).forEach { week ->
            val seen = week.flatMap { DailyChallenges.picksForDay(it, ANA) }.toSet()
            assertEquals("${week.first()}", ALL_RULES.toSet(), seen)
        }
    }

    @Test
    fun siSaleLaDelNombreDeDominioSalenSusRequisitos() {
        for (day in year) {
            val picks = DailyChallenges.picksForDay(day, ANA)
            if (RuleDomainName in picks) assertTrue(picks.containsAll(RuleDomainName.requires))
        }
    }
}
