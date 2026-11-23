package com.ulpgc.EmailGame.model.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.EmailGame.model.FriendRequest
import com.ulpgc.EmailGame.model.SendRequestResult
import com.ulpgc.EmailGame.model.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.tasks.await

/**
 * Amistades con solicitud (como Facebook):
 *  1. Yo envío una solicitud      -> friendRequests/{yo}_{él}
 *  2. Él la acepta                -> users/{yo}/friends/{él} y users/{él}/friends/{yo}, y se borra la solicitud
 *     o la rechaza / yo la cancelo -> se borra la solicitud
 *
 * Las reglas de seguridad de Firestore comprueban que nadie se añada como amigo sin solicitud.
 */
class FriendRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private fun myUid(): String = auth.currentUser?.uid ?: error("No hay sesión iniciada")
    private fun requestRef(fromUid: String, toUid: String) =
        db.collection(FRIEND_REQUESTS).document(FriendRequest.idOf(fromUid, toUid))
    private fun friendRef(ownerUid: String, friendUid: String) =
        db.collection(USERS).document(ownerUid).collection(FRIENDS).document(friendUid)

    /** Envía una solicitud al jugador con ese ID público (lo que escriba el usuario, p. ej. "eg-llmn0bmz"). */
    suspend fun sendRequest(input: String): SendRequestResult {
        val me = myUid()
        val publicId = User.normalizePublicId(input) ?: return SendRequestResult.INVALID_ID

        val target = db.collection(USERS).whereEqualTo(PUBLIC_ID, publicId).limit(1)
            .get().await().documents.firstOrNull()?.toUser()
            ?: return SendRequestResult.NOT_FOUND
        if (target.uid == me) return SendRequestResult.IS_YOURSELF
        if (friendRef(me, target.uid).get().await().exists()) return SendRequestResult.ALREADY_FRIENDS

        // Si él ya me había enviado una, no hace falta otra: la acepto directamente
        requestRef(target.uid, me).get().await().toFriendRequest()?.let { theirs ->
            accept(theirs)
            return SendRequestResult.ACCEPTED
        }

        val mine = requestRef(me, target.uid)
        if (mine.get().await().exists()) return SendRequestResult.ALREADY_SENT

        val myself = db.collection(USERS).document(me).get().await().toUser()
        mine.set(
            mapOf(
                "from" to me,
                "fromName" to myself?.name.orEmpty(),
                "fromPublicId" to User.publicIdOf(me),
                "to" to target.uid,
                "toName" to target.name,
                "toPublicId" to target.publicId,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        return SendRequestResult.SENT
    }

    /** Mis amigos (con su nombre e ID), ordenados por nombre. Se actualiza sola al añadir o quitar uno. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeFriends(): Flow<List<User>> = observeFriendIds().mapLatest { ids -> getUsers(ids) }

    private fun observeFriendIds(): Flow<List<String>> = callbackFlow {
        val registration = db.collection(USERS).document(myUid()).collection(FRIENDS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.documents.orEmpty().map { it.id })
            }
        awaitClose { registration.remove() }
    }

    /** Perfiles de varios usuarios a la vez (de 30 en 30, el máximo de Firestore por consulta). */
    private suspend fun getUsers(uids: List<String>): List<User> =
        uids.chunked(30).flatMap { chunk ->
            db.collection(USERS).whereIn(FieldPath.documentId(), chunk)
                .get().await().documents.mapNotNull { it.toUser() }
        }.sortedBy { it.name.lowercase() }

    /** Solicitudes que me han enviado y aún no he contestado. Se actualiza sola. */
    fun observeIncomingRequests(): Flow<List<FriendRequest>> = observeRequests(field = "to")

    /** Solicitudes que he enviado yo y siguen pendientes. Se actualiza sola. */
    fun observeOutgoingRequests(): Flow<List<FriendRequest>> = observeRequests(field = "from")

    private fun observeRequests(field: String): Flow<List<FriendRequest>> = callbackFlow {
        val registration = db.collection(FRIEND_REQUESTS)
            .whereEqualTo(field, myUid())
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener // p. ej. justo al cerrar sesión
                trySend(snapshot?.documents.orEmpty().mapNotNull { it.toFriendRequest() })
            }
        awaitClose { registration.remove() }
    }

    /** Acepta una solicitud: los dos pasan a ser amigos y la solicitud desaparece. */
    suspend fun accept(request: FriendRequest) {
        val since = mapOf("since" to FieldValue.serverTimestamp())
        db.batch().apply { // todo a la vez: o se hace todo o no se hace nada
            set(friendRef(request.toUid, request.fromUid), since)
            set(friendRef(request.fromUid, request.toUid), since)
            delete(requestRef(request.fromUid, request.toUid))
        }.commit().await()
    }

    /** Rechaza una solicitud recibida o cancela una enviada (se borra sin más). */
    suspend fun deleteRequest(request: FriendRequest) {
        requestRef(request.fromUid, request.toUid).delete().await()
    }

    /** Deja de ser amigo de alguien (desaparece de la lista de los dos). */
    suspend fun removeFriend(friendUid: String) {
        val me = myUid()
        db.batch().apply {
            delete(friendRef(me, friendUid))
            delete(friendRef(friendUid, me))
        }.commit().await()
    }
}

/** Convierte un documento de friendRequests en un FriendRequest (null si no existe). */
private fun DocumentSnapshot.toFriendRequest(): FriendRequest? {
    if (!exists()) return null
    return FriendRequest(
        fromUid = getString("from") ?: return null,
        fromName = getString("fromName").orEmpty(),
        fromPublicId = getString("fromPublicId").orEmpty(),
        toUid = getString("to") ?: return null,
        toName = getString("toName").orEmpty(),
        toPublicId = getString("toPublicId").orEmpty(),
    )
}
