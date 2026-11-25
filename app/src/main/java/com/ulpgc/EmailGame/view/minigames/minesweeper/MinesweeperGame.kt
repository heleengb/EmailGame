package com.ulpgc.EmailGame.view.minigames.minesweeper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.view.minigames.MiniGame
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary

/**
 * "Tarjeta de presentación" del Buscaminas.
 *   - Model:     model/minesweeper/            (tablero, minas y puntos)
 *   - ViewModel: viewmodel/MinesweeperViewModel.kt (tablero actual y reloj)
 *   - View:      view/minigames/minesweeper/   (esta carpeta)
 */
object MinesweeperGame : MiniGame {
    override val id = "minesweeper"
    override val titleRes = R.string.game_minesweeper_title
    override val descriptionRes = R.string.game_minesweeper_description
    override val categories = setOf(GameCategory.CLASSIC, GameCategory.BRAIN)
    override val badgeRes = R.string.badge_classic
    override val musicRes = R.raw.minesweeper_music // en bucle mientras se juega

    /** Un trozo de tablero de 3×3: números, una bandera y casillas tapadas. */
    @Composable
    override fun CardArt() {
        val tiles = listOf("1", "", "2", "", "F", "1", "1", "2", "")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            tiles.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { MiniTile(it) }
                }
            }
        }
    }

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit, onPlayAgain: (score: Int) -> Unit) {
        MinesweeperScreen(onFinish = onFinish, onPlayAgain = onPlayAgain)
    }
}

@Composable
private fun MiniTile(content: String) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(26.dp)
            .clip(shape)
            .background(if (content.isEmpty()) TextPrimary.copy(alpha = 0.25f) else Night)
            .border(1.5.dp, TextPrimary, shape),
    ) {
        when (content) {
            "F" -> Icon(Icons.Outlined.Flag, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
            "" -> Unit
            else -> Text(content, color = TextPrimary, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
