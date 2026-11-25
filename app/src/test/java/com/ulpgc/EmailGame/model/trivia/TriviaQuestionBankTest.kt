package com.ulpgc.EmailGame.model.trivia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Comprueba que el banco de preguntas (TriviaQuestionBank.kt) está bien escrito. */
class TriviaQuestionBankTest {

    @Test
    fun hayPreguntasDeSobraParaUnaPartida() {
        assertTrue(TRIVIA_QUESTIONS.size >= TriviaRules.QUESTIONS_PER_GAME)
    }

    @Test
    fun cadaPregunta_tieneTextoEnLosDosIdiomas() {
        TRIVIA_QUESTIONS.forEach { q ->
            assertTrue("Falta texto en: $q", q.text.es.isNotBlank() && q.text.en.isNotBlank())
            q.options.forEach { assertTrue("Respuesta vacía en: ${q.text.es}", it.es.isNotBlank() && it.en.isNotBlank()) }
        }
    }

    @Test
    fun cadaPregunta_tiene4RespuestasYLaCorrectaEsUnaDeEllas() {
        TRIVIA_QUESTIONS.forEach { q ->
            assertEquals("Número de respuestas en: ${q.text.es}", 4, q.options.size)
            assertTrue("Respuesta correcta fuera de rango en: ${q.text.es}", q.correctIndex in q.options.indices)
        }
    }

    @Test
    fun noHayPreguntasRepetidas() {
        assertEquals(TRIVIA_QUESTIONS.size, TRIVIA_QUESTIONS.map { it.text.es }.toSet().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun unaPreguntaSinRespuestaCorrecta_daError() {
        question(es = "¿?", en = "?", option("a"), option("b"))
    }

    @Test
    fun inLanguage_usaElInglesParaIdiomasQueNoTenemos() {
        val text = LocalizedText(es = "Hola", en = "Hello")
        assertEquals("Hola", text.inLanguage("es"))
        assertEquals("Hello", text.inLanguage("en"))
        assertEquals("Hello", text.inLanguage("fr"))
    }
}
