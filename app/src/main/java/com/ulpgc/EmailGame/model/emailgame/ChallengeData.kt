package com.ulpgc.EmailGame.model.emailgame

import androidx.annotation.StringRes
import com.ulpgc.EmailGame.R
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.math.floor
import kotlin.random.Random

// ---------------------------------------------------------------
// DATOS Y CÁLCULOS QUE USAN LAS REGLAS (sin Internet)
// ---------------------------------------------------------------

// --- Tabla periódica ---

/** Símbolos de los elementos, en orden: el número atómico es su posición + 1. */
private val ELEMENT_SYMBOLS = listOf(
    "H", "He", "Li", "Be", "B", "C", "N", "O", "F", "Ne",
    "Na", "Mg", "Al", "Si", "P", "S", "Cl", "Ar", "K", "Ca",
    "Sc", "Ti", "V", "Cr", "Mn", "Fe", "Co", "Ni", "Cu", "Zn",
    "Ga", "Ge", "As", "Se", "Br", "Kr", "Rb", "Sr", "Y", "Zr",
    "Nb", "Mo", "Tc", "Ru", "Rh", "Pd", "Ag", "Cd", "In", "Sn",
    "Sb", "Te", "I", "Xe", "Cs", "Ba", "La", "Ce", "Pr", "Nd",
    "Pm", "Sm", "Eu", "Gd", "Tb", "Dy", "Ho", "Er", "Tm", "Yb",
    "Lu", "Hf", "Ta", "W", "Re", "Os", "Ir", "Pt", "Au", "Hg",
    "Tl", "Pb", "Bi", "Po", "At", "Rn", "Fr", "Ra", "Ac", "Th",
    "Pa", "U", "Np", "Pu", "Am", "Cm", "Bk", "Cf", "Es", "Fm",
    "Md", "No", "Lr", "Rf", "Db", "Sg", "Bh", "Hs", "Mt", "Ds",
    "Rg", "Cn", "Nh", "Fl", "Mc", "Lv", "Ts", "Og",
)

val ATOMIC_NUMBERS: Map<String, Int> =
    ELEMENT_SYMBOLS.withIndex().associate { (index, symbol) -> symbol to index + 1 }

/**
 * Busca los símbolos químicos del texto. Cada símbolo empieza por mayúscula:
 * primero se prueba con dos letras ("Ca") y, si no existe, con una ("C").
 * Ej: "PmCa" → [Pm, Ca]
 */
fun findElements(text: String): List<String> {
    val found = mutableListOf<String>()
    var i = 0
    while (i < text.length) {
        val two = if (i + 1 < text.length) text.substring(i, i + 2) else ""
        val one = text[i].toString()
        when {
            text[i].isUpperCase() && text.getOrNull(i + 1)?.isLowerCase() == true && two in ATOMIC_NUMBERS -> {
                found += two
                i += 2
            }
            text[i].isUpperCase() && one in ATOMIC_NUMBERS -> {
                found += one
                i++
            }
            else -> i++
        }
    }
    return found
}

// --- Números romanos ---

private val ROMAN_VALUES = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)

/** Convierte un número romano bien escrito ("XIV") a entero, o null si no es válido ("IIII"). */
fun romanToInt(roman: String): Int? {
    if (roman.isEmpty() || roman.any { it !in ROMAN_VALUES }) return null
    var total = 0
    for (i in roman.indices) {
        val value = ROMAN_VALUES.getValue(roman[i])
        val next = roman.getOrNull(i + 1)?.let { ROMAN_VALUES.getValue(it) } ?: 0
        total += if (value < next) -value else value
    }
    // Solo vale si al volver a escribirlo sale igual (descarta "IIII", "VX", "IC"...)
    return total.takeIf { it in 1..3999 && intToRoman(it) == roman }
}

fun intToRoman(number: Int): String {
    val parts = listOf(
        1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC",
        50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
    )
    var rest = number
    return buildString {
        for ((value, symbol) in parts) {
            while (rest >= value) { append(symbol); rest -= value }
        }
    }
}

/**
 * Los números romanos del texto: cada grupo seguido de letras I V X L C D M en mayúscula.
 * Los grupos que no son un número romano válido ("IIII") no cuentan.
 * Ej: "LXX y C" → [70, 100]
 */
