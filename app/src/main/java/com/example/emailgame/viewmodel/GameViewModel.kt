package com.example.emailgame.viewmodel

import androidx.lifecycle.ViewModel
import com.example.emailgame.domain.Rule
import com.example.emailgame.domain.RuleMinLength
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

    // 1. Segunda regla de prueba rápida para verificar el desbloqueo
    private val ruleIncludeNumber = object : Rule {
        override val id = 2
        override val description = "Debe incluir al menos un número."
        override fun isValid(text: String) = text.any { it.isDigit() }
    }

    // Colección ordenada con todas las reglas disponibles en el juego
    private val allRulesSequence: List<Rule> = listOf(
        RuleMinLength(),
        ruleIncludeNumber
    )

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