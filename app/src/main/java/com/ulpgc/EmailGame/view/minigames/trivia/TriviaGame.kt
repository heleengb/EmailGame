package com.ulpgc.EmailGame.view.minigames.trivia

import androidx.compose.runtime.Composable
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.minigames.MiniGame

/**
 * "Tarjeta de presentación" del minijuego: cumple el contrato MiniGame.
 *
 * Cada minijuego tiene sus tres partes:
 *   - Model:     model/trivia/       (las preguntas)
 *   - ViewModel: viewmodel/TriviaViewModel.kt (pregunta actual y puntuación)
 *   - View:      view/minigames/trivia/       (esta carpeta: pantalla)
 */
object TriviaGame : MiniGame {
    override val id = "trivia"
    override val titleRes = R.string.game_trivia_title
    override val descriptionRes = R.string.game_trivia_description

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit) {
        TriviaScreen(onFinish = onFinish)
    }
}
