package com.example.emailgame

import com.example.emailgame.core.common.minigame.MiniGame
import com.example.emailgame.minigames.trivia.TriviaGame

/**
 * LISTA DE MINIJUEGOS DE LA APP.
 *
 * Es el único sitio del código donde se nombra cada minijuego.
 *  - Para AÑADIR uno: añádelo a esta lista (y su módulo en settings.gradle.kts
 *    y app/build.gradle.kts).
 *  - Para QUITAR uno: bórralo de aquí, de esos dos archivos y borra su carpeta.
 */
val allMiniGames: List<MiniGame> = listOf(
    TriviaGame,
)
