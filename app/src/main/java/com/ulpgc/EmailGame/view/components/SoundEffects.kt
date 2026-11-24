package com.ulpgc.EmailGame.view.components

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ulpgc.EmailGame.model.AudioSettings
import com.ulpgc.EmailGame.model.repository.PreferencesRepository
import kotlinx.coroutines.flow.first

/**
 * Reproduce [soundRes] (un archivo de res/raw) cada vez que [condition] pasa de false a true.
 * Respeta el volumen de efectos de Ajustes → Sonidos.
 */
@Composable
fun PlaySoundWhenTrue(condition: Boolean, @RawRes soundRes: Int) {
    val context = LocalContext.current
    // rememberSaveable: al girar el móvil no vuelve a sonar
    var wasTrue by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(condition) {
        if (condition && !wasTrue) playSound(context, soundRes)
        wasTrue = condition
    }
}

private suspend fun playSound(context: Context, @RawRes soundRes: Int) {
    val settings = PreferencesRepository(context).audioSettings.first()
    val volume = AudioSettings.toPlayerVolume(settings.effectsVolume) // misma escala que la música
    if (volume <= 0f) return

    MediaPlayer.create(context, soundRes)?.apply {
        setVolume(volume, volume)
        setOnCompletionListener { it.release() } // libera el reproductor al acabar
        start()
    }
}
