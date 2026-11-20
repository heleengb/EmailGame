package com.ulpgc.EmailGame.view.minigames

import androidx.annotation.StringRes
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

    /** Nombre del minijuego (clave de strings.xml). */
    @get:StringRes
    val titleRes: Int

    /** Frase corta que explica de qué va (clave de strings.xml). */
    @get:StringRes
    val descriptionRes: Int

    /**
     * La pantalla del minijuego.
     *
     * @param onFinish llámalo cuando el jugador termine, pasando su puntuación.
     *                 La app se encarga de lo demás (volver al menú, guardar puntos...).
     */
    @Composable
    fun Content(onFinish: (score: Int) -> Unit)
}
