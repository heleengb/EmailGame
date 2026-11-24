package com.ulpgc.EmailGame.model.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.ulpgc.EmailGame.model.GameStats
import com.ulpgc.EmailGame.model.RankingEntry
import com.ulpgc.EmailGame.model.RankingPeriod
import com.ulpgc.EmailGame.model.User
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/**
 * Rankings por minijuego: cada juego tiene el suyo en leaderboards/{gameId}/players/{uid}.
 * En cada periodo cuenta la MEJOR partida de cada jugador (no la suma).
 */
class LeaderboardRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private fun players(gameId: String) = db.collection(LEADERBOARDS).document(gameId).collection(PLAYERS)

    /** Apunta una partida de [score] puntos en [gameId]. Solo sube si mejora alguna marca. */
    suspend fun recordScore(gameId: String, score: Int, today: LocalDate = LocalDate.now()) {
        val uid = auth.currentUser?.uid ?: return
        val doc = players(gameId).document(uid)

        db.runTransaction { transaction -> // así dos partidas seguidas no se pisan
            val current = transaction.get(doc).toGameStats()
            val updated = current.afterPlaying(score, today)
            transaction.set(
                doc,
                mapOf(
                    BEST_SCORE to updated.bestScore,
                    DAY_KEY to updated.dayKey,
                    DAY_BEST to updated.dayBest,
                    MONTH_KEY to updated.monthKey,
                    MONTH_BEST to updated.monthBest,
                    UPDATED_AT to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            )
        }.await()
    }

    /**
     * Ranking de [gameId] entre los usuarios indicados (p. ej. yo + mis amigos), de mejor a peor.
     * Incluye a cada uno de ellos, aunque no haya jugado (con 0 puntos).
     */
    suspend fun getRanking(
        gameId: String,
        uids: List<String>,
        period: RankingPeriod,
        today: LocalDate = LocalDate.now(),
    ): List<RankingEntry> {
        val ids = uids.distinct()
        val stats = getDocs(players(gameId), ids).associate { it.id to it.toGameStats() }
        return getUsers(ids)
            .map { user -> RankingEntry(user, stats[user.uid]?.bestFor(period, today) ?: 0) }
            .sortedByDescending { it.points }
    }

    /** Los mejores jugadores de [gameId] en ese periodo, de toda la app (solo los que han jugado). */
    suspend fun getGlobalRanking(
        gameId: String,
        period: RankingPeriod,
        today: LocalDate = LocalDate.now(),
        limit: Int = 50,
    ): List<RankingEntry> {
        val players = players(gameId)
        val query = when (period) {
            // "Hoy" y "este mes": se filtra por la clave y se ordena aquí (así no hacen falta índices)
            RankingPeriod.DAY -> players.whereEqualTo(DAY_KEY, GameStats.dayKeyOf(today)).limit(500)
            RankingPeriod.MONTH -> players.whereEqualTo(MONTH_KEY, GameStats.monthKeyOf(today)).limit(500)
            RankingPeriod.ALL_TIME -> players.orderBy(BEST_SCORE, Query.Direction.DESCENDING).limit(limit.toLong())
        }
        val best = query.get().await().documents
            .map { it.id to it.toGameStats().bestFor(period, today) }
            .filter { (_, points) -> points > 0 }
            .sortedByDescending { (_, points) -> points }
            .take(limit)
        val users = getUsers(best.map { it.first }).associateBy { it.uid }
        return best.mapNotNull { (uid, points) -> users[uid]?.let { RankingEntry(it, points) } }
    }

    /** Perfiles de varios usuarios (de 30 en 30, el máximo de Firestore por consulta). */
    private suspend fun getUsers(uids: List<String>): List<User> =
        getDocs(db.collection(USERS), uids).mapNotNull { it.toUser() }

    private suspend fun getDocs(
        collection: CollectionReference,
        ids: List<String>,
    ): List<DocumentSnapshot> =
        ids.chunked(30).flatMap { chunk ->
            collection.whereIn(FieldPath.documentId(), chunk).get().await().documents
        }
}
