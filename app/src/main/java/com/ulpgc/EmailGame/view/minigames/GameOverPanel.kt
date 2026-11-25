package com.ulpgc.EmailGame.view.minigames

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary

/**
 * Final de partida para los minijuegos: un mensaje, los puntos y dos botones.
 * Los dos guardan la puntuación: "Jugar otra vez" empieza otra partida y "Volver al menú" sale.
 */
@Composable
fun GameOverPanel(
    message: String,
    messageColor: Color,
    score: Int,
    onBackToMenu: () -> Unit,
    onPlayAgain: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            message,
            style = MaterialTheme.typography.titleLarge,
            color = messageColor,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "$score",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            color = Lavender,
        )
        Text(
            stringResource(R.string.trivia_points_label),
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
        )
        Spacer(Modifier.height(16.dp))
        GradientButton(
            text = stringResource(R.string.game_play_again),
            onClick = onPlayAgain,
            icon = Icons.Filled.Replay,
            height = 52.dp,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onBackToMenu,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, NightBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(stringResource(R.string.trivia_back_to_menu), style = MaterialTheme.typography.labelLarge)
        }
    }
}
