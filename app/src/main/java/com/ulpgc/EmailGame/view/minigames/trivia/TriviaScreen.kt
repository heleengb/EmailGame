package com.ulpgc.EmailGame.view.minigames.trivia

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.trivia.TriviaRules
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.components.localized
import com.ulpgc.EmailGame.view.theme.ErrorRed
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.SuccessGreen
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.viewmodel.TriviaUiState
import com.ulpgc.EmailGame.viewmodel.TriviaViewModel

private val OptionShape = RoundedCornerShape(16.dp)

/** Pantalla del Trivial. Solo pinta el estado del ViewModel y le avisa de los clics. */
@Composable
fun TriviaScreen(
    onFinish: (score: Int) -> Unit,
    viewModel: TriviaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        if (state.isLoading) {
            // Descargando las preguntas (como mucho unos segundos)
            Spacer(Modifier.height(120.dp))
            CircularProgressIndicator(color = Lavender, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (state.isFinished) {
            Results(state, onBackToMenu = { onFinish(state.score) })
        } else {
            QuestionView(state, onAnswer = viewModel::onAnswer, onNext = viewModel::onNext)
        }
    }
}

@Composable
private fun QuestionView(state: TriviaUiState, onAnswer: (Int) -> Unit, onNext: () -> Unit) {
    val question = state.currentQuestion ?: return

    // --- Arriba: "Pregunta 3 de 10" y el tiempo que queda ---
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.trivia_question_count, state.questionIndex + 1, state.totalQuestions),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            modifier = Modifier.weight(1f),
        )
        val timeColor = if (state.secondsLeft <= 10) ErrorRed else Lavender
        Icon(Icons.Outlined.Timer, contentDescription = null, tint = timeColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            stringResource(R.string.trivia_seconds, state.secondsLeft),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = timeColor,
        )
    }
    Spacer(Modifier.height(8.dp))
    LinearProgressIndicator(
        progress = { state.secondsLeft.toFloat() / TriviaRules.SECONDS_PER_QUESTION },
        color = if (state.secondsLeft <= 10) ErrorRed else Lavender,
        trackColor = NightBorder,
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50)),
    )

    // --- La pregunta ---
    Spacer(Modifier.height(28.dp))
    Text(question.text.localized(), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
    Spacer(Modifier.height(24.dp))

    // --- Las opciones ---
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        question.options.forEachIndexed { index, option ->
            val result = when {
                !state.isAnswered -> OptionResult.PENDING
                index == question.correctIndex -> OptionResult.CORRECT          // la buena, siempre en verde
                index == state.selectedOption -> OptionResult.WRONG             // la que eligió, si falló, en rojo
                else -> OptionResult.OTHER
            }
            OptionButton(
                text = option.localized(),
                result = result,
                onClick = { onAnswer(index) },
            )
        }
    }

    // --- Tras responder: si ha acertado y el botón para seguir ---
    if (state.isAnswered) {
        Spacer(Modifier.height(24.dp))
        val isCorrect = state.selectedOption == question.correctIndex
        Text(
            when {
                state.timedOut -> stringResource(R.string.trivia_time_up)
                isCorrect -> stringResource(R.string.trivia_correct, state.lastPoints)
                else -> stringResource(R.string.trivia_wrong)
            },
            color = if (isCorrect) SuccessGreen else ErrorRed,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        GradientButton(
            text = stringResource(if (state.isLastQuestion) R.string.trivia_see_results else R.string.trivia_next),
            onClick = onNext,
        )
    }
}

/** Cómo se pinta cada opción. */
private enum class OptionResult { PENDING, CORRECT, WRONG, OTHER }

@Composable
private fun OptionButton(text: String, result: OptionResult, onClick: () -> Unit) {
    val accent = when (result) {
        OptionResult.CORRECT -> SuccessGreen
        OptionResult.WRONG -> ErrorRed
        else -> null
    }
    val background by animateColorAsState(accent?.copy(alpha = 0.18f) ?: NightSurface, label = "optionBackground")
    val border by animateColorAsState(accent ?: NightBorder, label = "optionBorder")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(OptionShape)
            .background(background)
            .border(if (accent != null) 2.dp else 1.dp, border, OptionShape)
            .clickable(enabled = result == OptionResult.PENDING, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            // Las opciones que no importan se atenúan tras responder
            color = if (result == OptionResult.OTHER) TextSecondary else TextPrimary,
            modifier = Modifier.weight(1f),
        )
        when (result) {
            OptionResult.CORRECT -> Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessGreen)
            OptionResult.WRONG -> Icon(Icons.Outlined.Cancel, contentDescription = null, tint = ErrorRed)
            else -> Unit
        }
    }
}

@Composable
private fun Results(state: TriviaUiState, onBackToMenu: () -> Unit) {
    Spacer(Modifier.height(48.dp))
    Text(
        stringResource(R.string.trivia_finished),
        style = MaterialTheme.typography.displaySmall,
        color = TextPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(12.dp))
    Text(
        stringResource(R.string.trivia_result, state.correctCount, state.totalQuestions),
        style = MaterialTheme.typography.bodyLarge,
        color = TextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(32.dp))
    Text(
        "${state.score}",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 64.sp,
        color = Lavender,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        stringResource(R.string.trivia_points_label),
        style = MaterialTheme.typography.titleMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(40.dp))
    GradientButton(text = stringResource(R.string.trivia_back_to_menu), onClick = onBackToMenu)
}
