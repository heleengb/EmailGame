package com.ulpgc.EmailGame.model.trivia

import org.junit.Assert.assertEquals
import org.junit.Test

class TriviaRulesTest {

    @Test
    fun acertar_daLosSegundosQueSobran() {
        assertEquals(80, TriviaRules.pointsFor(isCorrect = true, secondsLeft = 80))
    }

    @Test
    fun fallar_oSinTiempo_daCero() {
        assertEquals(0, TriviaRules.pointsFor(isCorrect = false, secondsLeft = 80))
        assertEquals(0, TriviaRules.pointsFor(isCorrect = true, secondsLeft = 0))
    }

    @Test
    fun ejemploDelEnunciado_dosAciertosCon50y80SegundosSon130() {
        val total = TriviaRules.pointsFor(true, 50) + TriviaRules.pointsFor(false, 30) + TriviaRules.pointsFor(true, 80)
        assertEquals(130, total)
    }

    @Test
    fun pickQuestions_eligeComoMucho10SinRepetir() {
        val bank = (1..25).map { Question(text = LocalizedText("$it", "$it"), options = emptyList(), correctIndex = 0) }
        val picked = TriviaRules.pickQuestions(bank)
        assertEquals(10, picked.size)
        assertEquals(10, picked.toSet().size)
    }

    @Test
    fun pickQuestions_conMenosDe10_lasUsaTodas() {
        val bank = (1..3).map { Question(text = LocalizedText("$it", "$it"), options = emptyList(), correctIndex = 0) }
        assertEquals(3, TriviaRules.pickQuestions(bank).size)
    }
}
