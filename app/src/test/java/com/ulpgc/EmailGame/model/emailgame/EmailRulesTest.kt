package com.ulpgc.EmailGame.model.emailgame

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

// Tests: pequeños programas que comprueban que las reglas funcionan.
// Se ejecutan con el botón verde ▶ que aparece junto a cada @Test.
class EmailRulesTest {

    /** Un contexto inventado, como si ya hubieran llegado los datos de Internet. */
    private val ctx = RuleContext(
        today = LocalDate.of(2026, 11, 22), // domingo
        captcha = "abcdef",
        videoTargetSeconds = 213,
        videoDurations = mapOf("dQw4w9WgXcQ" to 213, "abcdefghijk" to 213),
        countryPhoto = Remote.Ready(CountryPhoto("https://example.com/foto.jpg", listOf("España", "Spain"))),
        riddle = Remote.Ready(Riddle("¿Qué...?", "What...?", listOf("sombra", "shadow"))),
        chessPuzzle = Remote.Ready(
            ChessPuzzle(
                fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
                imageUrl = null,
                playerIsWhite = true,
                answers = listOf("Qxf7#", "Dxf7#"),
            )
        ),
        songLyric = Remote.Ready(SongLyric("Bryant Myers", "Canción", "empieza así", "uno dos tres cuatro cinco seis")),
        seriesRatings = Remote.Ready(mapOf("Breaking Bad" to 9.5, "Arcane" to 9.0, "Friends" to 8.9)),
        morseWord = "sigma",
        wordleWord = Remote.Ready("moral"),
        wordOfTheDay = Remote.Ready("cúneo"),
        spotifyTopArtist = Remote.Ready("Bruno Mars"),
        spotifyTopSong = Remote.Ready("Blinding Lights"),
    )

    @Test
    fun minLength_funciona() {
        assertFalse(RuleMinLength.isValid("abc", ctx))
        assertTrue(RuleMinLength.isValid("abcdefgh", ctx))
    }

    @Test
    fun hasAt_exigeUnaSolaArroba() {
        assertFalse(RuleHasAt.isValid("sinArroba", ctx))
        assertTrue(RuleHasAt.isValid("hola@mail", ctx))
        assertFalse(RuleHasAt.isValid("a@b@c", ctx))
    }

