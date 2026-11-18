package com.ulpgc.EmailGame.model.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Registro, inicio y cierre de sesión.
 *
 * login() y register() devuelven un Result:
 *  - éxito  -> Result.success(Unit)
 *  - fallo  -> Result.failure(...) con un mensaje en español listo para mostrar
 *              (result.exceptionOrNull()?.message)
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
    suspend fun register(name: String, email: String, password: String): Result<Unit> = authCall {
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

    suspend fun login(email: String, password: String): Result<Unit> = authCall {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    /**
     * Envía un correo para restablecer la contraseña.
     * Por seguridad, Firebase no dice si el email existe: siempre "va bien".
     */
    suspend fun sendPasswordReset(email: String): Result<Unit> = authCall {
        auth.sendPasswordResetEmail(email).await()
    }

    fun logout() {
        auth.signOut()
    }

    /** Ejecuta [block] y convierte cualquier error de Firebase en un mensaje comprensible. */
    private inline fun authCall(block: () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e // la corrutina se canceló (p. ej. se cerró la pantalla): no es un error
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage(), e))
        }
}

private fun Exception.toUserMessage(): String = when (this) {
    is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres."
    is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese email."
    is FirebaseAuthInvalidUserException -> "No existe ninguna cuenta con ese email."
    is FirebaseAuthInvalidCredentialsException -> "Email o contraseña incorrectos."
    is FirebaseNetworkException -> "Sin conexión a internet."
    is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera un momento y vuelve a probar."
    else -> "Algo ha salido mal. Inténtalo de nuevo."
}
