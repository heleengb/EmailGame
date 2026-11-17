package com.ulpgc.EmailGame.model.trivia

/** Una pregunta de la trivia. [correctIndex] es la posición de la respuesta buena en [options]. */
data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
)

/** Banco de preguntas del minijuego de trivia. */
val TRIVIA_QUESTIONS = listOf(
    Question(
        text = "¿Qué símbolo separa el usuario del dominio en un email?",
        options = listOf("#", "@", "&"),
        correctIndex = 1,
    ),
    Question(
        text = "¿Cuál de estos es un dominio válido?",
        options = listOf("gmail..com", "mi correo.com", "ejemplo.com"),
        correctIndex = 2,
    ),
    Question(
        text = "¿Puede un email contener números?",
        options = listOf("Sí", "No"),
        correctIndex = 0,
    ),
)
