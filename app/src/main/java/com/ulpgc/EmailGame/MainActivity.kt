package com.ulpgc.EmailGame

import android.os.Bundle
import android.util.Log
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.ulpgc.EmailGame.model.repository.ScoreRepository
import com.ulpgc.EmailGame.model.repository.UserRepository
import com.ulpgc.EmailGame.view.navigation.AppNavHost
import com.ulpgc.EmailGame.view.theme.EmailGameTheme
import kotlinx.coroutines.launch

/**
 * Punto de entrada de la app (la abre Android al pulsar el icono, ver AndroidManifest.xml).
 * Aplica el tema y carga la navegación. Las rutas están en view/navigation/.
 */
// AppCompatActivity (y no ComponentActivity) para poder cambiar el idioma de la app
class MainActivity : AppCompatActivity() {

    private val scoreRepository = ScoreRepository()
    private val userRepository = UserRepository()

    /**
     * Al terminar una partida: guarda la puntuación, suma el día a la racha y los puntos al ranking.
     * Se hace en segundo plano. Si falla (p. ej. sin internet), solo se apunta en el log.
     */
    private fun onGameFinished(gameId: String, score: Int) {
        lifecycleScope.launch {
            runCatching { scoreRepository.saveScore(gameId, score) }
                .onFailure { Log.w("EmailGame", "No se pudo guardar la puntuación", it) }
            runCatching { userRepository.recordGamePlayed(points = score) }
                .onFailure { Log.w("EmailGame", "No se pudo actualizar la racha y los puntos", it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Barras del sistema transparentes con iconos claros (la app es oscura)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            EmailGameTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(), // evita que el contenido quede bajo la barra de estado
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(onGameFinished = ::onGameFinished)
                }
            }
        }
    }
}
