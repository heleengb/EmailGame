package com.ulpgc.EmailGame.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.model.RankingPeriod
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.components.SegmentedToggle
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.viewmodel.FriendsUiState
import com.ulpgc.EmailGame.viewmodel.FriendsViewModel
import com.ulpgc.EmailGame.viewmodel.RankingRow
import com.ulpgc.EmailGame.viewmodel.RankingScope
import java.util.Locale

private val Gold = Color(0xFFF5C26B)
private val Bronze = Color(0xFFE0A27A)
private val TableShape = RoundedCornerShape(20.dp)

/**
 * Amigos: clasificación con tus amigos o global, por día, mes o histórico.
 */
@Composable
fun FriendsScreen(viewModel: FriendsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    // Recarga cada vez que se entra en la pestaña (p. ej. al volver de una partida)
    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // --- Arriba: Amigos | Global y "Añadir amigos" ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SegmentedToggle(
                options = RankingScope.entries,
                selected = state.scope,
                onSelect = viewModel::onScopeChange,
                label = { if (it == RankingScope.FRIENDS) "Amigos" else "Global" },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            )
            GradientButton(
                text = "Añadir amigos",
                icon = Icons.Outlined.PersonAddAlt,
                onClick = { /* TODO: añadir amigos */ },
                height = 48.dp,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
            )
        }

        // --- Título ---
        Spacer(Modifier.height(20.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                if (state.scope == RankingScope.FRIENDS) "Amigos" else "Global",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
            )
            Text("Pequeños juegos. Grandes piques.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // --- Clasificación ---
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                "CLASIFICACIÓN",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = TextSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(countLabel(state), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        RankingTable(state)

        // --- Frase de ánimo ---
        state.motivation?.takeIf { !state.isLoading && state.error == null }?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, color = Lavender, textAlign = TextAlign.Center)
        }

        // --- Día | Mes | Histórico ---
        Spacer(Modifier.height(20.dp))
        SegmentedToggle(
            options = RankingPeriod.entries,
            selected = state.period,
            onSelect = viewModel::onPeriodChange,
            label = {
                when (it) {
                    RankingPeriod.DAY -> "Día"
                    RankingPeriod.MONTH -> "Mes"
                    RankingPeriod.ALL_TIME -> "Histórico"
                }
            },
            modifier = Modifier
                .width(260.dp)
                .height(48.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            when (state.period) {
                RankingPeriod.DAY -> "Puntos sumados hoy"
                RankingPeriod.MONTH -> "Puntos sumados este mes"
                RankingPeriod.ALL_TIME -> "Puntos sumados desde siempre"
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
        Spacer(Modifier.height(8.dp))
    }
}

private fun countLabel(state: FriendsUiState): String = when (state.scope) {
    RankingScope.FRIENDS -> when (state.friendCount) {
        0 -> "Solo tú"
        1 -> "1 amigo + tú"
        else -> "${state.friendCount} amigos + tú"
    }
    RankingScope.GLOBAL -> "Top ${state.rows.size}"
}

@Composable
private fun RankingTable(state: FriendsUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TableShape)
            .background(NightSurface.copy(alpha = 0.8f))
            .border(1.dp, NightBorder, TableShape),
    ) {
        // Cabecera
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            HeaderText("#", Modifier.width(36.dp))
            HeaderText("JUGADOR", Modifier.weight(1f))
            HeaderText("PUNTOS")
        }
        HorizontalDivider(color = NightBorder)

        when {
            state.isLoading -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Lavender, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
            }
            state.error != null -> TableMessage(state.error, MaterialTheme.colorScheme.error)
            state.rows.isEmpty() -> TableMessage("Todavía nadie ha sumado puntos en este periodo.", TextSecondary)
            else -> state.rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = NightBorder)
                PlayerRow(row)
            }
        }
    }
}

@Composable
private fun HeaderText(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = TextSecondary,
        modifier = modifier,
    )
}

@Composable
private fun TableMessage(text: String, color: Color) {
    Text(
        text,
        color = color,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    )
}

@Composable
private fun PlayerRow(row: RankingRow) {
    val positionColor = when (row.position) {
        1 -> Gold
        3 -> Bronze
        else -> TextPrimary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .background(if (row.isMe) SelectedTab else Color.Transparent),
    ) {
        // Barra morada a la izquierda en tu fila
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(if (row.isMe) Lavender else Color.Transparent)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 13.dp, end = 16.dp),
        ) {
            Text(
                "${row.position}",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = if (row.isMe) Lavender else positionColor,
                modifier = Modifier.width(36.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(row.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    if (row.isMe) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "TÚ",
                            color = Lavender,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NightBorder)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (row.isMe) Lavender else TextSecondary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatPoints(row.points),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = if (row.isMe) Lavender else TextPrimary,
                )
                Text("pts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

/** 2480 -> "2.480" (separador de miles con punto, también para números de 4 cifras). */
private fun formatPoints(points: Int): String = String.format(Locale.GERMANY, "%,d", points)
