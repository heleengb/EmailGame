package com.ulpgc.EmailGame.model.emailgame

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringTest {

    private fun RuleProgress.tick(times: Int): RuleProgress = (1..times).fold(this) { p, _ -> p.tick() }

    @Test
    fun cadaSegundoQueSobraEsUnPunto() {
        val done = RuleProgress().tick(13).complete()
        assertEquals(87, done.points)
    }

    @Test
    fun alInstanteSeLlevanLos100() {
        assertEquals(EmailGameScoring.SECONDS_PER_RULE, RuleProgress().complete().points)
    }

    @Test
    fun siSeAcabaElTiempoDa0PeroSeSigueJugando() {
        val late = RuleProgress().tick(150)
        assertEquals(0, late.secondsLeft) // el reloj no baja de 0
        assertTrue(late.isTimeUp)
        assertNull(late.points)           // todavía no se ha conseguido
        assertEquals(0, late.complete().points)
    }

    @Test
    fun soloCuentaLaPrimeraVez() {
        val done = RuleProgress().tick(10).complete()
        // Aunque después pase tiempo o se vuelva a cumplir, se queda con los mismos puntos
        assertEquals(90, done.tick(30).complete().points)
        assertFalse(done.tick().secondsLeft < done.secondsLeft)
    }

    @Test
    fun elTotalSumaSoloLosConseguidos() {
        val total = EmailGameScoring.total(
            listOf(RuleProgress().complete(), RuleProgress().tick(40).complete(), RuleProgress().tick(5))
        )
        assertEquals(100 + 60, total)
    }
}
