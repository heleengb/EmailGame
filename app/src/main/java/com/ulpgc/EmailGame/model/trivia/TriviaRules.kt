package com.ulpgc.EmailGame.model.trivia

/** Reglas del Trivial. */
object TriviaRules {
    /** Preguntas por partida (se eligen al azar del banco de preguntas). */
    const val QUESTIONS_PER_GAME = 10

    /** Tiempo para responder cada pregunta. */
    const val SECONDS_PER_QUESTION = 100

    /**
     * Puntos de una pregunta: los segundos que sobraban al responder, si se acierta.
     * Ej.: acertar con 80 s restantes = 80 puntos. Fallar o quedarse sin tiempo = 0.
     */
    fun pointsFor(isCorrect: Boolean, secondsLeft: Int): Int =
        if (isCorrect) secondsLeft.coerceIn(0, SECONDS_PER_QUESTION) else 0

    /** Las preguntas de una partida: [QUESTIONS_PER_GAME] al azar, sin repetir (o todas si hay menos). */
    fun pickQuestions(bank: List<Question>): List<Question> = bank.shuffled().take(QUESTIONS_PER_GAME)
}
