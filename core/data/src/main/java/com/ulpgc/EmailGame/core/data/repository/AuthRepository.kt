package com.ulpgc.EmailGame.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Registro, inicio y cierre de sesión.
 *
 * Las funciones "suspend" lanzan una excepción si algo falla
 * (contraseña incorrecta, email ya usado, sin internet...).
 * El ViewModel que las llame debe capturarla para mostrar el error.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    /** uid del usuario con sesión iniciada, o null si no hay sesión. */
    val currentUserId: String?
        get() = auth.currentUser?.uid

    /** Emite true/false cada vez que se inicia o cierra sesión. */
    val isLoggedIn: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /** Crea la cuenta y su documento en users/{uid}. */
    suspend fun register(name: String, email: String, password: String) {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = requireNotNull(result.user).uid
        db.collection(USERS).document(uid).set(
            mapOf(
                "name" to name,
                "email" to email,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    fun logout() {
        auth.signOut()
    }
}
