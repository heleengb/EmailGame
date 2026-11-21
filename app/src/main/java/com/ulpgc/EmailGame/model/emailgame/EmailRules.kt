package com.ulpgc.EmailGame.model.emailgame

import com.ulpgc.EmailGame.R

// ---------------------------------------------------------------
// TODAS LAS REGLAS DEL JUEGO
// Cada "object" es una regla. Su texto está en res/values*/strings.xml.
// Para añadir una nueva, copia una de
// estas, cambia el id, la descripción y la condición, y añádela a
// ALL_RULES (abajo del todo).
// ---------------------------------------------------------------

object RuleMinLength : Rule {
    override val id = 1
    override val descriptionRes = R.string.rule_min_length
    override fun isValid(text: String) = text.length >= 8
}

object RuleIncludeNumber : Rule {
    override val id = 2
    override val descriptionRes = R.string.rule_number
    override fun isValid(text: String) = text.any { it.isDigit() }
}

object RuleIncludeUppercase : Rule {
    override val id = 3
    override val descriptionRes = R.string.rule_uppercase
    override fun isValid(text: String) = text.any { it.isUpperCase() }
}

object RuleHasAt : Rule {
    override val id = 4
    override val descriptionRes = R.string.rule_at
    override fun isValid(text: String) = text.count { it == '@' } == 1
}

object RulePolitics : Rule {
    override val id = 5
    override val descriptionRes = R.string.rule_politics
    override fun isValid(text: String) = text.contains("rajoy", ignoreCase = true) 
}

/** Orden en que se van desbloqueando las reglas. */
val ALL_RULES: List<Rule> = listOf(
    RuleMinLength,
    RuleIncludeNumber,
    RuleIncludeUppercase,
    RuleHasAt,
    RulePolitics
)
