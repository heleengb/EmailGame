package com.ulpgc.EmailGame.model

/**
 * Una solicitud de amistad pendiente. Se guarda en Firestore en friendRequests/{fromUid}_{toUid}.
 * Lleva también el nombre y el ID público de los dos, para poder mostrarla sin más consultas.
 */
data class FriendRequest(
    val fromUid: String,
    val fromName: String,
    val fromPublicId: String,
    val toUid: String,
    val toName: String,
    val toPublicId: String,
) {
    val id: String get() = idOf(fromUid, toUid)

    companion object {
        /** ID del documento: "deQuién_aQuién". Así no puede haber dos solicitudes iguales. */
        fun idOf(fromUid: String, toUid: String): String = "${fromUid}_$toUid"
    }
}

/** Qué ha pasado al intentar enviar una solicitud de amistad. */
enum class SendRequestResult {
    /** Solicitud enviada: falta que el otro la acepte. */
    SENT,
    /** El otro ya te había enviado una, así que se ha aceptado: ya sois amigos. */
    ACCEPTED,
    /** El texto no tiene formato de ID (EG- + 8 letras o números). */
    INVALID_ID,
    /** No existe ningún jugador con ese ID. */
    NOT_FOUND,
    /** Es tu propio ID. */
    IS_YOURSELF,
    ALREADY_FRIENDS,
    ALREADY_SENT,
}
