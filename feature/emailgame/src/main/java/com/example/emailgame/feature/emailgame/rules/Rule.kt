package com.example.emailgame.feature.emailgame.rules

/**
 * Una regla (acertijo) que el email debe cumplir.
 *
 * Para crear una regla nueva:
 *   1. Crea un "object" que implemente Rule (mira EmailRules.kt).
 *   2. Añádelo a la lista ALL_RULES en el orden en que quieres que aparezca.
 */
interface Rule {
    /** Número único de la regla. No repitas ids. */
    val id: Int

    /** Texto que verá el jugador. */
    val description: String

    /** Devuelve true si el texto cumple la regla. */
    fun isValid(text: String): Boolean
}
