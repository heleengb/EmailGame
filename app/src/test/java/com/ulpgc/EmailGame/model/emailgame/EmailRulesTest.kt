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

    /** Un contexto inventado, como si ya hubieran llegado todos los datos de Internet. */
    private val ctx = RuleContext(
        today = LocalDate.of(2026, 11, 22), // domingo
        captcha = "abcdef",
        videoTargetSeconds = 213,
        videoDurations = mapOf("dQw4w9WgXcQ" to 213, "abcdefghijk" to 213),
        countryPhoto = Remote.Ready(CountryPhoto("https://example.com/foto.jpg", listOf("España", "Spain"))),
        riddle = Remote.Ready(Riddle("¿Qué...?", "What...?", listOf("sombra", "shadow"))),
        wordleWord = Remote.Ready("moral"),
        raeWord = Remote.Ready("cúneo"),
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
    fun digitSum_sumaLosDigitosSinContarLosVideos() {
        assertTrue(RuleDigitSum.isValid("9970", ctx))
        assertFalse(RuleDigitSum.isValid("99", ctx))
        // los dígitos del id del vídeo (el 4 y el 9) no cuentan
        assertTrue(RuleDigitSum.isValid("9970 https://youtu.be/dQw4w9WgXcQ", ctx))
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
        assertTrue(RuleElements.isValid("PmC", ctx))  // 61 + 6
        assertFalse(RuleElements.isValid("Pm", ctx))
    }

    @Test
    fun elementos_cuentanTambienLosDelEnlaceDelVideo() {
        // En el id "dQw4w9WgXcQ" está la W del wolframio (74)
        assertEquals(listOf("W"), findElements("https://youtu.be/dQw4w9WgXcQ"))
        assertFalse(RuleElements.isValid("PmC https://youtu.be/dQw4w9WgXcQ", ctx)) // 67 + 74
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

    /** Comprueba que el juego se puede ganar: hay un email que cumple TODAS las reglas a la vez. */
    @Test
    fun existeUnEmailQueCumpleTodasLasReglas() {
        var email = listOf(
            "guau", "domingo", "rajoy", moonPhaseEmoji(ctx.today),
            "2024x98",            // año bisiesto y los dígitos suman 25
            "azurill", "abcdef",  // Pokémon y captcha
            "sombra", "cuneo", "brunomars", "espana", "blindinglights", "arcane", "moral",
            "LXXXVRu",            // romano: LXXXV = 85 = 17 × 5 · elementos: V(23) + Ru(44) = 67
            "https://youtu.be/abcdefghijk", // id sin mayúsculas: no suma elementos
        ).joinToString("") + "@mail.tv"

        // Rellenamos hasta que la longitud sea un número primo
        while (!isPrime(email.codePointCount(0, email.length))) email = "a$email"

        val failing = ALL_RULES.filterNot { it.isValid(email, ctx) }.map { it::class.simpleName }
        assertTrue("No se cumplen: $failing", failing.isEmpty())
    }
}
