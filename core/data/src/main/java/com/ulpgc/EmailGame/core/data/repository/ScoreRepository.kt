package com.ulpgc.EmailGame.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.EmailGame.core.data.model.Score
import kotlinx.coroutines.tasks.await

/** Puntuaciones: guardar la mejor de cada juego y sacar rankings. */
class ScoreRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    /**
     * Guarda la puntuación solo si es mejor que la que ya había.
     * Si no hay sesión iniciada no hace nada.
     */
    suspend fun saveScore(gameId: String, points: Int) {
        val uid = auth.currentUser?.uid ?: return
        val doc = db.collection(SCORES).document("${uid}_$gameId")

        val previous = doc.get().await().getLong("points")
        if (previous != null && previous >= points) return

        doc.set(
            mapOf(
                "uid" to uid,
                "gameId" to gameId,
                "points" to points,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    /**
     * Ranking de un juego entre los usuarios indicados (p. ej. yo + mis amigos),
     * de mayor a menor puntuación.
     */
    suspend fun getRanking(gameId: String, uids: List<String>): List<Score> =
        uids.distinct()
            .chunked(30) // Firestore permite como máximo 30 valores en un "whereIn"
            .flatMap { chunk ->
                db.collection(SCORES)
                    .whereEqualTo("gameId", gameId)
                    .whereIn("uid", chunk)
                    .get().await().documents
                    .map { doc ->
                        Score(
                            uid = doc.getString("uid").orEmpty(),
                            gameId = gameId,
                            points = (doc.getLong("points") ?: 0L).toInt(),
                        )
                    }
            }
            .sortedByDescending { it.points }
}
