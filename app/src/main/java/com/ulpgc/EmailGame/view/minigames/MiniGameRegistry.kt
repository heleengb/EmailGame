package com.ulpgc.EmailGame.view.minigames

import com.ulpgc.EmailGame.view.minigames.emailgame.EmailGame
import com.ulpgc.EmailGame.view.minigames.minesweeper.MinesweeperGame
import com.ulpgc.EmailGame.view.minigames.snake.SnakeMiniGame
import com.ulpgc.EmailGame.view.minigames.trivia.TriviaGame

/**
 * LISTA DE MINIJUEGOS DE LA APP.
 *
 * Es el único sitio del código donde se nombra cada minijuego.
 *  - Para AÑADIR uno: crea su Model, ViewModel y View, y añádelo a esta lista.
 *  - Para QUITAR uno: bórralo de aquí y borra sus archivos.
 */
val allMiniGames: List<MiniGame> = listOf(
    EmailGame,
    TriviaGame,
    MinesweeperGame,
    SnakeMiniGame,
)
