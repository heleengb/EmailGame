package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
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
    override val categories = setOf(GameCategory.BRAIN)
    override val badgeRes = R.string.badge_brain

    /** Tres fichas con las letras "E", "G" y "@", un poco torcidas. */
    @Composable
    override fun CardArt() {
        Box(modifier = Modifier.size(96.dp)) {
            LetterTile("E", rotation = -12f, modifier = Modifier.align(Alignment.TopStart))
            LetterTile("G", rotation = 10f, modifier = Modifier.align(Alignment.TopEnd).offset(y = 10.dp))
            LetterTile("@", rotation = -4f, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit, onPlayAgain: (score: Int) -> Unit) {
        EmailGameScreen(onFinish = onFinish)
    }
}

/** Una ficha cuadrada con una letra, como las del dibujo del catálogo. */
@Composable
private fun LetterTile(letter: String, rotation: Float, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .rotate(rotation)
            .clip(shape)
            .background(Night)
            .border(2.dp, TextPrimary, shape),
    ) {
        Text(letter, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary)
    }
}
