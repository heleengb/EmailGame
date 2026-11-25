package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.emailgame.RuleExtra
import com.ulpgc.EmailGame.model.emailgame.RuleGreekLetter
import com.ulpgc.EmailGame.model.emailgame.StringArg
import com.ulpgc.EmailGame.view.components.PlaySoundWhenTrue
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.SuccessGreen
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.viewmodel.EmailGameViewModel
import com.ulpgc.EmailGame.viewmodel.RuleItem

/**
 * Pantalla del juego "crea tu email".
 * @param onFinish se llama al pulsar "Terminar", con la puntuación (los segundos que sobraron en cada reto).
 */
@Composable
fun EmailGameScreen(
    onFinish: (score: Int) -> Unit,
    viewModel: EmailGameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    // Al poner la letra griega (μ) suena su audio
    PlaySoundWhenTrue(
        condition = uiState.activeRules.any { it.rule == RuleGreekLetter && it.isMet },
        soundRes = R.raw.greek_mu,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.email_game_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.email_game_points, uiState.score),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Lavender,
            )
        }

        // Varias líneas: al final el email es largo y hay que poder verlo entero
        OutlinedTextField(
            value = uiState.currentText,
            onValueChange = { viewModel.onTextChanged(it) },
            label = { Text(stringResource(R.string.email_game_hint)) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 5,
            supportingText = { Text(uiState.currentText.codePointCount(0, uiState.currentText.length).toString()) },
        )

        if (uiState.isGameCompleted) {
            Text(
                text = stringResource(R.string.email_game_completed),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            GradientButton(
                text = stringResource(R.string.email_game_finish),
                onClick = { onFinish(uiState.score) },
            )
        }

        Text(
            text = stringResource(R.string.email_game_active_rules, uiState.activeRules.count { it.isMet }, uiState.activeRules.size),
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.activeRules, key = { it.rule.id }) { ruleItem ->
                RuleCard(
                    ruleItem = ruleItem,
                    onRefreshCaptcha = viewModel::onRefreshCaptcha,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
fun RuleCard(
    ruleItem: RuleItem,
    onRefreshCaptcha: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        if (ruleItem.isMet) Color(0xFF15261D) else Color(0xFF2A161B),
        label = "cardBackgroundColor"
    )
    val contentColor by animateColorAsState(
        if (ruleItem.isMet) Color(0xFF6EE7A0) else Color(0xFFFF6B81),
        label = "cardContentColor"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, contentColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (ruleItem.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = contentColor,
                    )
                } else {
                    Icon(
                        imageVector = if (ruleItem.isMet) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = contentColor
                    )
                }
                // Los StringArg (p. ej. los tipos Pokémon) se traducen antes de meterlos en el texto
                val args = ruleItem.descriptionArgs.map { if (it is StringArg) stringResource(it.id) else it }
                Text(
                    text = stringResource(ruleItem.rule.descriptionRes, *args.toTypedArray()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )
                if (!ruleItem.isLoading) RuleClock(ruleItem)
            }

            if (ruleItem.isLoading) {
                Text(
                    text = stringResource(R.string.email_game_loading_rule),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor,
                )
            }

            when (val extra = ruleItem.extra) {
                is RuleExtra.Image -> ZoomablePhoto(url = extra.url, is360 = extra.is360)
                is RuleExtra.Chess -> ChessPuzzleView(extra)
                is RuleExtra.Captcha -> CaptchaBox(code = extra.code, onRefresh = onRefreshCaptcha)
                is RuleExtra.Text -> Text(
                    // Los acertijos vienen de la base de datos en los dos idiomas
                    text = if (stringResource(R.string.content_language) == "es") extra.es else extra.en,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                null -> Unit
            }
        }
    }
}

/**
 * El reloj del reto (a la derecha del texto):
 *  - sin conseguir: los segundos que quedan (en rojo los últimos 10; con 0 s ya no da puntos)
 *  - conseguido: los puntos que dio ("+87").
 */
@Composable
private fun RuleClock(ruleItem: RuleItem) {
    val points = ruleItem.points
    val (text, color) = when {
        points != null -> stringResource(R.string.email_game_rule_points, points) to
            if (points > 0) SuccessGreen else TextSecondary
        else -> stringResource(R.string.trivia_seconds, ruleItem.secondsLeft) to
            if (ruleItem.secondsLeft <= 10) ErrorRed else TextSecondary
    }
    Text(text, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
}
