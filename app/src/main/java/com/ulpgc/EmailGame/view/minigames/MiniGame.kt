package com.ulpgc.EmailGame.view.minigames

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import com.ulpgc.EmailGame.model.GameCategory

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

    /** Categorías en las que aparece en el catálogo de "Modo Arcade". */
    val categories: Set<GameCategory>

    /** Etiqueta pequeña de su tarjeta en el catálogo (p. ej. "Ingenio", "Rápido"). */
    @get:StringRes
    val badgeRes: Int

    /** Dibujo del centro de su tarjeta en el catálogo. */
    @Composable
    fun CardArt()

    /**
     * Música de fondo del minijuego (un archivo de res/raw/), o null para usar la del menú.
     * Suena en bucle mientras se juega.
     */
    @get:RawRes
    val musicRes: Int?
        get() = null

    /**
     * La pantalla del minijuego.
     *
     * @param onFinish llámalo cuando el jugador termine, pasando su puntuación.
     *                 La app se encarga de lo demás (volver al menú, guardar puntos...).
     */
    @Composable
    fun Content(onFinish: (score: Int) -> Unit)
}
