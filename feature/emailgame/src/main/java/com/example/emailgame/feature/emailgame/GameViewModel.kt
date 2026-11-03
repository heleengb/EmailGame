package com.example.emailgame.feature.emailgame

import androidx.lifecycle.ViewModel
import com.example.emailgame.feature.emailgame.rules.ALL_RULES
import com.example.emailgame.feature.emailgame.rules.Rule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Modelo de datos para representar cada regla en la UI
data class RuleItem(
    val rule: Rule,
    val isMet: Boolean
)

// Estado global de la pantalla de juego
data class GameUiState(
    val currentText: String = "",
    val activeRules: List<RuleItem> = emptyList(),
    val isGameCompleted: Boolean = false
)

class GameViewModel : ViewModel() {

    // Todas las reglas del juego, en orden (están en rules/EmailRules.kt)
    private val allRulesSequence: List<Rule> = ALL_RULES

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var unlockedRulesCount = 1

    init {
        // Inicializa la validación con el texto vacío
        validateText("")
    }

    fun onTextChanged(newText: String) {
        validateText(newText)
    }

    private fun validateText(text: String) {
        // Evaluamos únicamente las reglas desbloqueadas hasta el momento
        val currentRulesToValidate = allRulesSequence.take(unlockedRulesCount)
        val evaluatedItems = currentRulesToValidate.map { rule ->
            RuleItem(rule = rule, isMet = rule.isValid(text))
        }

        val allCurrentMet = evaluatedItems.all { it.isMet }

        // Si se cumplen todas las activas y quedan reglas por desbloquear, revelamos la siguiente
        if (allCurrentMet && unlockedRulesCount < allRulesSequence.size) {
            unlockedRulesCount++
            validateText(text) // Re-evaluamos incluyendo la nueva regla
            return
        }

        _uiState.update { currentState ->
            currentState.copy(
                currentText = text,
                activeRules = evaluatedItems,
                isGameCompleted = unlockedRulesCount == allRulesSequence.size && allCurrentMet
            )
        }
    }
}