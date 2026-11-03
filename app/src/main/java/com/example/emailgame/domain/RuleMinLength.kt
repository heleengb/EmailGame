package com.example.emailgame.domain

class RuleMinLength : Rule {
    override val id = 1
    override val description = "Tu correo debe tener al menos 8 caracteres."
    override fun isValid(text: String): Boolean = text.length >= 8
}