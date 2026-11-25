package com.ulpgc.EmailGame.view.minigames.minesweeper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.minesweeper.Cell
import com.ulpgc.EmailGame.model.minesweeper.MinesweeperStatus
import com.ulpgc.EmailGame.view.minigames.GameOverPanel
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.SuccessGreen
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.viewmodel.MinesweeperViewModel

/** Color de cada número (1 a 8), pensados para el fondo oscuro. */
private val NumberColors = listOf(
    Color(0xFF60A5FA), Color(0xFF4ADE80), Color(0xFFFF6B81), Color(0xFFC084FC),
    Color(0xFFFBBF24), Color(0xFF22D3EE), Color(0xFFF4F2F8), Color(0xFF9C98A8),
)

/** Pantalla del Buscaminas. Solo pinta el estado del ViewModel y le avisa de los toques. */
@Composable
fun MinesweeperScreen(
    onFinish: (score: Int) -> Unit,
    onPlayAgain: (score: Int) -> Unit,
    viewModel: MinesweeperViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        // --- Arriba: minas que quedan, tiempo y modo bandera ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Flag, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp))
            Counter("${state.minesLeft}")
            Spacer(Modifier.width(16.dp))
            Icon(Icons.Outlined.Timer, contentDescription = null, tint = Lavender, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp))
            Counter(stringResource(R.string.trivia_seconds, state.seconds))
            Spacer(Modifier.weight(1f))
            FilterChip(
                selected = state.flagMode,
                onClick = viewModel::onToggleFlagMode,
                enabled = !state.isFinished,
                label = { Text(stringResource(R.string.minesweeper_flag_mode)) },
                leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ErrorRed.copy(alpha = 0.2f),
                    selectedLabelColor = TextPrimary,
                    selectedLeadingIconColor = ErrorRed,
                ),
            )
        }
        Spacer(Modifier.height(16.dp))

        // --- El tablero ---
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            for (row in 0 until state.board.rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (col in 0 until state.board.cols) {
                        CellView(
                            cell = state.board.cell(row, col),
                            onTap = { viewModel.onCellTap(row, col) },
                            onLongPress = { viewModel.onCellLongPress(row, col) },
                            enabled = !state.isFinished,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // --- Abajo: la ayuda o el resultado ---
        if (state.isFinished) {
            val won = state.board.status == MinesweeperStatus.WON
            GameOverPanel(
                message = stringResource(if (won) R.string.minesweeper_won else R.string.minesweeper_lost),
                messageColor = if (won) SuccessGreen else ErrorRed,
                score = state.score,
                onBackToMenu = { onFinish(state.score) },
                onPlayAgain = {
                    onPlayAgain(state.score)
                    viewModel.onPlayAgain()
                },
            )
        } else {
            Text(
                stringResource(R.string.minesweeper_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Counter(text: String) {
    Text(text, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
}

@Composable
private fun CellView(
    cell: Cell,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(6.dp)
    val background = when {
        cell.isRevealed && cell.isMine -> ErrorRed.copy(alpha = 0.35f)
        cell.isRevealed -> Night
        else -> NightBorder // tapadas: más claras, para que se distingan bien de las descubiertas
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .border(1.dp, if (cell.isRevealed) NightSurface else Lavender.copy(alpha = 0.25f), shape)
            .combinedClickable(
                enabled = enabled && !cell.isRevealed,
                onClick = onTap,
                onLongClick = onLongPress,
            ),
    ) {
        when {
            cell.isRevealed && cell.isMine -> Text("💣", fontSize = 16.sp)
            cell.isFlagged -> Icon(Icons.Outlined.Flag, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
            cell.isRevealed && cell.adjacentMines > 0 -> Text(
                "${cell.adjacentMines}",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NumberColors[cell.adjacentMines - 1],
            )
        }
    }
}
