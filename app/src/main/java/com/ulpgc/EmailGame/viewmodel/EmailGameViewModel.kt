package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.emailgame.DailyChallenges
import com.ulpgc.EmailGame.model.emailgame.DEFAULT_SERIES_IMDB_RATINGS
import com.ulpgc.EmailGame.model.AppLanguage
import com.ulpgc.EmailGame.model.emailgame.EmailGameScoring
import com.ulpgc.EmailGame.model.emailgame.MORSE_WORDS
import com.ulpgc.EmailGame.model.emailgame.MORSE_WORDS_EN
import com.ulpgc.EmailGame.model.emailgame.RuleProgress
import com.ulpgc.EmailGame.model.emailgame.POKEMON_TYPE_PAIRS
import com.ulpgc.EmailGame.model.emailgame.Availability
import com.ulpgc.EmailGame.model.emailgame.Remote
import com.ulpgc.EmailGame.model.emailgame.Rule
import com.ulpgc.EmailGame.model.emailgame.RuleContext
import com.ulpgc.EmailGame.model.emailgame.RuleExtra
import com.ulpgc.EmailGame.model.emailgame.newCaptcha
import com.ulpgc.EmailGame.model.emailgame.randomVideoSeconds
import com.ulpgc.EmailGame.model.emailgame.youtubeIds
import com.ulpgc.EmailGame.model.repository.AuthRepository
import com.ulpgc.EmailGame.model.repository.ChallengeRepository
import com.ulpgc.EmailGame.model.repository.LanguageRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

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
    /** Segundos que quedan para llevarse puntos con este reto. */
    val secondsLeft: Int = EmailGameScoring.SECONDS_PER_RULE,
    /** Puntos que dio el reto, o null si aún no se ha conseguido. */
    val points: Int? = null,
)

// Estado global de la pantalla de juego
data class EmailGameUiState(
    val currentText: String = "",
    val activeRules: List<RuleItem> = emptyList(),
    val isGameCompleted: Boolean = false,
    /** Puntos que lleva el jugador (suma de los retos conseguidos). */
    val score: Int = 0,
)

class EmailGameViewModel(
    private val repository: ChallengeRepository = ChallengeRepository(),
    /** Idioma de la app al empezar la partida: decide la palabra del día, el Wordle, el morse y la canción. */
    private val language: AppLanguage = LanguageRepository().current(),
    /** Día de la partida: decide qué retos salen (los mismos para todos ese día). */
    today: LocalDate = LocalDate.now(),
    /** Quién juega: cada jugador tiene sus propios retos del día (así no se copian). */
    player: String = AuthRepository().currentUserId.orEmpty(),
) : ViewModel() {

    /** Los retos de hoy de este jugador (de fácil a difícil) y, detrás, los de reserva. */
    private val dailyRules = DailyChallenges.forDay(today, player)

    private val _uiState = MutableStateFlow(EmailGameUiState())
    val uiState: StateFlow<EmailGameUiState> = _uiState.asStateFlow()

    /** Datos que usan las reglas. Se va rellenando según llegan de Internet / Firestore. */
    private var context = RuleContext(
        captcha = newCaptcha(),
        today = today,
        videoTargetSeconds = randomVideoSeconds(),
        morseWord = (if (language == AppLanguage.ENGLISH) MORSE_WORDS_EN else MORSE_WORDS).random(),
        pokemonTypes = POKEMON_TYPE_PAIRS.random(),
    )

    private var unlockedRulesCount = 1

    /** Reloj y puntos de cada reto que ya ha aparecido (clave: id de la regla). */
    private val progress = mutableMapOf<Int, RuleProgress>()

    /** Vídeos cuya duración ya se está consultando (para no pedirla dos veces). */
    private val requestedVideos = mutableSetOf<String>()

    init {
        validateText("")
        loadChallengeData()
        startClock()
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
        load({ repository.randomSongLyric(language) }) { ctx, value -> ctx.copy(songLyric = value) }
        // Si Firestore falla, se usa la lista que viene con la app (así el reto no se salta)
        load({ repository.seriesRatings() ?: DEFAULT_SERIES_IMDB_RATINGS }) { ctx, value -> ctx.copy(seriesRatings = value) }
        load({ repository.wordleWordOfTheDay(language) }) { ctx, value -> ctx.copy(wordleWord = value) }
        load({ repository.wordOfTheDay(language) }) { ctx, value -> ctx.copy(wordOfTheDay = value) }
        load({ repository.spotifyTopArtist() }) { ctx, value -> ctx.copy(spotifyTopArtist = value) }
        load({ repository.spotifyTopSong() }) { ctx, value -> ctx.copy(spotifyTopSong = value) }
    }

    private fun <T : Any> load(fetch: suspend () -> T?, apply: (RuleContext, Remote<T>) -> RuleContext) {
        viewModelScope.launch {
            val result = fetch()?.let { Remote.Ready(it) } ?: Remote.Failed
            updateContext { apply(it, result) }
        }
    }

    /**
     * Cada segundo, los retos que están a la vista y sin conseguir pierden un segundo
     * (los que aún se están cargando no cuentan). Se para al terminar la partida.
     */
    private fun startClock() {
        viewModelScope.launch {
            while (!_uiState.value.isGameCompleted) {
                delay(1_000)
                val pending = _uiState.value.activeRules.filter { !it.isLoading && it.points == null }
                if (pending.isEmpty()) continue
                pending.forEach { item -> progress[item.rule.id] = progress.getValue(item.rule.id).tick() }
                validateText(_uiState.value.currentText)
            }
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
        // Los retos del día. Si alguno no se puede cargar se salta y entra uno de reserva al final
        val rules = dailyRules
            .filter { it.availability(context) != Availability.UNAVAILABLE }
            .take(DailyChallenges.PER_DAY)

        // Desbloqueamos reglas mientras se cumplan todas las que ya están activas
        unlockedRulesCount = unlockedRulesCount.coerceIn(1, rules.size)
        var evaluated = evaluate(rules.take(unlockedRulesCount), text)
        while (evaluated.all { it.isMet } && unlockedRulesCount < rules.size) {
            unlockedRulesCount++
            evaluated = evaluate(rules.take(unlockedRulesCount), text)
        }

        // Reloj y puntos: cada reto visible tiene su reloj; al cumplirlo por primera vez se apuntan los puntos
        evaluated = evaluated.map { item ->
            if (item.isLoading) return@map item
            val current = progress.getOrPut(item.rule.id) { RuleProgress() }
            val updated = if (item.isMet) current.complete() else current
            progress[item.rule.id] = updated
            item.copy(secondsLeft = updated.secondsLeft, points = updated.points)
        }

        _uiState.value = EmailGameUiState(
            currentText = text,
            score = EmailGameScoring.total(progress.values),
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
