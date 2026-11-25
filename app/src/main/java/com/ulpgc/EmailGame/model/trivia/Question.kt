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

/**
 * Crea una pregunta a partir de los datos de Firestore (colección triviaQuestions), o null si
 * están mal escritos: así una pregunta con errores se salta en vez de romper el juego.
 *
 * - Si falta el texto en un idioma, se usa el del otro (también en las respuestas).
 * - [correctNumber] es la respuesta correcta empezando en 1 (1 = la primera).
 * - Hacen falta entre 2 y 6 respuestas, ninguna vacía.
 */
fun questionFromCloud(
    questionEs: String?,
    questionEn: String?,
    optionsEs: List<String>,
    optionsEn: List<String>,
    correctNumber: Int?,
): Question? {
    val es = questionEs?.trim().orEmpty()
    val en = questionEn?.trim().orEmpty()
    if (es.isEmpty() && en.isEmpty()) return null

    // Las respuestas en inglés son opcionales: si no están (o no son las mismas), se usan las de español
    val optEs = optionsEs.map { it.trim() }
    val optEn = optionsEn.map { it.trim() }.takeIf { it.size == optEs.size } ?: optEs
    if (optEs.size !in 2..6 || optEs.any { it.isEmpty() } || optEn.any { it.isEmpty() }) return null
    if (correctNumber == null || correctNumber !in 1..optEs.size) return null

    return Question(
        text = LocalizedText(es = es.ifEmpty { en }, en = en.ifEmpty { es }),
        options = optEs.zip(optEn) { e, n -> LocalizedText(es = e, en = n) },
        correctIndex = correctNumber - 1,
    )
}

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
