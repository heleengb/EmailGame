package com.example.emailgame.core.common.minigame

import androidx.compose.runtime.Composable

/**
 * El "contrato" que TODOS los minijuegos deben cumplir.
 *
 * Una interfaz es como una plantilla: dice QUÉ debe tener un minijuego,
 * pero no CÓMO lo hace. Cada minijuego lo hace a su manera.
 *
 * Gracias a esto, el menú y la app pueden mostrar y lanzar cualquier
 * minijuego sin saber nada de cómo funciona por dentro.
 */
interface MiniGame {

    /** Identificador único, sin espacios. Ej: "trivia" */
    val id: String

    /** Nombre que se muestra en el menú. Ej: "Trivia del email" */
    val title: String

    /** Frase corta que explica de qué va. */
    val description: String

    /**
     * La pantalla del minijuego.
     *
     * @param onFinish llámalo cuando el jugador termine, pasando su puntuación.
     *                 La app se encarga de lo demás (volver al menú, guardar puntos...).
     */
    @Composable
    fun Content(onFinish: (score: Int) -> Unit)
}
