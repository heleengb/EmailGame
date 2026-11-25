package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.emailgame.ALL_RULES
import com.ulpgc.EmailGame.model.emailgame.DEFAULT_SERIES_IMDB_RATINGS
import com.ulpgc.EmailGame.model.emailgame.MORSE_WORDS
import com.ulpgc.EmailGame.model.emailgame.POKEMON_TYPE_PAIRS
import com.ulpgc.EmailGame.model.emailgame.Availability
import com.ulpgc.EmailGame.model.emailgame.Remote
import com.ulpgc.EmailGame.model.emailgame.Rule
import com.ulpgc.EmailGame.model.emailgame.RuleContext
import com.ulpgc.EmailGame.model.emailgame.RuleExtra
import com.ulpgc.EmailGame.model.emailgame.newCaptcha
import com.ulpgc.EmailGame.model.emailgame.randomVideoSeconds
import com.ulpgc.EmailGame.model.emailgame.youtubeIds
import com.ulpgc.EmailGame.model.repository.ChallengeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Modelo de datos para representar cada regla en la UI
data class RuleItem(
    val rule: Rule,
    val isMet: Boolean,
    /** Valores para los %1$s del texto de la regla. */
    val descriptionArgs: List<Any> = emptyList(),
    /** Foto, captcha o acertijo que pintar en la tarjeta. */
    val extra: RuleExtra? = null,
    /** true mientras se descargan los datos que necesita la regla. */
    val isLoading: Boolean = false,
)

// Estado global de la pantalla de juego
data class EmailGameUiState(
    val currentText: String = "",
    val activeRules: List<RuleItem> = emptyList(),
    val isGameCompleted: Boolean = false
)

class EmailGameViewModel(
    private val repository: ChallengeRepository = ChallengeRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailGameUiState())
    val uiState: StateFlow<EmailGameUiState> = _uiState.asStateFlow()

    /** Datos que usan las reglas. Se va rellenando según llegan de Internet / Firestore. */
    private var context = RuleContext(
        captcha = newCaptcha(),
        videoTargetSeconds = randomVideoSeconds(),
        morseWord = MORSE_WORDS.random(),
        pokemonTypes = POKEMON_TYPE_PAIRS.random(),
    )

    private var unlockedRulesCount = 1

    /** Vídeos cuya duración ya se está consultando (para no pedirla dos veces). */
    private val requestedVideos = mutableSetOf<String>()

    init {
        validateText("")
        loadChallengeData()
    }

    fun onTextChanged(newText: String) {
        fetchNewVideoDurations(newText)
        validateText(newText)
    }

    /** El jugador pide otro captcha. */
    fun onRefreshCaptcha() {
        updateContext { it.copy(captcha = newCaptcha()) }
    }

    /** Descarga a la vez los datos que necesitan los retos. Cada dato llega cuando llega. */
    private fun loadChallengeData() {
        load({ repository.randomCountryPhoto() }) { ctx, value -> ctx.copy(countryPhoto = value) }
        load({ repository.randomRiddle() }) { ctx, value -> ctx.copy(riddle = value) }
        load({ repository.randomChessPuzzle() }) { ctx, value -> ctx.copy(chessPuzzle = value) }
        load({ repository.randomSongLyric() }) { ctx, value -> ctx.copy(songLyric = value) }
        // Si Firestore falla, se usa la lista que viene con la app (así el reto no se salta)
        load({ repository.seriesRatings() ?: DEFAULT_SERIES_IMDB_RATINGS }) { ctx, value -> ctx.copy(seriesRatings = value) }
        load({ repository.wordleWordOfTheDay() }) { ctx, value -> ctx.copy(wordleWord = value) }
        load({ repository.raeWordOfTheDay() }) { ctx, value -> ctx.copy(raeWord = value) }
        load({ repository.spotifyTopArtist() }) { ctx, value -> ctx.copy(spotifyTopArtist = value) }
        load({ repository.spotifyTopSong() }) { ctx, value -> ctx.copy(spotifyTopSong = value) }
    }

    private fun <T : Any> load(fetch: suspend () -> T?, apply: (RuleContext, Remote<T>) -> RuleContext) {
        viewModelScope.launch {
            val result = fetch()?.let { Remote.Ready(it) } ?: Remote.Failed
            updateContext { apply(it, result) }
        }
    }

    /** Si el texto tiene enlaces de YouTube nuevos, pregunta cuánto duran esos vídeos. */
    private fun fetchNewVideoDurations(text: String) {
        for (videoId in text.youtubeIds()) {
            if (!requestedVideos.add(videoId)) continue
            viewModelScope.launch {
                val seconds = repository.youtubeDurationSeconds(videoId)
                updateContext { it.copy(videoDurations = it.videoDurations + (videoId to seconds)) }
            }
        }
    }

    private fun updateContext(change: (RuleContext) -> RuleContext) {
        context = change(context)
        validateText(_uiState.value.currentText)
    }

    private fun validateText(text: String) {
        // Las reglas cuyos datos no se han podido conseguir se saltan
        val rules = ALL_RULES.filter { it.availability(context) != Availability.UNAVAILABLE }

        // Desbloqueamos reglas mientras se cumplan todas las que ya están activas
        unlockedRulesCount = unlockedRulesCount.coerceIn(1, rules.size)
        var evaluated = evaluate(rules.take(unlockedRulesCount), text)
        while (evaluated.all { it.isMet } && unlockedRulesCount < rules.size) {
            unlockedRulesCount++
            evaluated = evaluate(rules.take(unlockedRulesCount), text)
        }

        _uiState.value = EmailGameUiState(
            currentText = text,
            // Arriba las que faltan por cumplir y, dentro de cada grupo, las más nuevas primero
            activeRules = evaluated.withIndex()
                .sortedWith(compareBy({ it.value.isMet }, { -it.index }))
                .map { it.value },
            isGameCompleted = unlockedRulesCount == rules.size && evaluated.all { it.isMet },
        )
    }

    private fun evaluate(rules: List<Rule>, text: String): List<RuleItem> = rules.map { rule ->
        val loading = rule.availability(context) == Availability.LOADING
        RuleItem(
            rule = rule,
            isMet = !loading && rule.isValid(text, context),
            descriptionArgs = rule.descriptionArgs(context),
            extra = rule.extra(context),
            isLoading = loading,
        )
    }
}
