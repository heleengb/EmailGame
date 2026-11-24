package com.ulpgc.EmailGame.model.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ulpgc.EmailGame.model.AudioSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Archivo de preferencias de la app en el móvil (uno solo para toda la app). */
private val Context.preferences: DataStore<Preferences> by preferencesDataStore(name = "settings")

private val MUSIC_VOLUME = intPreferencesKey("music_volume")
private val EFFECTS_VOLUME = intPreferencesKey("effects_volume")
private val SELECTED_GAME = stringPreferencesKey("selected_game")

/**
 * Preferencias que se guardan EN EL MÓVIL (no en Firebase), con Jetpack DataStore.
 * Son ajustes de este dispositivo: si el usuario cambia de móvil, empiezan de nuevo.
 */
class PreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.preferences

    /** Volúmenes actuales. Se actualiza solo cada vez que cambian. */
    val audioSettings: Flow<AudioSettings> = dataStore.data.map { prefs ->
        AudioSettings(
            musicVolume = prefs[MUSIC_VOLUME] ?: AudioSettings.DEFAULT_VOLUME,
            effectsVolume = prefs[EFFECTS_VOLUME] ?: AudioSettings.DEFAULT_VOLUME,
        )
    }

    /** id del minijuego elegido en "Modo Arcade", o null si aún no se ha elegido ninguno. */
    val selectedGameId: Flow<String?> = dataStore.data.map { it[SELECTED_GAME] }

    suspend fun setSelectedGameId(gameId: String) {
        dataStore.edit { it[SELECTED_GAME] = gameId }
    }

    suspend fun setMusicVolume(volume: Int) {
        dataStore.edit { it[MUSIC_VOLUME] = volume.coerceIn(0, AudioSettings.MAX_VOLUME) }
    }

    suspend fun setEffectsVolume(volume: Int) {
        dataStore.edit { it[EFFECTS_VOLUME] = volume.coerceIn(0, AudioSettings.MAX_VOLUME) }
    }
}
