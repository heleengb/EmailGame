package com.ulpgc.EmailGame.model.repository

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ulpgc.EmailGame.model.PlayerStats
import com.ulpgc.EmailGame.model.RankingEntry
import com.ulpgc.EmailGame.model.RankingPeriod
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/** Rankings de puntos: entre amigos o global. */
class RankingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    /**
     * Ranking de los usuarios indicados (p. ej. yo + mis amigos), de más a menos puntos.
     * Incluye a todos, aunque tengan 0 puntos en ese periodo.
     */
    suspend fun getRanking(
        uids: List<String>,
        period: RankingPeriod,
        today: LocalDate = LocalDate.now(),
    ): List<RankingEntry> =
        uids.distinct()
            .chunked(30) // Firestore permite como máximo 30 valores en un "whereIn"
            .flatMap { chunk ->
                db.collection(USERS)
                    .whereIn(FieldPath.documentId(), chunk)
                    .get().await().documents
                    .mapNotNull { doc ->
                        val user = doc.toUser() ?: return@mapNotNull null
                        RankingEntry(user, doc.toPlayerStats().pointsFor(period, today))
                    }
            }
            .sortedByDescending { it.points }

    /** Los mejores jugadores de toda la app en ese periodo (solo los que tienen puntos). */
    suspend fun getGlobalRanking(
        period: RankingPeriod,
        today: LocalDate = LocalDate.now(),
        limit: Long = 50,
    ): List<RankingEntry> {
        val users = db.collection(USERS)
        val query = when (period) {
            // Para "hoy" y "este mes" se filtra por la clave y se ordena aquí,
            // así no hace falta crear índices compuestos en Firestore.
            RankingPeriod.DAY -> users.whereEqualTo(DAY_KEY, PlayerStats.dayKeyOf(today)).limit(500)
            RankingPeriod.MONTH -> users.whereEqualTo(MONTH_KEY, PlayerStats.monthKeyOf(today)).limit(500)
            RankingPeriod.ALL_TIME -> users.orderBy(TOTAL_POINTS, Query.Direction.DESCENDING).limit(limit)
        }
        return query.get().await().documents
            .mapNotNull { doc ->
                val user = doc.toUser() ?: return@mapNotNull null
                RankingEntry(user, doc.toPlayerStats().pointsFor(period, today))
            }
            .filter { it.points > 0 }
            .sortedByDescending { it.points }
            .take(limit.toInt())
    }
}
