package com.ulpgc.EmailGame.view.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.annotation.RawRes
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.auth.AuthScreen
import com.ulpgc.EmailGame.view.friends.FriendsScreen
import com.ulpgc.EmailGame.view.home.HomeScreen
import com.ulpgc.EmailGame.view.settings.SettingsScreen
import com.ulpgc.EmailGame.view.components.LocalEffectsVolume
import com.ulpgc.EmailGame.view.components.MainBottomBar
import com.ulpgc.EmailGame.view.components.MainTab
import com.ulpgc.EmailGame.view.minigames.allMiniGames
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.arcade.ArcadeScreen
import com.ulpgc.EmailGame.viewmodel.AuthViewModel
import com.ulpgc.EmailGame.viewmodel.GameSelectionViewModel
import com.ulpgc.EmailGame.viewmodel.AudioViewModel
import com.ulpgc.EmailGame.viewmodel.GameResultViewModel

/** Pantallas que muestran el pie con las pestañas Ajustes / Jugar / Amigos. */
private val ROUTES_WITH_BOTTOM_BAR = MainTab.entries.map { it.route }.toSet() + Routes.ARCADE

/**
 * Mapa de navegación: qué pantalla se pinta en cada ruta de [Routes].
 *
 * Con sesión iniciada la app arranca en HOME; sin sesión, en AUTH.
 * Si la sesión cambia (login o logout), se salta automáticamente a la pantalla
 * correspondiente (como un AuthGuard de Angular).
 *
 */
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    audioViewModel: AudioViewModel = viewModel(),
    gameResultViewModel: GameResultViewModel = viewModel(),
    gameSelectionViewModel: GameSelectionViewModel = viewModel(),
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    // Minijuego seleccionado en "Modo Arcade" (si nunca se ha elegido, el primero de la lista)
    val selectedGameId by gameSelectionViewModel.selectedGameId.collectAsState()
    val selectedGame = allMiniGames.firstOrNull { it.id == selectedGameId } ?: allMiniGames.first()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    // --- Música de fondo: la del menú en las pestañas, la de cada juego al jugar, nada en el login ---
    val musicTrack = musicFor(currentRoute, currentEntry?.arguments?.getString(Routes.ARG_GAME_ID))
    LaunchedEffect(musicTrack) { audioViewModel.onTrackChange(musicTrack) }
    // Se pausa al salir de la app (o bloquear el móvil) y sigue al volver
    LifecycleStartEffect(Unit) {
        audioViewModel.onAppVisible()
        onStopOrDispose { audioViewModel.onAppHidden() }
    }

    // Pantalla inicial. Se calcula una sola vez, al abrir la app.
    val startDestination = remember { if (isLoggedIn) Routes.HOME else Routes.AUTH }

    // "AuthGuard": al iniciar o cerrar sesión, cambia de pantalla y borra el historial
    // (para que el botón "atrás" no vuelva al login, ni al menú tras cerrar sesión).
    // Solo redirige si hace falta: con sesión y en el login -> Jugar; sin sesión y fuera del login -> login.
    // (Si se recrea la pantalla al girar el móvil o cambiar de idioma, se queda donde estaba.)
    LaunchedEffect(isLoggedIn) {
        val isOnAuth = navController.currentDestination?.route == Routes.AUTH
        val target = when {
            isLoggedIn && isOnAuth -> Routes.HOME
            !isLoggedIn && !isOnAuth -> Routes.AUTH
            else -> return@LaunchedEffect
        }
        navController.navigate(target) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    // Volumen de efectos para todas las pantallas (lo usa PlaySoundWhenTrue)
    val effectsVolume by audioViewModel.effectsVolume.collectAsState()

    CompositionLocalProvider(LocalEffectsVolume provides effectsVolume) {
    Scaffold(
        containerColor = Night,
        contentWindowInsets = WindowInsets(0), // los márgenes del sistema ya los pone MainActivity
        bottomBar = {
            if (currentRoute in ROUTES_WITH_BOTTOM_BAR) {
                MainBottomBar(
                    // El catálogo de Modo Arcade es parte de "Jugar": se resalta esa pestaña
                    currentRoute = if (currentRoute == Routes.ARCADE) Routes.HOME else currentRoute,
                    onTabSelected = { tab -> navController.navigateToTab(tab.route) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding),
        ) {

            composable(Routes.AUTH) {
                AuthScreen(viewModel = authViewModel)
            }

            // --- Pestañas del pie ---

            composable(Routes.HOME) {
                HomeScreen(
                    selectedGameTitle = selectedGame.titleRes,
                    onPlay = { navController.navigate(Routes.miniGame(selectedGame.id)) },
                    onModeClick = { navController.navigate(Routes.ARCADE) },
                )
            }

            composable(Routes.ARCADE) {
                ArcadeScreen(
                    selectedGameId = selectedGame.id,
                    onBack = { navController.popBackStack() },
                    onGameSelected = { game ->
                        gameSelectionViewModel.onSelectGame(game.id)
                        navController.popBackStack() // vuelve a Jugar, con el juego elegido
                    },
                    selectionViewModel = gameSelectionViewModel,
                )
            }

            composable(Routes.FRIENDS) {
                FriendsScreen(selectedGameId = selectedGame.id, selectedGameTitle = selectedGame.titleRes)
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(onLogout = authViewModel::logout)
            }

            // --- Minijuegos (sin pie) ---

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
                    game.Content(
                        onFinish = { score ->
                            gameResultViewModel.onGameFinished(game.id, score)
                            navController.popBackStack()
                        },
                        // "Jugar otra vez": se guarda la partida, pero nos quedamos en el juego
                        onPlayAgain = { score -> gameResultViewModel.onGameFinished(game.id, score) },
                    )
                }
            }
        }
    }
    }
}

/**
 * Navega a una pestaña del pie sin ir acumulando pantallas en el historial:
 * pulsar "atrás" desde Ajustes o Amigos vuelve a Jugar, y desde Jugar sale de la app.
 */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Qué música suena en cada pantalla:
 *  - Login: ninguna.
 *  - Jugar, Amigos y Ajustes: la del menú.
 *  - Un minijuego: la suya (o la del menú si no tiene).
 */
@RawRes
private fun musicFor(route: String?, gameId: String?): Int? = when (route) {
    null, Routes.AUTH -> null
    Routes.MINIGAME -> allMiniGames.firstOrNull { it.id == gameId }?.musicRes ?: R.raw.menu_music
    else -> R.raw.menu_music
}
