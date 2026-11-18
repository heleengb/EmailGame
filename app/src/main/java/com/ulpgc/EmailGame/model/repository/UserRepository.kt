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

/** Perfiles de usuario, racha de días y lista de amigos. */
class UserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun getUser(uid: String): User? =
        db.collection(USERS).document(uid).get().await().toUser()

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

    /** Apunta que el usuario ha jugado hoy y actualiza su racha. */
    suspend fun recordPlayToday(today: LocalDate = LocalDate.now()) {
        val uid = auth.currentUser?.uid ?: return
        val doc = db.collection(USERS).document(uid)

        val current = doc.get().await().toStreak()
        val updated = current.afterPlaying(today)
        if (updated == current) return // ya había jugado hoy

        doc.set(
            mapOf(
                STREAK_DAYS to updated.days,
                STREAK_LAST_PLAYED to updated.lastPlayed.toString(), // "2026-11-17"
            ),
            SetOptions.merge(), // solo cambia estos campos, no borra el resto del documento
        ).await()
    }

    private fun myUid(): String =
        auth.currentUser?.uid ?: error("No hay sesión iniciada")
}

/** Convierte un documento de Firestore en un User (null si no existe). */
private fun DocumentSnapshot.toUser(): User? {
    if (!exists()) return null
    return User(
        uid = id,
        name = getString("name").orEmpty(),
        email = getString("email").orEmpty(),
    )
}

private const val STREAK_DAYS = "streakDays"
private const val STREAK_LAST_PLAYED = "streakLastPlayed"

/** Lee la racha de un documento users/{uid}. Si no tiene, devuelve una racha vacía. */
private fun DocumentSnapshot.toStreak(): Streak = Streak(
    days = (getLong(STREAK_DAYS) ?: 0L).toInt(),
    lastPlayed = getString(STREAK_LAST_PLAYED)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
)
