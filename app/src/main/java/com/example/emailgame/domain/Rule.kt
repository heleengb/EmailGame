package com.example.emailgame.domain

interface Rule {
    val id: Int
    val description: String
    fun isValid(text: String): Boolean
}