    @Test
    fun noHayIdsRepetidos() {
        val ids = ALL_RULES.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun normalized_ignoraMayusculasTildesYEspacios() {
        assertEquals("badbunny", "Bád Bunny".normalized())
        assertTrue("xxBRUNO-marsxx".containsAnyNormalized(listOf("Bruno Mars")))
    }

    @Test
    fun weekday_aceptaEspanolEIngles() {
        assertTrue(RuleWeekday.isValid("hoy es domingo", ctx))
        assertTrue(RuleWeekday.isValid("SUNDAY", ctx))
        assertFalse(RuleWeekday.isValid("lunes", ctx))
    }

    @Test
    fun digitSum_tieneQueSerMultiploDe13() {
        assertTrue(RuleDigitSum.isValid("94", ctx))     // 13
        assertTrue(RuleDigitSum.isValid("9980", ctx))   // 26
        assertFalse(RuleDigitSum.isValid("99", ctx))    // 18
        assertFalse(RuleDigitSum.isValid("000", ctx))   // 0 no vale
        // los dígitos del id del vídeo (el 4 y el 9) no cuentan
        assertTrue(RuleDigitSum.isValid("94 https://youtu.be/dQw4w9WgXcQ", ctx))
    }

    @Test
    fun letraGriega_esLaMu() {
        assertTrue(RuleGreekLetter.isValid("aμb", ctx))
        assertFalse(RuleGreekLetter.isValid("Μ", ctx))  // la mayúscula griega no vale (se confunde con la M)
        assertTrue(RuleGreekLetter.isValid("µ", ctx))   // micro del teclado
        assertFalse(RuleGreekLetter.isValid("mu", ctx))
        assertFalse(RuleGreekLetter.isValid("λ", ctx))  // la 11ª
    }

    @Test
    fun morse_seTraduceYSeReconoce() {
        assertEquals("... .. --. -- .-", toMorse("sigma"))
        assertEquals("- .-. .- .-.. .- .-.. . .-. --- / - .-. .- .-.. .- .-.. .-", toMorse("tralalero tralala"))
        assertTrue(RuleMorse.isValid("hola ... .. --. -- .- @mail.tv", ctx))
        assertTrue(RuleMorse.isValid("··· ·· ——· —— ·—", ctx))    // puntos y rayas del teclado
        assertFalse(RuleMorse.isValid("....--.--.-", ctx))         // sin separar las letras
        assertFalse(RuleMorse.isValid(".... .. --. -- .-", ctx))   // la primera letra es una H
        assertTrue(containsMorse("- .-. .- / - .-. .-", "tra tra"))
        assertTrue(containsMorse("- .-. .- - .-. .-", "tra tra"))
        // todas las palabras de la lista se pueden escribir
        (MORSE_WORDS + MORSE_WORDS_EN).forEach { assertTrue(it, containsMorse(toMorse(it), it)) }
    }

    @Test
    fun ajedrez_importanLasMayusculasPeroNoLosAdornos() {
        assertTrue(RuleChess.isValid("juego Qxf7#", ctx))
        assertTrue(RuleChess.isValid("Qxf7", ctx))
        assertTrue(RuleChess.isValid("Dxf7+", ctx))     // en español (D = dama)
        assertFalse(RuleChess.isValid("qxf7", ctx))     // en minúscula sería un peón
        assertFalse(RuleChess.isValid("Qf7", ctx))      // falta la x de la captura
    }

    @Test
    fun ajedrez_elFenSeLeeBien() {
        val board = com.ulpgc.EmailGame.view.minigames.emailgame.parseFenBoard(
            "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4"
        )!!
        assertEquals('r', board[0][0])   // a8
        assertEquals('Q', board[3][7])   // h5
        assertEquals(null, board[4][0])  // a4 vacía
        assertNull(com.ulpgc.EmailGame.view.minigames.emailgame.parseFenBoard("8/8/8"))
    }

    @Test
    fun cancion_daIgualMayusculasYComas() {
        assertTrue(RuleSong.isValid("UnoDos, tres cuatro cinco SEIS", ctx))
        assertFalse(RuleSong.isValid("uno dos tres", ctx))
    }

    @Test
    fun leapYear_funciona() {
        assertTrue(RuleLeapYear.isValid("nací en 2000", ctx))
        assertFalse(RuleLeapYear.isValid("1900", ctx)) // múltiplo de 100 pero no de 400
        assertTrue(RuleLeapYear.isValid("2024", ctx))
    }

    @Test
    fun romanos_seLeenBienYSeMultiplican() {
        assertEquals(14, romanToInt("XIV"))
        assertNull(romanToInt("IIII"))
        assertEquals(listOf(70, 100), findRomanNumerals("LXX y C"))
        assertTrue(RuleRomanDivisible.isValid("XVII", ctx))     // 17
        assertTrue(RuleRomanDivisible.isValid("M y LXXXV", ctx)) // 85 = 17 × 5
        assertFalse(RuleRomanDivisible.isValid("XVI", ctx))
        assertFalse(RuleRomanDivisible.isValid("sin romanos", ctx))
    }

    @Test
    fun dominio_tieneQueSerDeTuvaluYConNombre() {
        assertTrue(RuleDomain.isValid("yo@mail.tv", ctx))
        assertFalse(RuleDomain.isValid("yo@mail.com", ctx))
        assertTrue(RuleDomainName.isValid("yo@m.tv", ctx))
        assertFalse(RuleDomainName.isValid("yo@.tv", ctx))
        assertFalse(RuleDomainName.isValid("yo@-_.tv", ctx))
        assertFalse(RuleDomainName.isValid("mail.tv", ctx)) // sin @
    }

    @Test
    fun serie_tieneQueTenerUn9OMas() {
        assertTrue(RuleSeries.isValid("breaking bad", ctx))  // 9.5
        assertTrue(RuleSeries.isValid("arcane", ctx))        // 9.0
        assertFalse(RuleSeries.isValid("friends", ctx))      // 8.9
    }

    @Test
    fun elementos_prefierenElSimboloDeDosLetras() {
        assertEquals(listOf("Pm", "C"), findElements("PmC"))
        assertEquals(listOf("Ca"), findElements("Ca"))
        assertTrue(RuleElements.isValid("Cn", ctx))    // copernicio = 112
        assertTrue(RuleElements.isValid("VAc", ctx))   // 23 + 89
        assertFalse(RuleElements.isValid("PmC", ctx))  // 67
    }

    @Test
    fun elementos_cuentanTambienLosDelEnlaceDelVideo() {
        // En el id "dQw4w9WgXcQ" está la W del wolframio (74)
        assertEquals(listOf("W"), findElements("https://youtu.be/dQw4w9WgXcQ"))
        assertFalse(RuleElements.isValid("Cn https://youtu.be/dQw4w9WgXcQ", ctx)) // 112 + 74
    }

    @Test
    fun luna_devuelveLaFaseCorrecta() {
        assertEquals("🌕", moonPhaseEmoji(LocalDate.of(2024, 4, 23))) // luna llena
        assertEquals("🌑", moonPhaseEmoji(LocalDate.of(2024, 4, 8)))  // luna nueva (eclipse)
    }

    @Test
    fun video_compruebaLaDuracion() {
        assertTrue(RuleVideo.isValid("mira https://youtu.be/dQw4w9WgXcQ", ctx))
        assertTrue(RuleVideo.isValid("www.youtube.com/watch?v=dQw4w9WgXcQ", ctx))
        assertFalse(RuleVideo.isValid("https://youtu.be/aaaaaaaaaaa", ctx))
        assertFalse(RuleVideo.isValid("sin vídeo", ctx.copy(videoTargetSeconds = 300)))
    }

    @Test
    fun reglasConDatosDeFuera_seSaltanSiFallan() {
        val sinDatos = ctx.copy(wordleWord = Remote.Failed, riddle = Remote.Loading)
        assertEquals(Availability.UNAVAILABLE, RuleWordle.availability(sinDatos))
        assertEquals(Availability.LOADING, RuleRiddle.availability(sinDatos))
        assertFalse(RuleWordle.isValid("moral", sinDatos))
    }

    @Test
    fun primo_cuentaLosEmojisComoUnCaracter() {
        assertTrue(RulePrimeLength.isValid("ab🌕", ctx)) // 3 caracteres
        assertFalse(RulePrimeLength.isValid("abcd", ctx))
    }

    @Test
    fun series_usaLasNotasDeFirestore() {
        assertTrue(RuleSeries.isValid("vi arcane ayer", ctx))
        assertFalse(RuleSeries.isValid("friends", ctx)) // 8.9 < 9
        // Si la nota sube en Firestore, pasa a valer sin cambiar la app
        val subida = ctx.copy(seriesRatings = Remote.Ready(mapOf("Friends" to 9.1)))
        assertTrue(RuleSeries.isValid("friends", subida))
        assertEquals(Availability.LOADING, RuleSeries.availability(ctx.copy(seriesRatings = Remote.Loading)))
    }

    @Test
    fun pokemon_dependeDeLosTiposDeLaPartida() {
        val fuegoVolador = ctx.copy(pokemonTypes = POKEMON_TYPE_PAIRS.first { it.first == PokemonType.FIRE })
        assertTrue(RulePokemon.isValid("xxCharizardxx", fuegoVolador))
        assertFalse(RulePokemon.isValid("Azurill", fuegoVolador))
        // Todas las combinaciones son distintas y tienen algún Pokémon
        assertEquals(POKEMON_TYPE_PAIRS.size, POKEMON_TYPE_PAIRS.map { setOf(it.first, it.second) }.toSet().size)
        assertTrue(POKEMON_TYPE_PAIRS.all { it.pokemon.isNotEmpty() && it.first != it.second })
    }

    /** Comprueba que el juego se puede ganar: hay un email que cumple TODAS las reglas a la vez. */
    @Test
    fun existeUnEmailQueCumpleTodasLasReglas() {
        var email = listOf(
            "guau", "domingo", moonPhaseEmoji(ctx.today),
            "2024x92",            // año bisiesto · dígitos: 2+0+2+4+9+2 + el 7 de Qxf7 = 26 (2 × 13)
            "azurill", "abcdef",  // Pokémon y captcha
            "sombra", "cuneo", "brunomars", "espana", "blindinglights", "arcane", "moral",
            "LXXXVAc",            // romano: LXXXV = 85 = 17 × 5 · elementos: V(23) + Ac(89) = 112
            "μ",                  // letra griega
            "... .. --. -- .- ",  // sigma en morse
            "unodostrescuatrocincoseis", // la canción
            "Qxf7",               // ajedrez (Q no es un elemento químico)
            "https://youtu.be/abcdefghijk", // id sin mayúsculas: no suma elementos
        ).joinToString("") + "@mail.tv"

        // Rellenamos hasta que la longitud sea un número primo
        while (!isPrime(email.codePointCount(0, email.length))) email = "a$email"

        val failing = ALL_RULES.filterNot { it.isValid(email, ctx) }.map { it::class.simpleName }
        assertTrue("No se cumplen: $failing", failing.isEmpty())
    }
}
