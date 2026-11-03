package com.example.emailgame.feature.emailgame.ui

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
import com.example.emailgame.feature.emailgame.GameViewModel
import com.example.emailgame.feature.emailgame.RuleItem

@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Configura tu Correo",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = uiState.currentText,
            onValueChange = { viewModel.onTextChanged(it) },
            label = { Text("Introduce tu email...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (uiState.isGameCompleted) {
            Text(
                text = "¡Lo has conseguido! Has superado todos los desafíos.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Desafíos Activos (${uiState.activeRules.count { it.isMet }}/${uiState.activeRules.size}):",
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
        if (ruleItem.isMet) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
        label = "cardBackgroundColor"
    )
    val contentColor by animateColorAsState(
        if (ruleItem.isMet) Color(0xFF2E7D32) else Color(0xFFC62828),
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
                text = ruleItem.rule.description,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}