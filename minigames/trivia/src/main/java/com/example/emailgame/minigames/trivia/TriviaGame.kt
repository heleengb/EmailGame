package com.example.emailgame.minigames.trivia

import androidx.compose.runtime.Composable
import com.example.emailgame.core.common.minigame.MiniGame

/**
 * "Tarjeta de presentación" del minijuego: cumple el contrato MiniGame.
 *
 * Esto es lo ÚNICO que el resto de la app ve de este minijuego.
 * Todo lo demás (preguntas, pantallas...) es interno y puedes cambiarlo
 * sin miedo a romper nada fuera de esta carpeta.
 *
 * PLANTILLA: para crear un minijuego nuevo, copia la carpeta minigames/trivia
 * entera, renómbrala y cambia el package, el id, el título y la pantalla.
 */
object TriviaGame : MiniGame {
    override val id = "trivia"
    override val title = "Trivia del email"
    override val description = "¿Cuánto sabes sobre el correo electrónico?"

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit) {
        TriviaScreen(onFinish = onFinish)
    }
}
