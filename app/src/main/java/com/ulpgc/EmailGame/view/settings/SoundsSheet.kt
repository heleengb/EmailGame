package com.ulpgc.EmailGame.view.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.AudioSettings
import com.ulpgc.EmailGame.view.components.AppBottomSheet
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import kotlin.math.roundToInt

/** Panel de sonidos: una barra para la música y otra para los efectos (de 0 a 10). */
@Composable
fun SoundsSheet(
    audio: AudioSettings,
    onMusicVolumeChange: (Int) -> Unit,
    onEffectsVolumeChange: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        title = stringResource(R.string.settings_sounds),
        subtitle = stringResource(R.string.sounds_subtitle),
        onDismiss = onDismiss,
    ) {
        VolumeSlider(
            icon = Icons.Outlined.MusicNote,
            label = stringResource(R.string.sounds_music),
            volume = audio.musicVolume,
            onVolumeChange = onMusicVolumeChange,
        )
        Spacer(Modifier.height(20.dp))
        VolumeSlider(
            icon = Icons.AutoMirrored.Outlined.VolumeUp,
            label = stringResource(R.string.sounds_effects),
            volume = audio.effectsVolume,
            onVolumeChange = onEffectsVolumeChange,
        )
        Spacer(Modifier.height(28.dp))
        GradientButton(text = stringResource(R.string.done), onClick = onDismiss)
    }
}

/** Una fila con icono, nombre, número del volumen y la barra debajo. */
@Composable
private fun VolumeSlider(
    icon: ImageVector,
    label: String,
    volume: Int,
    onVolumeChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Lavender, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary, modifier = Modifier.weight(1f))
        Text(
            "$volume",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (volume == 0) TextSecondary else Lavender,
        )
    }
    val sliderState = rememberSliderState(
        value = volume.toFloat(),
        steps = AudioSettings.MAX_VOLUME - 1, // 9 paradas intermedias: 0, 1, 2 ... 10
        trackRange = 0f..AudioSettings.MAX_VOLUME.toFloat(),
    )
    sliderState.value = volume.toFloat() // la barra siempre muestra el volumen guardado
    Slider(
        state = sliderState,
        onValueChange = { onVolumeChange(it.roundToInt()) },
        colors = SliderDefaults.colors(
            thumbColor = Lavender,
            activeTrackColor = Violet,
            inactiveTrackColor = NightBorder,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
        ),
    )
}
