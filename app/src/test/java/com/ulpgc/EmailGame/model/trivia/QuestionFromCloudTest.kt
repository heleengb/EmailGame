package com.ulpgc.EmailGame.model.trivia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Cómo se leen las preguntas de Firestore (y qué se descarta por estar mal escrito). */
class QuestionFromCloudTest {

    private val es = listOf("Gibraltar", "Vaticano", "San Marino", "Seychelles")
    private val en = listOf("Gibraltar", "Vatican City", "San Marino", "Seychelles")

    @Test
    fun preguntaCorrecta_seLeeBien() {
        val q = questionFromCloud("¿País más pequeño?", "Smallest country?", es, en, correctNumber = 2)!!
        assertEquals(1, q.correctIndex) // "2" en Firestore = la segunda = posición 1
        assertEquals("Vatican City", q.options[1].en)
        assertEquals("Vaticano", q.options[1].es)
    }

    @Test
    fun sinRespuestasEnIngles_usaLasDeEspanol() {
        val q = questionFromCloud("¿?", "?", es, emptyList(), correctNumber = 1)!!
        assertEquals("Vaticano", q.options[1].en)
    }

    @Test
    fun sinTextoEnUnIdioma_usaElOtro() {
        val q = questionFromCloud("¿Hola?", null, es, en, correctNumber = 1)!!
        assertEquals("¿Hola?", q.text.en)
    }

    @Test
    fun seDescartanLasMalEscritas() {
        assertNull(questionFromCloud(null, " ", es, en, 1))                       // sin texto
        assertNull(questionFromCloud("¿?", "?", es, en, null))                    // sin respuesta correcta
        assertNull(questionFromCloud("¿?", "?", es, en, 0))                       // empieza en 1, no en 0
        assertNull(questionFromCloud("¿?", "?", es, en, 5))                       // solo hay 4
        assertNull(questionFromCloud("¿?", "?", listOf("Sola"), emptyList(), 1))  // una sola respuesta
        assertNull(questionFromCloud("¿?", "?", listOf("A", " "), emptyList(), 1)) // respuesta vacía
    }
}
