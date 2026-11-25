package com.ulpgc.EmailGame.view.minigames.trivia

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.view.theme.TextPrimary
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
    override val categories = setOf(GameCategory.BRAIN, GameCategory.QUICK)
    override val badgeRes = R.string.badge_quick
    override val musicRes = R.raw.trivia_music // en bucle mientras se juega

    /** Un bocadillo de pregunta. */
    @Composable
    override fun CardArt() {
        Icon(
            Icons.Outlined.Quiz,
            contentDescription = null,
            tint = TextPrimary,
            modifier = Modifier.size(72.dp),
        )
    }

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit, onPlayAgain: (score: Int) -> Unit) {
        TriviaScreen(onFinish = onFinish)
    }
}
