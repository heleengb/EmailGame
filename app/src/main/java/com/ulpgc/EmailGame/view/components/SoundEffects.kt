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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Volumen de los efectos (0–1) para toda la app. Lo pone AppNavHost a partir de AudioViewModel,
 * así cualquier pantalla puede usarlo sin pedírselo a nadie.
 */
val LocalEffectsVolume = staticCompositionLocalOf { 1f }

/**
 * Reproduce [soundRes] (un archivo de res/raw) cada vez que [condition] pasa de false a true.
 * Respeta el volumen de efectos de Ajustes → Sonidos.
 */
@Composable
fun PlaySoundWhenTrue(condition: Boolean, @RawRes soundRes: Int) {
    val context = LocalContext.current
    val volume = LocalEffectsVolume.current
    // rememberSaveable: al girar el móvil no vuelve a sonar
    var wasTrue by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(condition) {
        if (condition && !wasTrue) playSound(context, soundRes, volume)
        wasTrue = condition
    }
}

private fun playSound(context: Context, @RawRes soundRes: Int, volume: Float) {
    if (volume <= 0f) return
    MediaPlayer.create(context, soundRes)?.apply {
        setVolume(volume, volume)
        setOnCompletionListener { it.release() } // libera el reproductor al acabar
        start()
    }
}
