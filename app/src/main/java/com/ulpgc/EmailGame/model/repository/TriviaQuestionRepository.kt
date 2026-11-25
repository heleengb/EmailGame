package com.ulpgc.EmailGame.model.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.EmailGame.model.trivia.Question
import com.ulpgc.EmailGame.model.trivia.questionFromCloud
import kotlinx.coroutines.tasks.await

/**
 * Preguntas del Trivial guardadas en Firestore (colección triviaQuestions), para poder
 * cambiarlas desde Firebase Console sin sacar una versión nueva de la app.
 *
 * Documento:
 *   { questionEs: "...", questionEn: "...",
 *     optionsEs: ["...", "..."], optionsEn: ["...", "..."],   (optionsEn es opcional)
 *     correct: 2,            (la respuesta correcta empezando en 1)
 *     active: true }         (opcional: false para ocultarla sin borrarla)
 *
 * Las preguntas mal escritas se saltan. Si falla la descarga, lanza una excepción:
 * quien la llama decide qué hacer (el Trivial usa entonces las preguntas de TriviaQuestionBank.kt).
 */
class TriviaQuestionRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun getQuestions(): List<Question> =
        db.collection(TRIVIA_QUESTIONS).get().await().documents
            .filter { it.getBoolean("active") != false }
            .mapNotNull { doc ->
                questionFromCloud(
                    questionEs = doc.getString("questionEs"),
                    questionEn = doc.getString("questionEn"),
                    optionsEs = doc.stringList("optionsEs"),
                    optionsEn = doc.stringList("optionsEn"),
                    correctNumber = doc.getLong("correct")?.toInt(),
                )
            }
}
