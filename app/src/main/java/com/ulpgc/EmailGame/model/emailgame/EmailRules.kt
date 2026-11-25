package com.ulpgc.EmailGame.model.emailgame

import com.ulpgc.EmailGame.R

// ---------------------------------------------------------------
// TODAS LAS REGLAS DEL JUEGO
// Cada "object" es una regla. Su texto está en res/values*/strings.xml.
// Para añadir una nueva, copia una de estas, cambia el id, la descripción
// y la condición, y añádela a ALL_RULES (al final del archivo).
//
// Las que comparan palabras (país, Pokémon, canción...) usan containsAnyNormalized:
// da igual mayúsculas, tildes o espacios ("Bad Bunny" = "badbunny").
// ---------------------------------------------------------------

// ===== Nivel 1: calentamiento =====

object RuleMinLength : Rule {
    override val id = 1
    override val descriptionRes = R.string.rule_min_length
    override fun isValid(text: String, ctx: RuleContext) = text.length >= 8
}

object RuleIncludeNumber : Rule {
    override val id = 2
    override val descriptionRes = R.string.rule_number
    override fun isValid(text: String, ctx: RuleContext) = text.any { it.isDigit() }
}

object RuleIncludeUppercase : Rule {
    override val id = 3
    override val descriptionRes = R.string.rule_uppercase
    override fun isValid(text: String, ctx: RuleContext) = text.any { it.isUpperCase() }
}

object RuleHasAt : Rule {
    override val id = 4
    override val descriptionRes = R.string.rule_at
    override fun isValid(text: String, ctx: RuleContext) = text.count { it == '@' } == 1
}

/** Ladridos que valen para el reto del perro. */
val BARKS = listOf("guau", "woof")

object RuleBark : Rule {
    override val id = 6
    override val descriptionRes = R.string.rule_bark
    // En español se pide "guau" y en inglés "woof"; valen los dos
    override fun isValid(text: String, ctx: RuleContext) = text.containsAnyNormalized(BARKS)
}

/** Dominio de Tuvalu. */
const val TUVALU_DOMAIN = ".tv"

object RuleDomain : Rule {
    override val id = 7
    override val descriptionRes = R.string.rule_domain
    override fun isValid(text: String, ctx: RuleContext) = text.endsWith(TUVALU_DOMAIN, ignoreCase = true)
}

/** Entre la @ y el ".tv" final tiene que haber al menos una letra o número ("@.tv" no vale). */
object RuleDomainName : Rule {
    override val id = 25
    override val descriptionRes = R.string.rule_domain_name
    override val requires get() = listOf(RuleHasAt, RuleDomain)
    override fun isValid(text: String, ctx: RuleContext): Boolean {
        if ('@' !in text || !text.endsWith(TUVALU_DOMAIN, ignoreCase = true)) return false
        val between = text.substringAfterLast('@').dropLast(TUVALU_DOMAIN.length)
        return between.any { it.isLetterOrDigit() }
    }
}

// ===== Nivel 2: hay que pensar un poco =====

object RuleWeekday : Rule {
    override val id = 8
    override val descriptionRes = R.string.rule_weekday
    override fun isValid(text: String, ctx: RuleContext) = text.containsAnyNormalized(weekdayNames(ctx.today))
}

object RuleMoonPhase : Rule {
    override val id = 9
    override val descriptionRes = R.string.rule_moon
    override fun isValid(text: String, ctx: RuleContext) = text.contains(moonPhaseEmoji(ctx.today))
}

object RuleDigitSum : Rule {
    /** La suma de los dígitos tiene que ser múltiplo de este número (y mayor que 0). */
    const val MULTIPLE_OF = 13
    override val id = 10
    override val descriptionRes = R.string.rule_digit_sum
    override fun descriptionArgs(ctx: RuleContext) = listOf(MULTIPLE_OF)
    override fun isValid(text: String, ctx: RuleContext): Boolean {
        val sum = text.withoutVideoUrls().filter { it.isDigit() }.sumOf { it.digitToInt() }
        return sum > 0 && sum % MULTIPLE_OF == 0
    }
}

/** Cada partida pide una combinación de tipos distinta (sale al azar de [POKEMON_TYPE_PAIRS]). */
object RulePokemon : Rule {
    override val id = 11
    override val descriptionRes = R.string.rule_pokemon
    override fun descriptionArgs(ctx: RuleContext) =
        listOf(StringArg(ctx.pokemonTypes.first.nameRes), StringArg(ctx.pokemonTypes.second.nameRes))
    override fun isValid(text: String, ctx: RuleContext) = text.containsAnyNormalized(ctx.pokemonTypes.pokemon)
}

