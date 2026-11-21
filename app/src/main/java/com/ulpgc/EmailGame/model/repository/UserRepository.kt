package com.ulpgc.EmailGame.model.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.ulpgc.EmailGame.model.Streak
import com.ulpgc.EmailGame.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/** Perfiles de usuario, racha, puntos y lista de amigos. */
class UserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    /** El usuario con sesión iniciada, o null si no hay sesión o no tiene documento. */
    suspend fun getCurrentUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return getUser(uid)
    }

    suspend fun getUser(uid: String): User? =
        db.collection(USERS).document(uid).get().await().toUser()

    /** Cambia el nombre del usuario con sesión iniciada. */
    suspend fun updateName(name: String) {
        db.collection(USERS).document(myUid())
            .set(mapOf("name" to name), SetOptions.merge()) // solo cambia el nombre
            .await()
    }

    /** Busca un usuario por su email (para añadirlo como amigo). */
    suspend fun findByEmail(email: String): User? =
        db.collection(USERS).whereEqualTo("email", email).limit(1)
            .get().await().documents.firstOrNull()?.toUser()

    /**
     * Añade un amigo a MI lista (users/{yo}/friends/{amigo}).
     * Ojo: es en un solo sentido, como "seguir" en Instagram.
     */
    suspend fun addFriend(friendUid: String) {
        db.collection(USERS).document(myUid()).collection(FRIENDS).document(friendUid)
            .set(mapOf("since" to FieldValue.serverTimestamp())).await()
    }

    suspend fun removeFriend(friendUid: String) {
        db.collection(USERS).document(myUid()).collection(FRIENDS).document(friendUid)
            .delete().await()
    }

    /** uids de mis amigos. */
    suspend fun getFriendIds(): List<String> =
        db.collection(USERS).document(myUid()).collection(FRIENDS)
            .get().await().documents.map { it.id }

    /** Racha del usuario con sesión. Se actualiza sola cada vez que cambia en Firestore. */
    fun observeStreak(): Flow<Streak> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(Streak())
            awaitClose()
            return@callbackFlow
        }
        val registration = db.collection(USERS).document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener // p. ej. justo al cerrar sesión
            trySend(snapshot?.toStreak() ?: Streak())
        }
        awaitClose { registration.remove() }
    }

    /**
     * Apunta una partida terminada: suma un día a la racha y [points] a los puntos
     * de hoy, del mes y totales. Se hace en una transacción para que dos partidas
     * seguidas no se pisen.
     */
    suspend fun recordGamePlayed(points: Int, today: LocalDate = LocalDate.now()) {
        val uid = auth.currentUser?.uid ?: return
        val doc = db.collection(USERS).document(uid)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(doc)
            val streak = snapshot.toStreak().afterPlaying(today)
            val stats = snapshot.toPlayerStats().afterPlaying(points, today)
            transaction.set(
                doc,
                mapOf(
                    STREAK_DAYS to streak.days,
                    STREAK_LAST_PLAYED to streak.lastPlayed.toString(), // "2026-11-18"
                    TOTAL_POINTS to stats.totalPoints,
                    DAY_KEY to stats.dayKey,
                    DAY_POINTS to stats.dayPoints,
                    MONTH_KEY to stats.monthKey,
                    MONTH_POINTS to stats.monthPoints,
                ),
                SetOptions.merge(), // solo cambia estos campos, no borra el resto del documento
            )
        }.await()
    }

    private fun myUid(): String =
        auth.currentUser?.uid ?: error("No hay sesión iniciada")
}
