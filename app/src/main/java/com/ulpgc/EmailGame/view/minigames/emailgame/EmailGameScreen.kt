package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.ui.res.stringResource
import com.ulpgc.EmailGame.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.viewmodel.EmailGameViewModel
import com.ulpgc.EmailGame.viewmodel.RuleItem

/**
 * Pantalla del juego "crea tu email".
 * @param onFinish se llama al pulsar "Terminar", con la puntuación (nº de reglas superadas).
 */
@Composable
fun EmailGameScreen(
    onFinish: (score: Int) -> Unit,
    viewModel: EmailGameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.email_game_title),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = uiState.currentText,
            onValueChange = { viewModel.onTextChanged(it) },
            label = { Text(stringResource(R.string.email_game_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (uiState.isGameCompleted) {
            Text(
                text = stringResource(R.string.email_game_completed),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            GradientButton(
                text = stringResource(R.string.email_game_finish),
                onClick = { onFinish(uiState.activeRules.size) },
            )
        }

        Text(
            text = stringResource(R.string.email_game_active_rules, uiState.activeRules.count { it.isMet }, uiState.activeRules.size),
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.activeRules, key = { it.rule.id }) { ruleItem ->
                RuleCard(ruleItem = ruleItem)
            }
        }
    }
}

@Composable
fun RuleCard(ruleItem: RuleItem) {
    val containerColor by animateColorAsState(
        if (ruleItem.isMet) Color(0xFF15261D) else Color(0xFF2A161B),
        label = "cardBackgroundColor"
    )
    val contentColor by animateColorAsState(
        if (ruleItem.isMet) Color(0xFF6EE7A0) else Color(0xFFFF6B81),
        label = "cardContentColor"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, contentColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (ruleItem.isMet) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = contentColor
            )
            Text(
                text = stringResource(ruleItem.rule.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}