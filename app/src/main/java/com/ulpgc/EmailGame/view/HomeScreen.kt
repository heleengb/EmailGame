package com.ulpgc.EmailGame.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.minigames.MiniGame

/**
 * Menú principal.
 *
 * Fíjate en que NO sabe qué minijuegos existen: los recibe en la lista
 * [miniGames]. Por eso añadir o quitar minijuegos no obliga a tocar este archivo.
 *
 * @param onPlayEmailGame se llama al pulsar el botón del juego principal.
 * @param onPlayMiniGame se llama al pulsar un minijuego.
 * @param onLogout se llama al pulsar "Cerrar sesión".
 */
@Composable
fun HomeScreen(
    miniGames: List<MiniGame>,
    onPlayEmailGame: () -> Unit,
    onPlayMiniGame: (MiniGame) -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)

        Button(onClick = onPlayEmailGame, modifier = Modifier.fillMaxWidth()) {
            Text("Jugar: crea tu email")
        }

        if (miniGames.isNotEmpty()) {
            Text("Minijuegos", style = MaterialTheme.typography.titleMedium)

            // Un botón por cada minijuego de la lista
            miniGames.forEach { game ->
                OutlinedButton(
                    onClick = { onPlayMiniGame(game) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(game.title)
                        Text(game.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}
