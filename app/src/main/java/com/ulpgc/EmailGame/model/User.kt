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

    companion object {
        const val NAME_MIN_LENGTH = 4
        const val NAME_MAX_LENGTH = 16

        /** Limpia un nombre escrito por el usuario (quita espacios al principio y al final). */
        fun cleanName(name: String): String = name.trim()

        /** true si el nombre (ya limpio) cumple las reglas: entre 4 y 16 caracteres. */
        fun isValidName(name: String): Boolean = name.length in NAME_MIN_LENGTH..NAME_MAX_LENGTH
    }
}
