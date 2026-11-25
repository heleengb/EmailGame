package com.ulpgc.EmailGame.view.minigames.snake

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.view.minigames.MiniGame
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.TextPrimary

/**
 * "Tarjeta de presentación" del Snake.
 *   - Model:     model/snake/            (serpiente, comida y puntos)
 *   - ViewModel: viewmodel/SnakeViewModel.kt (mueve la serpiente cada pocos milisegundos)
 *   - View:      view/minigames/snake/   (esta carpeta)
 */
object SnakeMiniGame : MiniGame {
    override val id = "snake"
    override val titleRes = R.string.game_snake_title
    override val descriptionRes = R.string.game_snake_description
    override val categories = setOf(GameCategory.CLASSIC, GameCategory.QUICK)
    override val badgeRes = R.string.badge_classic
    override val musicRes = R.raw.snake_music // en bucle mientras se juega

    /** Una serpiente en forma de "S" persiguiendo una manzana. */
    @Composable
    override fun CardArt() {
        Canvas(Modifier.size(96.dp)) {
            val cell = size.width / 6
            // Casillas de la serpiente (x, y) en una rejilla de 6×6, de la cola a la cabeza
            val body = listOf(0 to 4, 1 to 4, 2 to 4, 2 to 3, 2 to 2, 3 to 2, 4 to 2, 4 to 1)
            body.forEachIndexed { index, (x, y) ->
                val gap = cell * 0.1f
                val topLeft = Offset(x * cell + gap, y * cell + gap)
                val tileSize = Size(cell - 2 * gap, cell - 2 * gap)
                val corner = CornerRadius(cell * 0.25f)
                if (index == body.lastIndex) {
                    drawRoundRect(TextPrimary, topLeft, tileSize, corner) // cabeza rellena
                } else {
                    drawRoundRect(TextPrimary, topLeft, tileSize, corner, style = Stroke(width = 2.dp.toPx()))
                }
            }
            drawCircle(ErrorRed, radius = cell * 0.38f, center = Offset(4.5f * cell, 4.5f * cell))
        }
    }

    @Composable
    override fun Content(onFinish: (score: Int) -> Unit, onPlayAgain: (score: Int) -> Unit) {
        SnakeScreen(onFinish = onFinish, onPlayAgain = onPlayAgain)
    }
}
