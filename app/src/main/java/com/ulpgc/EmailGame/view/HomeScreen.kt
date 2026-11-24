package com.ulpgc.EmailGame.view

import androidx.compose.ui.res.pluralStringResource
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.viewmodel.HomeUiState
import com.ulpgc.EmailGame.viewmodel.HomeViewModel

/**
 * Pantalla principal ("Jugar"): modo de juego, racha, logo, botón de jugar y reto del día.
 * El pie con las pestañas lo pone AppNavHost, porque lo comparten varias pantallas.
 *
 * @param selectedGameTitle nombre del minijuego seleccionado, que se muestra en grande.
 * @param onPlay se llama al pulsar "Jugar".
 * @param onModeClick se llama al pulsar "Modo Arcade".
 */
@Composable
fun HomeScreen(
    @StringRes selectedGameTitle: Int,
    onPlay: () -> Unit,
    onModeClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Resplandor morado suave detrás del logo
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Violet.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * 0.42f),
                        radius = size.width,
                    )
                )
            },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight) // ocupa toda la pantalla para poder empujar el reto abajo
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            TopRow(streakDays = state.streakDays, onModeClick = onModeClick)

            Spacer(Modifier.height(36.dp))
            Text(
                stringResource(R.string.home_tagline),
                style = MaterialTheme.typography.bodySmall,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
            )
            Text(
                stringResource(selectedGameTitle), // el minijuego seleccionado (p. ej. "EmailG@me")
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 56.sp,
                letterSpacing = (-1.5).sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.slogan),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )

            Logo()

            GradientButton(
                text = stringResource(R.string.home_play),
                icon = Icons.Outlined.PlayArrow,
                onClick = onPlay,
                height = 64.dp,
                textStyle = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.home_play_caption),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Spacer(Modifier.weight(1f).heightIn(min = 32.dp))
            DailyChallengeCard(state)
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** Arriba: botón del modo de juego (izquierda) y racha de días (derecha). */
@Composable
private fun TopRow(streakDays: Int, onModeClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onModeClick)
                .padding(vertical = 6.dp, horizontal = 4.dp),
        ) {
            Icon(Icons.Outlined.GridView, contentDescription = null, tint = Lavender, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.home_mode_arcade),
                color = Lavender,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Lavender, modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.weight(1f))

        // Racha de días seguidos jugando
        Surface(
            shape = RoundedCornerShape(50),
            color = NightSurface,
            border = BorderStroke(1.dp, NightBorder),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(Icons.Outlined.Bolt, contentDescription = null, tint = Lavender, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    pluralStringResource(R.plurals.streak_days, streakDays, streakDays),
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Logo grande con unos destellos alrededor. */
@Composable
private fun Logo() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(320.dp),
        )
        Sparkle(size = 14.dp, modifier = Modifier.offset(x = (-120).dp, y = (-50).dp))
        Sparkle(size = 9.dp, modifier = Modifier.offset(x = 110.dp, y = 70.dp))
    }
}

/** Pequeña estrella de cuatro puntas dibujada a mano. */
@Composable
private fun Sparkle(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val c = this.size.width / 2
        val i = c * 0.25f // lo estrecho que es el centro
        val star = Path().apply {
            moveTo(c, 0f)
            lineTo(c + i, c - i); lineTo(2 * c, c); lineTo(c + i, c + i)
            lineTo(c, 2 * c)
            lineTo(c - i, c + i); lineTo(0f, c); lineTo(c - i, c - i)
            close()
        }
        drawPath(star, color = Lavender, style = Stroke(width = 1.5.dp.toPx()))
    }
}

@Composable
private fun DailyChallengeCard(state: HomeUiState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NightSurface.copy(alpha = 0.7f))
            .border(1.dp, NightBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NightBorder),
        ) {
            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Lavender, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.home_daily_challenge),
                    color = Lavender,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.home_hours_left, state.challengeHoursLeft),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(stringResource(state.challenge.title), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.home_challenge_reward, state.challenge.points),
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
