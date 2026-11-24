package com.ulpgc.EmailGame.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioSettingsTest {

    @Test
    fun toPlayerVolume_extremosYMitad() {
        assertEquals(0f, AudioSettings.toPlayerVolume(0), 0.001f)
        assertEquals(1f, AudioSettings.toPlayerVolume(10), 0.001f)
        assertEquals(0.25f, AudioSettings.toPlayerVolume(5), 0.001f)
    }

    @Test
    fun toPlayerVolume_valoresFueraDeRango() {
        assertEquals(0f, AudioSettings.toPlayerVolume(-3), 0.001f)
        assertEquals(1f, AudioSettings.toPlayerVolume(15), 0.001f)
    }
}
