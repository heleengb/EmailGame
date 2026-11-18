package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.runtime.Composable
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
    override val title = "Crea tu email"
    override val description = "Inventa un correo que cumpla todas las reglas."

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit) {
        EmailGameScreen(onFinish = onFinish)
    }
}
