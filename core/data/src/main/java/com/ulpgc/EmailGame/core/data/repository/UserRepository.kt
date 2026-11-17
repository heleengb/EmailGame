package com.ulpgc.EmailGame.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.EmailGame.core.data.model.User
import kotlinx.coroutines.tasks.await

/** Perfiles de usuario y lista de amigos. */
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
