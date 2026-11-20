package com.ulpgc.EmailGame.model.trivia

import androidx.annotation.StringRes
import com.ulpgc.EmailGame.R

/**
 * Una pregunta de la trivia. [correctIndex] es la posición de la respuesta buena en [options].
 * Los textos son claves de strings.xml, para que se traduzcan.
 */
data class Question(
    @StringRes val text: Int,
    val options: List<Int>,
    val correctIndex: Int,
)

/** Banco de preguntas del minijuego de trivia. */
val TRIVIA_QUESTIONS = listOf(
    Question(
        text = R.string.trivia_q1,
        options = listOf(R.string.trivia_q1_a, R.string.trivia_q1_b, R.string.trivia_q1_c),
        correctIndex = 1,
    ),
    Question(
        text = R.string.trivia_q2,
        options = listOf(R.string.trivia_q2_a, R.string.trivia_q2_b, R.string.trivia_q2_c),
        correctIndex = 2,
    ),
    Question(
        text = R.string.trivia_q3,
        options = listOf(R.string.yes, R.string.no),
        correctIndex = 0,
    ),
)
