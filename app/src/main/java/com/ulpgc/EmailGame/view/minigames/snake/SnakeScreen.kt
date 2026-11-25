package com.ulpgc.EmailGame.view.minigames.snake

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.snake.Direction
import com.ulpgc.EmailGame.model.snake.SnakeGame
import com.ulpgc.EmailGame.view.minigames.GameOverPanel
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.LavenderLight
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.viewmodel.SnakeViewModel
import kotlin.math.abs

/** Distancia que hay que deslizar el dedo para que cuente como giro. */
private const val SWIPE_THRESHOLD_PX = 40f

/** Pantalla del Snake. Solo pinta el estado del ViewModel y le avisa de los giros. */
@Composable
fun SnakeScreen(
    onFinish: (score: Int) -> Unit,
    onPlayAgain: (score: Int) -> Unit,
    viewModel: SnakeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        // --- Puntos ---
        Text(
            "${state.score}",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = Lavender,
        )
        Spacer(Modifier.height(12.dp))

        // --- El tablero: ocupa el sitio que sobre, sin deformarse ---
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Board(
                game = state.game,
                onSwipe = viewModel::onDirection,
                modifier = Modifier.aspectRatio(state.game.cols.toFloat() / state.game.rows),
            )
        }
        Spacer(Modifier.height(16.dp))

        // --- Abajo: las flechas o el resultado ---
        if (state.isFinished) {
            GameOverPanel(
                message = stringResource(R.string.snake_game_over),
                messageColor = ErrorRed,
                score = state.score,
                onBackToMenu = { onFinish(state.score) },
                onPlayAgain = {
                    onPlayAgain(state.score)
                    viewModel.onPlayAgain()
                },
            )
        } else {
            if (!state.isStarted) {
                Text(
                    stringResource(R.string.snake_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
            }
            DirectionPad(onDirection = viewModel::onDirection)
        }
    }
}

/** El tablero dibujado: casillas, comida y serpiente. Deslizar el dedo encima la gira. */
@Composable
private fun Board(game: SnakeGame, onSwipe: (Direction) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Canvas(
        modifier = modifier
            .clip(shape)
            .background(NightSurface)
            .border(1.dp, NightBorder, shape)
            .pointerInput(Unit) {
                var dragged = Offset.Zero
                detectDragGestures(
                    onDragStart = { dragged = Offset.Zero },
                ) { change, amount ->
                    change.consume()
                    dragged += amount
                    if (abs(dragged.x) > SWIPE_THRESHOLD_PX || abs(dragged.y) > SWIPE_THRESHOLD_PX) {
                        onSwipe(
                            if (abs(dragged.x) > abs(dragged.y)) {
                                if (dragged.x > 0) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (dragged.y > 0) Direction.DOWN else Direction.UP
                            }
                        )
                        dragged = Offset.Zero // así se puede girar varias veces sin levantar el dedo
                    }
                }
            },
    ) {
        val cell = size.width / game.cols
        val gap = cell * 0.08f
        val corner = CornerRadius(cell * 0.25f)

        // Cuadrícula suave
        for (y in 0 until game.rows) {
            for (x in 0 until game.cols) {
                if ((x + y) % 2 == 0) {
                    drawRect(NightBorder.copy(alpha = 0.35f), Offset(x * cell, y * cell), Size(cell, cell))
                }
            }
        }

        // Comida
        game.food?.let {
            drawCircle(ErrorRed, radius = cell * 0.38f, center = Offset((it.x + 0.5f) * cell, (it.y + 0.5f) * cell))
        }

        // Serpiente: la cabeza blanca (para ver hacia dónde va) y el cuerpo a rayas lavanda y violeta
        game.body.forEachIndexed { index, point ->
            val color = when {
                index == 0 -> TextPrimary
                index % 2 == 0 -> LavenderLight
                else -> Violet
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(point.x * cell + gap, point.y * cell + gap),
                size = Size(cell - 2 * gap, cell - 2 * gap),
                cornerRadius = corner,
            )
        }
    }
}

/** Las cuatro flechas en cruz. */
@Composable
private fun DirectionPad(onDirection: (Direction) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PadButton(Icons.Filled.KeyboardArrowUp, R.string.snake_up) { onDirection(Direction.UP) }
        Row(horizontalArrangement = Arrangement.spacedBy(56.dp)) {
            PadButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, R.string.snake_left) { onDirection(Direction.LEFT) }
            PadButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, R.string.snake_right) { onDirection(Direction.RIGHT) }
        }
        PadButton(Icons.Filled.KeyboardArrowDown, R.string.snake_down) { onDirection(Direction.DOWN) }
    }
}

@Composable
private fun PadButton(icon: ImageVector, descriptionRes: Int, onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = NightSurface, contentColor = TextPrimary),
        modifier = Modifier.size(52.dp),
    ) {
        Icon(icon, contentDescription = stringResource(descriptionRes), modifier = Modifier.size(32.dp))
    }
}
