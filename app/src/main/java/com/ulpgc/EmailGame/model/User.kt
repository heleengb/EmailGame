package com.ulpgc.EmailGame.model

/** Un usuario de la app. Se guarda en Firestore en users/{uid}. */
data class User(
    val uid: String,
    val name: String,
    val email: String,
) {
    /** ID corto y legible para mostrar (y en el futuro, para añadir amigos). Ej: "EG-3F9A1C2B" */
    val publicId: String
        get() = "EG-" + uid.take(8).uppercase()
}
