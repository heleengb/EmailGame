package com.example.emailgame.feature.emailgame.rules

// ---------------------------------------------------------------
// TODAS LAS REGLAS DEL JUEGO
// Cada "object" es una regla. Para añadir una nueva, copia una de
// estas, cambia el id, la descripción y la condición, y añádela a
// ALL_RULES (abajo del todo).
// ---------------------------------------------------------------

object RuleMinLength : Rule {
    override val id = 1
    override val description = "Tu correo debe tener al menos 8 caracteres."
    override fun isValid(text: String) = text.length >= 8
}

object RuleIncludeNumber : Rule {
    override val id = 2
    override val description = "Debe incluir al menos un número."
    override fun isValid(text: String) = text.any { it.isDigit() }
}

object RuleIncludeUppercase : Rule {
    override val id = 3
    override val description = "Debe incluir al menos una letra mayúscula."
    override fun isValid(text: String) = text.any { it.isUpperCase() }
}

object RuleHasAt : Rule {
    override val id = 4
    override val description = "Debe contener exactamente una @."
    override fun isValid(text: String) = text.count { it == '@' } == 1
}

/** Orden en que se van desbloqueando las reglas. */
val ALL_RULES: List<Rule> = listOf(
    RuleMinLength,
    RuleIncludeNumber,
    RuleIncludeUppercase,
    RuleHasAt,
)
