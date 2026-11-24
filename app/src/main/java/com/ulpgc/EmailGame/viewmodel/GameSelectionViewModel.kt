package com.ulpgc.EmailGame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.model.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * El minijuego seleccionado en "Modo Arcade" (lo usan la pantalla Jugar y el catálogo)
 * y el filtro de categoría del catálogo.
 *
 * La selección se guarda en el móvil: al volver a abrir la app sigue elegido el mismo juego.
 */
class GameSelectionViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application)

    /** id del juego seleccionado, o null si nunca se ha elegido (entonces se usa el primero). */
    val selectedGameId: StateFlow<String?> = preferencesRepository.selectedGameId
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _category = MutableStateFlow<GameCategory?>(null)

    /** Categoría filtrada en el catálogo (null = sin filtro). */
    val category: StateFlow<GameCategory?> = _category.asStateFlow()

    fun onCategoryChange(category: GameCategory?) {
        _category.value = category
    }

    fun onSelectGame(gameId: String) {
        viewModelScope.launch { preferencesRepository.setSelectedGameId(gameId) }
    }
}
