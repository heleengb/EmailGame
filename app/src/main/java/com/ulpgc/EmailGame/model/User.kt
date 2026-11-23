package com.ulpgc.EmailGame.model

/** Un usuario de la app. Se guarda en Firestore en users/{uid}. */
data class User(
    val uid: String,
    val name: String,
    val email: String,
) {
    /** ID corto y legible para mostrar (y en el futuro, para añadir amigos). Ej: "EG-3F9A1C2B" */
    val publicId: String
        get() = publicIdOf(uid)

    companion object {
        private const val PUBLIC_ID_PREFIX = "EG-"
        private const val PUBLIC_ID_LENGTH = 8

        /** El ID público que le corresponde a un uid. Ej: "abcd1234xyz" -> "EG-ABCD1234" */
        fun publicIdOf(uid: String): String = PUBLIC_ID_PREFIX + uid.take(PUBLIC_ID_LENGTH).uppercase()

        /**
         * Convierte lo que escribe el usuario en un ID con el formato correcto, o null si no lo es.
         * Acepta minúsculas, espacios y escribirlo sin el "EG-": " eg-llmn0bmz", "LLMN0BMZ" -> "EG-LLMN0BMZ"
         */
        fun normalizePublicId(input: String): String? {
            val code = input.trim().uppercase().removePrefix(PUBLIC_ID_PREFIX)
            val isValid = code.length == PUBLIC_ID_LENGTH && code.all { it.isLetterOrDigit() }
            return if (isValid) PUBLIC_ID_PREFIX + code else null
        }

        const val NAME_MIN_LENGTH = 4
        const val NAME_MAX_LENGTH = 16

        /** Limpia un nombre escrito por el usuario (quita espacios al principio y al final). */
        fun cleanName(name: String): String = name.trim()

        /** true si el nombre (ya limpio) cumple las reglas: entre 4 y 16 caracteres. */
        fun isValidName(name: String): Boolean = name.length in NAME_MIN_LENGTH..NAME_MAX_LENGTH
    }
}
