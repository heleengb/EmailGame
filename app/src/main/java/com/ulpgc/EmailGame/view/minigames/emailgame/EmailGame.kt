package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.runtime.Composable
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.minigames.MiniGame

/**
 * "Tarjeta de presentación" del juego "crea tu email": cumple el contrato MiniGame.
 *
 *   - Model:     model/emailgame/           (las reglas)
 *   - ViewModel: viewmodel/EmailGameViewModel.kt
 *   - View:      view/minigames/emailgame/  (esta carpeta)
 */
object EmailGame : MiniGame {
    override val id = "email"
    override val titleRes = R.string.game_email_title
    override val descriptionRes = R.string.game_email_description
    override val musicRes = R.raw.email_game_music // "La pantera", en bucle

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit) {
        EmailGameScreen(onFinish = onFinish)
    }
}
