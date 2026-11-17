package com.ulpgc.EmailGame

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.ulpgc.EmailGame.model.repository.ScoreRepository
import com.ulpgc.EmailGame.view.theme.EmailGameTheme
import com.ulpgc.EmailGame.view.EmailGameScreen
import com.ulpgc.EmailGame.view.HomeScreen
import com.ulpgc.EmailGame.view.minigames.allMiniGames
import kotlinx.coroutines.launch

// Nombres de las pantallas. Un minijuego se guarda como "minigame:<id>".
private const val HOME = "home"
private const val EMAIL_GAME = "email_game"
private const val MINIGAME_PREFIX = "minigame:"

class MainActivity : ComponentActivity() {

    private val scoreRepository = ScoreRepository()

    /** Guarda la puntuación en Firebase en segundo plano. Si falla, solo lo apunta en el log. */
    private fun saveScore(gameId: String, score: Int) {
        lifecycleScope.launch {
            runCatching { scoreRepository.saveScore(gameId, score) }
                .onFailure { Log.w("EmailGame", "No se pudo guardar la puntuación", it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EmailGameTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(), // evita que el contenido quede bajo la barra de estado
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(onGameFinished = ::saveScore)
                }
            }
        }
    }
}

/**
 * Decide qué pantalla se ve. Es una navegación muy sencilla:
 * una variable [currentScreen] guarda en qué pantalla estamos.
 */
@Composable
private fun AppNavigation(onGameFinished: (gameId: String, score: Int) -> Unit) {
    var currentScreen by rememberSaveable { mutableStateOf(HOME) }

    // Botón "atrás" del móvil: desde cualquier pantalla vuelve al menú
    BackHandler(enabled = currentScreen != HOME) {
        currentScreen = HOME
    }

    when {
        currentScreen == HOME -> HomeScreen(
            miniGames = allMiniGames,
            onPlayEmailGame = { currentScreen = EMAIL_GAME },
            onPlayMiniGame = { game -> currentScreen = MINIGAME_PREFIX + game.id },
        )

        currentScreen == EMAIL_GAME -> EmailGameScreen()

        currentScreen.startsWith(MINIGAME_PREFIX) -> {
            val id = currentScreen.removePrefix(MINIGAME_PREFIX)
            val game = allMiniGames.firstOrNull { it.id == id }
            if (game == null) {
                currentScreen = HOME
            } else {
                game.Content(onFinish = { score ->
                    onGameFinished(game.id, score)
                    currentScreen = HOME
                })
            }
        }
    }
}
