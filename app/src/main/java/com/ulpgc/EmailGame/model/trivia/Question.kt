package com.ulpgc.EmailGame.model.trivia

/** Un texto en los dos idiomas de la app. */
data class LocalizedText(val es: String, val en: String) {
    /** El texto en [languageCode] ("es" o "en"). Cualquier otro idioma usa el inglés (el de por defecto). */
    fun inLanguage(languageCode: String): String = if (languageCode == "es") es else en
}

/** Una pregunta del Trivial. [correctIndex] es la posición de la respuesta buena en [options]. */
data class Question(
    val text: LocalizedText,
    val options: List<LocalizedText>,
    val correctIndex: Int,
)

// --- Funciones para escribir el banco de preguntas (TriviaQuestionBank.kt) de forma cómoda ---

/** Una respuesta posible. Si en inglés es igual (un nombre, un número...), basta con [es]. */
class Option internal constructor(val text: LocalizedText, val isCorrect: Boolean)

/** Una respuesta incorrecta. */
fun option(es: String, en: String = es) = Option(LocalizedText(es, en), isCorrect = false)

/** LA respuesta correcta (como el * del .txt). Cada pregunta debe tener exactamente una. */
fun correct(es: String, en: String = es) = Option(LocalizedText(es, en), isCorrect = true)

/** Una pregunta con su texto en los dos idiomas y sus respuestas, en el orden en que se muestran. */
fun question(es: String, en: String, vararg options: Option): Question {
    val correctCount = options.count { it.isCorrect }
    require(correctCount == 1) { "La pregunta \"$es\" tiene $correctCount respuestas correctas (debe tener 1)" }
    return Question(
        text = LocalizedText(es, en),
        options = options.map { it.text },
        correctIndex = options.indexOfFirst { it.isCorrect },
    )
}
