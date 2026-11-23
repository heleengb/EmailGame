package com.ulpgc.EmailGame.model.repository

import androidx.annotation.StringRes
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.User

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
 *  - fallo  -> Result.failure(AuthException) con la clave del mensaje a mostrar (messageRes)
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
                PUBLIC_ID to User.publicIdOf(uid), // para que otros le encuentren por su ID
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
            Result.failure(AuthException(e.toMessageRes(), e))
        }
}

/**
 * Error de acceso con un mensaje comprensible para el usuario.
 * [messageRes] es la clave del mensaje en strings.xml (así se traduce al idioma de la app).
 */
class AuthException(@StringRes val messageRes: Int, cause: Throwable) : Exception(cause)

/** Traduce los errores técnicos de Firebase a mensajes para el usuario. */
@StringRes
private fun Exception.toMessageRes(): Int = when (this) {
    is FirebaseAuthWeakPasswordException -> R.string.error_weak_password
    is FirebaseAuthUserCollisionException -> R.string.error_email_in_use
    is FirebaseAuthInvalidUserException -> R.string.error_user_not_found
    is FirebaseAuthInvalidCredentialsException -> R.string.error_wrong_credentials
    is FirebaseNetworkException -> R.string.error_no_connection
    is FirebaseTooManyRequestsException -> R.string.error_too_many_requests
    else -> R.string.error_generic
}