fun findRomanNumerals(text: String): List<Int> =
    Regex("[IVXLCDM]+").findAll(text).mapNotNull { romanToInt(it.value) }.toList()

// --- Fase de la luna ---

/** Los 8 emojis de las fases, empezando por la luna nueva. */
val MOON_PHASES = listOf("🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘")

private const val SYNODIC_MONTH_DAYS = 29.530588853
private val KNOWN_NEW_MOON: LocalDateTime = LocalDateTime.of(2000, 1, 6, 18, 14)

/** El emoji de la fase de la luna de ese día (calculado a mediodía, hora UTC). */
fun moonPhaseEmoji(date: LocalDate): String {
    val noon = date.atTime(12, 0)
    val days = Duration.between(KNOWN_NEW_MOON.toInstant(ZoneOffset.UTC), noon.toInstant(ZoneOffset.UTC))
        .toMinutes() / (60.0 * 24.0)
    val age = ((days % SYNODIC_MONTH_DAYS) + SYNODIC_MONTH_DAYS) % SYNODIC_MONTH_DAYS
    val index = floor(age / SYNODIC_MONTH_DAYS * 8 + 0.5).toInt() % 8
    return MOON_PHASES[index]
}

// --- Días de la semana (en español e inglés) ---

private val WEEKDAYS_ES = listOf("lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo")
private val WEEKDAYS_EN = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")

fun weekdayNames(date: LocalDate): List<String> {
    val index = date.dayOfWeek.value - 1 // lunes = 0
    return listOf(WEEKDAYS_ES[index], WEEKDAYS_EN[index])
}

// --- Pokémon con dos tipos ---

/** Tipos Pokémon. El nombre traducido está en strings.xml. */
enum class PokemonType(@StringRes val nameRes: Int) {
    NORMAL(R.string.pokemon_type_normal),
    FIRE(R.string.pokemon_type_fire),
    WATER(R.string.pokemon_type_water),
    GRASS(R.string.pokemon_type_grass),
    ELECTRIC(R.string.pokemon_type_electric),
    ICE(R.string.pokemon_type_ice),
    GROUND(R.string.pokemon_type_ground),
    FLYING(R.string.pokemon_type_flying),
    POISON(R.string.pokemon_type_poison),
    BUG(R.string.pokemon_type_bug),
    ROCK(R.string.pokemon_type_rock),
    GHOST(R.string.pokemon_type_ghost),
    PSYCHIC(R.string.pokemon_type_psychic),
    DRAGON(R.string.pokemon_type_dragon),
    DARK(R.string.pokemon_type_dark),
    STEEL(R.string.pokemon_type_steel),
    FAIRY(R.string.pokemon_type_fairy),
}

/** Una combinación de dos tipos y los Pokémon que la tienen (vale cualquiera de ellos). */
data class PokemonTypePair(val first: PokemonType, val second: PokemonType, val pokemon: List<String>)

