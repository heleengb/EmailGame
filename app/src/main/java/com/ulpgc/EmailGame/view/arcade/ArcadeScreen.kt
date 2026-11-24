package com.ulpgc.EmailGame.view.arcade

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.GameCategory
import com.ulpgc.EmailGame.view.components.StreakChip
import com.ulpgc.EmailGame.view.minigames.MiniGame
import com.ulpgc.EmailGame.view.minigames.allMiniGames
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.view.theme.VioletDeep
import com.ulpgc.EmailGame.viewmodel.GameSelectionViewModel
import com.ulpgc.EmailGame.viewmodel.HomeViewModel

private val CardShape = RoundedCornerShape(28.dp)

/**
 * "Modo Arcade": catálogo de minijuegos con filtros por categoría.
 * Al tocar un juego se selecciona y se vuelve a la pantalla Jugar.
 *
 * @param selectedGameId el juego seleccionado ahora (se marca con un ✓).
 * @param onBack se llama al pulsar la flecha ←.
 * @param onGameSelected se llama al tocar un juego.
 */
@Composable
fun ArcadeScreen(
    selectedGameId: String,
    onBack: () -> Unit,
    onGameSelected: (MiniGame) -> Unit,
    selectionViewModel: GameSelectionViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(), // para la racha de arriba a la derecha
) {
    val category by selectionViewModel.category.collectAsState()
    val home by homeViewModel.uiState.collectAsState()
    val games = allMiniGames.filter { category == null || category in it.categories }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Violet.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * 0.1f),
                        radius = size.width,
                    )
                )
            },
    ) {
        // La cabecera ocupa las dos columnas
        item(span = { GridItemSpan(maxLineSpan) }) {
            Header(
                streakDays = home.streakDays,
                gameCount = allMiniGames.size,
                category = category,
                onBack = onBack,
                onCategoryChange = selectionViewModel::onCategoryChange,
            )
        }

        if (games.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.arcade_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 48.dp),
                )
            }
        }

        items(games, key = { it.id }) { game ->
            GameCard(
                game = game,
                isSelected = game.id == selectedGameId,
                onClick = { onGameSelected(game) },
            )
        }
    }
}

@Composable
private fun Header(
    streakDays: Int,
    gameCount: Int,
    category: GameCategory?,
    onBack: () -> Unit,
    onCategoryChange: (GameCategory?) -> Unit,
) {
    Column {
        // Flecha atrás, "MODO ARCADE" y racha
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SelectedTab)
                    .clickable(onClick = onBack),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = Lavender,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Icon(Icons.Outlined.GridView, contentDescription = null, tint = Lavender, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.home_mode_arcade),
                color = Lavender,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.weight(1f),
            )
            StreakChip(streakDays)
        }

        // Título
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.arcade_catalog),
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        append(stringResource(R.string.arcade_title_start) + " ")
                        withStyle(SpanStyle(color = Lavender)) { append(stringResource(R.string.arcade_title_highlight)) }
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                )
                Text(stringResource(R.string.arcade_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Text(
                pluralStringResource(R.plurals.games_count, gameCount, gameCount),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(NightSurface)
                    .border(1.dp, NightBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }

        // Filtros por categoría
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            CategoryChip(stringResource(R.string.category_all), selected = category == null) { onCategoryChange(null) }
            GameCategory.entries.forEach { c ->
                CategoryChip(stringResource(categoryLabel(c)), selected = category == c) { onCategoryChange(c) }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

private fun categoryLabel(category: GameCategory): Int = when (category) {
    GameCategory.CLASSIC -> R.string.category_classic
    GameCategory.BRAIN -> R.string.category_brain
    GameCategory.QUICK -> R.string.category_quick
}

@Composable
private fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text,
        color = if (selected) VioletDeep else TextSecondary,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Violet else NightSurface)
            .border(1.dp, if (selected) Violet else NightBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/** Tarjeta de un juego: dibujo, etiqueta arriba a la derecha y nombre debajo. */
@Composable
private fun GameCard(game: MiniGame, isSelected: Boolean, onClick: () -> Unit) {
    // Toda la tarjeta (dibujo + nombre) responde al toque
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CardShape)
                .background(
                    Brush.radialGradient(listOf(SelectedTab, Night), radius = 600f)
                )
                .border(if (isSelected) 2.dp else 1.dp, if (isSelected) Lavender else NightBorder, CardShape),
        ) {
            game.CardArt()

            // Etiqueta (Ingenio, Rápido...)
            Text(
                stringResource(game.badgeRes),
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Night)
                    .border(1.dp, NightBorder, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )

            // ✓ en el juego seleccionado
            if (isSelected) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = stringResource(R.string.arcade_selected),
                    tint = Lavender,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(game.titleRes),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = TextPrimary,
        )
    }
}