object RuleLeapYear : Rule {
    override val id = 12
    override val descriptionRes = R.string.rule_leap_year
    override fun isValid(text: String, ctx: RuleContext) =
        Regex("\\d+").findAll(text.withoutVideoUrls())
            .mapNotNull { it.value.toLongOrNull() }
            .any { isLeapYear(it) }
}

object RuleCaptcha : Rule {
    override val id = 13
    override val descriptionRes = R.string.rule_captcha
    override fun extra(ctx: RuleContext) = RuleExtra.Captcha(ctx.captcha)
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.captcha.isNotEmpty() && text.contains(ctx.captcha, ignoreCase = true)
}

/** La 12ª letra del alfabeto griego: μ (mu). Al ponerla suena un audio (lo hace la View). */
object RuleGreekLetter : Rule {
    override val id = 26
    override val descriptionRes = R.string.rule_greek_letter
    override fun isValid(text: String, ctx: RuleContext) = text.any { it in GREEK_MU }
}

// ===== Nivel 3: toca buscar fuera =====

object RuleRiddle : Rule {
    override val id = 14
    override val descriptionRes = R.string.rule_riddle
    override fun availability(ctx: RuleContext) = ctx.riddle.availability
    override fun extra(ctx: RuleContext) =
        ctx.riddle.valueOrNull()?.let { RuleExtra.Text(es = it.questionEs, en = it.questionEn) }
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.riddle.valueOrNull()?.let { text.containsAnyNormalized(it.answers) } ?: false
}

/** Palabra del día del diccionario: de la RAE en español y de Merriam-Webster en inglés. */
object RuleWordOfTheDay : Rule {
    override val id = 15
    override val descriptionRes = R.string.rule_word_of_the_day
    override fun availability(ctx: RuleContext) = ctx.wordOfTheDay.availability
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.wordOfTheDay.valueOrNull()?.let { text.containsAnyNormalized(listOf(it)) } ?: false
}

object RuleSpotifyArtist : Rule {
    override val id = 16
    override val descriptionRes = R.string.rule_spotify_artist
    override fun availability(ctx: RuleContext) = ctx.spotifyTopArtist.availability
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.spotifyTopArtist.valueOrNull()?.let { text.containsAnyNormalized(listOf(it)) } ?: false
}

object RuleCountryPhoto : Rule {
    override val id = 17
    override val descriptionRes = R.string.rule_country_photo
    override fun availability(ctx: RuleContext) = ctx.countryPhoto.availability
    override fun extra(ctx: RuleContext) =
        ctx.countryPhoto.valueOrNull()?.let { RuleExtra.Image(it.imageUrl, it.is360) }
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.countryPhoto.valueOrNull()?.let { text.containsAnyNormalized(it.answers) } ?: false
}

object RuleRomanDivisible : Rule {
    const val DIVISOR = 17
    override val id = 18
    override val descriptionRes = R.string.rule_roman_divisible
    override fun descriptionArgs(ctx: RuleContext) = listOf(DIVISOR)
    override fun isValid(text: String, ctx: RuleContext) =
        findRomanNumerals(text.withoutVideoUrls()).any { it % DIVISOR == 0 }
}

object RuleSpotifySong : Rule {
    override val id = 19
    override val descriptionRes = R.string.rule_spotify_song
    override fun availability(ctx: RuleContext) = ctx.spotifyTopSong.availability
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.spotifyTopSong.valueOrNull()?.let { text.containsAnyNormalized(listOf(it)) } ?: false
}

object RuleSeries : Rule {
    /** Nota mínima que debe tener la serie en IMDb. */
    const val MIN_RATING = 9.0
    override val id = 20
    override val descriptionRes = R.string.rule_series
    override fun descriptionArgs(ctx: RuleContext) = listOf(MIN_RATING.toString())
    override fun availability(ctx: RuleContext) = ctx.seriesRatings.availability
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.seriesRatings.valueOrNull()
            ?.let { ratings -> text.containsAnyNormalized(ratings.filterValues { it >= MIN_RATING }.keys) }
            ?: false
}

object RuleMorse : Rule {
    override val id = 27
    override val descriptionRes = R.string.rule_morse
    override fun descriptionArgs(ctx: RuleContext) = listOf(ctx.morseWord)
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.morseWord.isNotEmpty() && containsMorse(text, ctx.morseWord)
}