/** Combinaciones que pueden salir en el reto del Pokémon (cada partida coge una al azar). */
val POKEMON_TYPE_PAIRS: List<PokemonTypePair> = listOf(
    PokemonTypePair(PokemonType.NORMAL, PokemonType.FAIRY, listOf("Jigglypuff", "Wigglytuff", "Igglybuff", "Azurill", "Mega Audino")),
    PokemonTypePair(PokemonType.FIRE, PokemonType.FLYING, listOf("Charizard", "Moltres", "Ho-Oh", "Fletchinder", "Talonflame")),
    PokemonTypePair(PokemonType.WATER, PokemonType.GROUND, listOf("Wooper", "Quagsire", "Marshtomp", "Swampert", "Barboach", "Whiscash", "Gastrodon", "Palpitoad", "Seismitoad")),
    PokemonTypePair(PokemonType.GRASS, PokemonType.POISON, listOf("Bulbasaur", "Ivysaur", "Venusaur", "Oddish", "Gloom", "Vileplume", "Bellsprout", "Weepinbell", "Victreebel", "Roselia", "Roserade", "Budew", "Foongus", "Amoonguss")),
    PokemonTypePair(PokemonType.BUG, PokemonType.FLYING, listOf("Butterfree", "Scyther", "Ledyba", "Ledian", "Yanma", "Beautifly", "Ninjask", "Mothim", "Vivillon")),
    PokemonTypePair(PokemonType.GHOST, PokemonType.POISON, listOf("Gastly", "Haunter", "Gengar")),
    PokemonTypePair(PokemonType.ROCK, PokemonType.GROUND, listOf("Geodude", "Graveler", "Golem", "Onix", "Rhyhorn", "Rhydon", "Rhyperior", "Larvitar")),
    PokemonTypePair(PokemonType.WATER, PokemonType.FLYING, listOf("Gyarados", "Wingull", "Pelipper", "Mantine", "Mantyke", "Ducklett", "Swanna")),
    PokemonTypePair(PokemonType.ELECTRIC, PokemonType.STEEL, listOf("Magnemite", "Magneton", "Magnezone", "Togedemaru")),
    PokemonTypePair(PokemonType.PSYCHIC, PokemonType.FAIRY, listOf("Mr. Mime", "Mime Jr.", "Ralts", "Kirlia", "Gardevoir", "Tapu Lele", "Hatterene")),
    PokemonTypePair(PokemonType.DRAGON, PokemonType.GROUND, listOf("Gible", "Gabite", "Garchomp", "Vibrava", "Flygon", "Zygarde")),
    PokemonTypePair(PokemonType.ICE, PokemonType.FLYING, listOf("Articuno", "Delibird")),
    PokemonTypePair(PokemonType.DARK, PokemonType.FLYING, listOf("Murkrow", "Honchkrow", "Vullaby", "Mandibuzz", "Yveltal")),
    PokemonTypePair(PokemonType.STEEL, PokemonType.PSYCHIC, listOf("Bronzor", "Bronzong", "Beldum", "Metang", "Metagross", "Jirachi")),
    PokemonTypePair(PokemonType.WATER, PokemonType.ICE, listOf("Lapras", "Dewgong", "Cloyster", "Spheal", "Sealeo", "Walrein")),
    PokemonTypePair(PokemonType.BUG, PokemonType.STEEL, listOf("Scizor", "Forretress", "Escavalier", "Durant")),
)

// --- Series y su nota en IMDb ---

/**
 * Lista de reserva: las series de verdad se leen de Firestore (colección "series"), donde se
 * pueden cambiar las notas sin sacar otra versión de la app. Esta solo se usa si Firestore falla
 * o la colección está vacía.
 */
val DEFAULT_SERIES_IMDB_RATINGS: Map<String, Double> = mapOf(
    // Por encima de 9.0
    "Breaking Bad" to 9.5,
    "Planet Earth II" to 9.4,
    "Band of Brothers" to 9.4,
    "Chernobyl" to 9.3,
    "The Wire" to 9.3,
    "Avatar: The Last Airbender" to 9.3,
    "The Sopranos" to 9.2,
    "Game of Thrones" to 9.2,
    "Rick and Morty" to 9.1,
    "Fullmetal Alchemist: Brotherhood" to 9.1,
    "Attack on Titan" to 9.1,
    // 9.0 o menos
    "Better Call Saul" to 9.0,
    "Arcane" to 9.0,
    "Friends" to 8.9,
    "Seinfeld" to 8.9,
    "True Detective" to 8.9,
    "Death Note" to 8.9,
    "Narcos" to 8.8,
    "Succession" to 8.8,
    "The Simpsons" to 8.7,
    "Los Simpson" to 8.7,
    "Dark" to 8.7,
    "Peaky Blinders" to 8.7,
    "Black Mirror" to 8.7,
    "House" to 8.7,
    "Stranger Things" to 8.6,
    "The Boys" to 8.6,
    "The Crown" to 8.6,
    "Dexter" to 8.6,
    "Vikings" to 8.5,
    "Mr. Robot" to 8.5,
    "Modern Family" to 8.5,
    "Brooklyn Nine-Nine" to 8.4,
    "Lost" to 8.3,
    "Perdidos" to 8.3,
    "Prison Break" to 8.3,
    "How I Met Your Mother" to 8.3,
    "Euphoria" to 8.3,
    "La casa de papel" to 8.2,
    "Money Heist" to 8.2,
    "The Big Bang Theory" to 8.2,
    "The Walking Dead" to 8.1,
    "Squid Game" to 8.0,
    "El juego del calamar" to 8.0,
    "Wednesday" to 8.0,
    "Miércoles" to 8.0,
    "Grey's Anatomy" to 7.6,
    "Anatomía de Grey" to 7.6,
    "Élite" to 7.3,
)

