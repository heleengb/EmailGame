package com.example.emailgame.minigames.trivia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// "internal" = solo se puede usar dentro de este módulo (este minijuego).
internal data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
)

internal val QUESTIONS = listOf(
    Question(
        text = "¿Qué símbolo separa el usuario del dominio en un email?",
        options = listOf("#", "@", "&"),
        correctIndex = 1,
    ),
    Question(
        text = "¿Cuál de estos es un dominio válido?",
        options = listOf("gmail..com", "mi correo.com", "ejemplo.com"),
        correctIndex = 2,
    ),
    Question(
        text = "¿Puede un email contener números?",
        options = listOf("Sí", "No"),
        correctIndex = 0,
    ),
)

@Composable
internal fun TriviaScreen(onFinish: (score: Int) -> Unit) {
    // rememberSaveable: guarda el valor aunque se gire la pantalla
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (questionIndex < QUESTIONS.size) {
            // --- Pregunta actual ---
            val question = QUESTIONS[questionIndex]
            Text(
                "Pregunta ${questionIndex + 1} de ${QUESTIONS.size}",
                style = MaterialTheme.typography.labelLarge
            )
            Text(question.text, style = MaterialTheme.typography.titleLarge)

            question.options.forEachIndexed { index, option ->
                OutlinedButton(
                    onClick = {
                        if (index == question.correctIndex) score++
                        questionIndex++
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(option)
                }
            }
        } else {
            // --- Resultado final ---
            Text("¡Terminado!", style = MaterialTheme.typography.headlineMedium)
            Text("Has acertado $score de ${QUESTIONS.size}")
            Button(onClick = { onFinish(score) }, modifier = Modifier.fillMaxWidth()) {
                Text("Volver al menú")
            }
        }
    }
}