object RuleSong : Rule {
    override val id = 28
    override val descriptionRes = R.string.rule_song
    override fun descriptionArgs(ctx: RuleContext) = listOf(MIN_SONG_WORDS)
    override fun availability(ctx: RuleContext) = ctx.songLyric.availability
    override fun extra(ctx: RuleContext) = ctx.songLyric.valueOrNull()?.let {
        // El título es opcional: "— Canción (Bryant Myers)" o solo "— Bryant Myers"
        val source = if (it.song.isBlank()) it.artist else "${it.song} (${it.artist})"
        val text = "«${it.prompt}…»\n— $source"
        RuleExtra.Text(es = text, en = text)
    }
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.songLyric.valueOrNull()?.let { text.containsAnyNormalized(listOf(it.answer)) } ?: false
}

// ===== Nivel 4: modo experto =====

object RuleElements : Rule {
    const val TARGET = 112
    override val id = 21
    override val descriptionRes = R.string.rule_elements
    override fun descriptionArgs(ctx: RuleContext) = listOf(TARGET)
    // Cuenta el texto entero, también los símbolos que haya en el enlace del vídeo
    override fun isValid(text: String, ctx: RuleContext) =
        findElements(text).sumOf { ATOMIC_NUMBERS.getValue(it) } == TARGET
}

object RuleWordle : Rule {
    override val id = 22
    override val descriptionRes = R.string.rule_wordle
    override fun availability(ctx: RuleContext) = ctx.wordleWord.availability
    override fun isValid(text: String, ctx: RuleContext) =
        ctx.wordleWord.valueOrNull()?.let { text.containsAnyNormalized(listOf(it)) } ?: false
}

object RuleVideo : Rule {
    /** Margen en segundos: YouTube a veces redondea la duración un segundo arriba o abajo. */
    private const val TOLERANCE = 1
    override val id = 23
    override val descriptionRes = R.string.rule_video
    override fun descriptionArgs(ctx: RuleContext) = listOf(formatDuration(ctx.videoTargetSeconds))
    override fun isValid(text: String, ctx: RuleContext) =
        text.youtubeIds().any { videoId ->
            val seconds = ctx.videoDurations[videoId] ?: return@any false
            kotlin.math.abs(seconds - ctx.videoTargetSeconds) <= TOLERANCE
        }
}

object RulePrimeLength : Rule {
    override val id = 24
    override val descriptionRes = R.string.rule_prime_length
    // codePointCount: así un emoji cuenta como 1 carácter, no como 2
    override fun isValid(text: String, ctx: RuleContext) = isPrime(text.codePointCount(0, text.length))
}

object RuleChess : Rule {
    override val id = 29
    override val descriptionRes = R.string.rule_chess
    override fun availability(ctx: RuleContext) = ctx.chessPuzzle.availability
    override fun extra(ctx: RuleContext) =
        ctx.chessPuzzle.valueOrNull()?.let { RuleExtra.Chess(it.fen, it.imageUrl, it.playerIsWhite) }
    // Aquí SÍ importan las mayúsculas: "Bc4" (alfil) no es lo mismo que "bc4" (peón).
    // Los +, # y ! dan igual: "Qxf7" vale aunque la respuesta sea "Qxf7#".
    override fun isValid(text: String, ctx: RuleContext): Boolean {
        val puzzle = ctx.chessPuzzle.valueOrNull() ?: return false
        val clean = cleanChessMove(text)
        return puzzle.answers.map(::cleanChessMove).any { it.isNotEmpty() && it in clean }
    }
}

/** Orden en que se van desbloqueando las reglas (de más fácil a más difícil). */
val ALL_RULES: List<Rule> = listOf(
    // Nivel 1
    RuleMinLength,
    RuleIncludeNumber,
    RuleIncludeUppercase,
    RuleHasAt,
    RuleBark,
    RuleDomain,
    RuleDomainName,
    // Nivel 2
    RuleWeekday,
    RuleMoonPhase,
    RuleDigitSum,
    RulePokemon,
    RuleLeapYear,
    RuleCaptcha,
    RuleGreekLetter,
    // Nivel 3
    RuleRiddle,
    RuleWordOfTheDay,
    RuleSpotifyArtist,
    RuleCountryPhoto,
    RuleRomanDivisible,
    RuleSpotifySong,
    RuleSeries,
    RuleMorse,
    RuleSong,
    // Nivel 4
    RuleElements,
    RuleWordle,
    RuleVideo,
    RuleChess,
    RulePrimeLength,
)