// --- Captcha ---

/** Sin letras que se confunden (l, 1, o, 0, i). Solo minúsculas. */
private const val CAPTCHA_CHARS = "abcdefghjkmnpqrstuvwxyz23456789"

fun newCaptcha(length: Int = 6, random: Random = Random.Default): String =
    (1..length).map { CAPTCHA_CHARS[random.nextInt(CAPTCHA_CHARS.length)] }.joinToString("")

// --- Vídeo ---

/** Duración al azar para el reto del vídeo: entre 2:00 y 5:59 (lo que dura una canción). */
fun randomVideoSeconds(random: Random = Random.Default): Int = random.nextInt(120, 360)

fun formatDuration(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

// --- Números primos ---

fun isPrime(n: Int): Boolean {
    if (n < 2) return false
    var d = 2
    while (d * d <= n) {
        if (n % d == 0) return false
        d++
    }
    return true
}

fun isLeapYear(year: Long): Boolean = year > 0 && (year % 4 == 0L && (year % 100 != 0L || year % 400 == 0L))

// --- Código morse ---

/** Palabras que pueden salir en el reto del morse (app en español). */
val MORSE_WORDS = listOf(
    "pelete", "magua", "fisco", "fleje", "guagua", "papas arrugadas",
    "baifo", "tolete", "enyescarse", "trancazo", "pan comido", "jilorio", "chacho",
    "naife", "pella de gofio", "que emboste", "estoy enralado", "cotufas", "chicharrero", "conejero"
)

/** Palabras que pueden salir en el reto del morse (app en inglés). */
val MORSE_WORDS_EN = listOf(
    "hello world", "pizza", "banana", "rubber duck", "sandwich", "pancake", "potato",
    "jellyfish", "cheeseburger", "penguin", "spaghetti", "dinosaur", "marshmallow",
    "couch potato", "piece of cake", "hot dog", "cool beans", "no way", "bubble tea", "flip flops",
)

private val MORSE_CODE: Map<Char, String> = mapOf(
    'a' to ".-", 'b' to "-...", 'c' to "-.-.", 'd' to "-..", 'e' to ".", 'f' to "..-.",
    'g' to "--.", 'h' to "....", 'i' to "..", 'j' to ".---", 'k' to "-.-", 'l' to ".-..",
    'm' to "--", 'n' to "-.", 'o' to "---", 'p' to ".--.", 'q' to "--.-", 'r' to ".-.",
    's' to "...", 't' to "-", 'u' to "..-", 'v' to "...-", 'w' to ".--", 'x' to "-..-",
    'y' to "-.--", 'z' to "--..",
    '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
    '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
)

fun toMorse(phrase: String): String =
    phrase.lowercase().trim().split(Regex("\\s+")).joinToString(" / ") { word ->
        word.mapNotNull { MORSE_CODE[it] }.joinToString(" ")
    }

/**
 * true si el texto contiene [phrase] en morse. Entre letras hay que dejar al menos un espacio
 * (o una /) y entre palabras vale espacio o "/". Acepta también los puntos y rayas que ponen
 * algunos teclados (·, •, —, –).
 */
fun containsMorse(text: String, phrase: String): Boolean {
    val clean = text
        .replace('·', '.').replace('•', '.')
        .replace('—', '-').replace('–', '-').replace('−', '-')
    val letters = phrase.lowercase().filter { it in MORSE_CODE }.map { Regex.escape(MORSE_CODE.getValue(it)) }
    if (letters.isEmpty()) return false
    // Que no haya más puntos o rayas pegados delante o detrás (si no, "..." valdría dentro de "....")
    val pattern = "(?<![.\\-])" + letters.joinToString("[\\s/]+") + "(?![.\\-])"
    return Regex(pattern).containsMatchIn(clean)
}

// --- Alfabeto griego ---

/** La 12ª letra del alfabeto griego (mu): minúscula, mayúscula y el "µ" (micro) de muchos teclados. */
val GREEK_MU = listOf('μ', 'µ')

// --- Ajedrez ---

/** Quita los adornos de una jugada ("Qxf7#!" → "Qxf7") para comparar solo la jugada. */
fun cleanChessMove(move: String): String = move.filterNot { it in "+#!? " }
