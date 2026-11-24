package com.ulpgc.EmailGame.view.navigation

/**
 * TODAS LAS RUTAS DE LA APP (como el app.routes.ts de Angular).
 *
 * Cada pantalla tiene un nombre único. Para navegar se usa:
 *     navController.navigate(Routes.HOME)
 *
 * Para añadir una pantalla nueva:
 *   1. Añade aquí su ruta.
 *   2. Añade su composable(...) en AppNavHost.kt.
 */
object Routes {
    const val AUTH = "auth"
    const val HOME = "home"          // pestaña "Jugar"
    const val FRIENDS = "friends"    // pestaña "Amigos"
    const val ARCADE = "arcade"      // catálogo "Modo Arcade" (dentro de la pestaña "Jugar")
    const val SETTINGS = "settings"  // pestaña "Ajustes"

    /** Ruta con parámetro: el {gameId} se sustituye por el id del minijuego. */
    const val MINIGAME = "minigame/{gameId}"
    const val ARG_GAME_ID = "gameId"

    /** Construye la ruta de un minijuego concreto. Ej: miniGame("trivia") -> "minigame/trivia" */
    fun miniGame(gameId: String) = "minigame/$gameId"
}
