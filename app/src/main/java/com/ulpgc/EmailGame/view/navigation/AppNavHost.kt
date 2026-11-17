package com.ulpgc.EmailGame.view.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ulpgc.EmailGame.view.AuthScreen
import com.ulpgc.EmailGame.view.EmailGameScreen
import com.ulpgc.EmailGame.view.HomeScreen
import com.ulpgc.EmailGame.view.minigames.allMiniGames
import com.ulpgc.EmailGame.viewmodel.AuthViewModel

/**
 * Mapa de navegación: qué pantalla se pinta en cada ruta de [Routes].
 *
 * Con sesión iniciada la app arranca en HOME; sin sesión, en AUTH.
 * Si la sesión cambia (login o logout), se salta automáticamente a la pantalla
 * correspondiente (como un AuthGuard de Angular).
 *
 * @param onGameFinished se llama cuando un minijuego termina, con su puntuación.
 */
@Composable
fun AppNavHost(
    onGameFinished: (gameId: String, score: Int) -> Unit,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    // Pantalla inicial. Se calcula una sola vez, al abrir la app.
    val startDestination = remember { if (isLoggedIn) Routes.HOME else Routes.AUTH }

    // "AuthGuard": al iniciar o cerrar sesión, cambia de pantalla y borra el historial
    // (para que el botón "atrás" no vuelva al login, ni al menú tras cerrar sesión).
    LaunchedEffect(isLoggedIn) {
        val target = if (isLoggedIn) Routes.HOME else Routes.AUTH
        if (navController.currentDestination?.route != target) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.AUTH) {
            AuthScreen(viewModel = authViewModel)
        }

        composable(Routes.HOME) {
            HomeScreen(
                miniGames = allMiniGames,
                onPlayEmailGame = { navController.navigate(Routes.EMAIL_GAME) },
                onPlayMiniGame = { game -> navController.navigate(Routes.miniGame(game.id)) },
                onLogout = authViewModel::logout,
            )
        }

        composable(Routes.EMAIL_GAME) {
            EmailGameScreen()
        }

        composable(
            route = Routes.MINIGAME,
            arguments = listOf(navArgument(Routes.ARG_GAME_ID) { type = NavType.StringType }),
        ) { entry ->
            val gameId = entry.arguments?.getString(Routes.ARG_GAME_ID)
            val game = allMiniGames.firstOrNull { it.id == gameId }

            if (game == null) {
                // Id desconocido: volvemos atrás
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                game.Content(onFinish = { score ->
                    onGameFinished(game.id, score)
                    navController.popBackStack()
                })
            }
        }
    }
}
