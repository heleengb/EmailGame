package com.ulpgc.EmailGame.model.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.EmailGame.model.AppLanguage
import com.ulpgc.EmailGame.model.emailgame.ChessPuzzle
import com.ulpgc.EmailGame.model.emailgame.CountryPhoto
import com.ulpgc.EmailGame.model.emailgame.MIN_SONG_WORDS
import com.ulpgc.EmailGame.model.emailgame.Riddle
import com.ulpgc.EmailGame.model.emailgame.SongLyric
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Datos que necesitan los retos del juego del email.
 * Unos están en Firestore (fotos de países, acertijos) y otros se sacan de páginas web.
 *
 * Todas las funciones devuelven null si algo falla (sin Internet, la web ha cambiado,
 * la colección está vacía...). En ese caso el juego se salta ese reto.
 */
class ChallengeRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    // Hilo donde se descargan las webs. Se pasa desde fuera para poder cambiarlo en los tests.
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    // ---------- Firestore ----------

    /**
     * Una foto de país al azar.
     * Documento: { imageUrl: "https://...", answers: ["españa", "spain"], is360: false }
     * (is360 es opcional: ponlo a true si la foto es panorámica 360º).
     */
    suspend fun randomCountryPhoto(): CountryPhoto? = runCatching {
        db.collection(COUNTRY_PHOTOS).get().await().documents
            .mapNotNull { doc ->
                val url = doc.getString("imageUrl")
                val answers = doc.stringList("answers")
                if (url.isNullOrBlank() || answers.isEmpty()) null
                else CountryPhoto(url, answers, is360 = doc.getBoolean("is360") ?: false)
            }
            .randomOrNull()
    }.orNullLogging("la foto del país")

    /** Un acertijo al azar. Documento: { questionEs: "...", questionEn: "...", answers: ["..."] } */
    suspend fun randomRiddle(): Riddle? = runCatching {
        db.collection(RIDDLES).get().await().documents
            .mapNotNull { doc ->
                val es = doc.getString("questionEs").orEmpty()
                val en = doc.getString("questionEn").orEmpty()
                val answers = doc.stringList("answers")
                if ((es.isBlank() && en.isBlank()) || answers.isEmpty()) null
                // Si falta un idioma, se usa el otro
                else Riddle(questionEs = es.ifBlank { en }, questionEn = en.ifBlank { es }, answers = answers)
            }
            .randomOrNull()
    }.orNullLogging("el acertijo")

    /**
     * Una posición de ajedrez al azar.
     * Documento: { fen: "r1bqkb1r/...", imageUrl: "https://..." (si no hay fen),
     *              side: "white" | "black", answers: ["Qxf7#", "Dxf7#"] }
     * Si no hay "side", se usa el turno que dice el FEN.
     */
    suspend fun randomChessPuzzle(): ChessPuzzle? = runCatching {
        db.collection(CHESS_PUZZLES).get().await().documents
            .mapNotNull { doc ->
                val fen = doc.getString("fen")?.trim()?.takeIf { it.isNotBlank() }
                val url = doc.getString("imageUrl")?.trim()?.takeIf { it.isNotBlank() }
                val answers = doc.stringList("answers")
                val side = doc.getString("side")?.lowercase()
                    ?: fen?.split(" ")?.getOrNull(1)?.let { if (it == "b") "black" else "white" }
                if ((fen == null && url == null) || answers.isEmpty() || side == null) null
                else ChessPuzzle(fen = fen, imageUrl = url, playerIsWhite = side != "black", answers = answers)
            }
            .randomOrNull()
    }.orNullLogging("la posición de ajedrez")

    /**
     * Un trozo de canción al azar, en el idioma de la app.
     * Documento: { artist: "Bryant Myers", song: "...", prompt: "lo que se enseña", answer: "cómo sigue",
     *              language: "es" | "en" (opcional; si no está, es "es") }
     * Se ignoran las que tengan menos de MIN_SONG_WORDS palabras en "answer".
     * Si no hay ninguna en ese idioma, sale una de cualquier idioma.
     */
    suspend fun randomSongLyric(language: AppLanguage): SongLyric? = runCatching {
        val all = db.collection(SONG_LYRICS).get().await().documents
            .mapNotNull { doc ->
                val songLanguage = doc.getString("language")?.lowercase() ?: AppLanguage.SPANISH.tag
                val prompt = doc.getString("prompt").orEmpty().trim()
                val answer = doc.getString("answer").orEmpty().trim()
                val words = answer.split(Regex("\\s+")).count { it.isNotBlank() }
                if (prompt.isBlank() || words < MIN_SONG_WORDS) null
                else songLanguage to SongLyric(
                    artist = doc.getString("artist").orEmpty().ifBlank { "Bryant Myers" },
                    song = doc.getString("song").orEmpty(),
                    prompt = prompt,
                    answer = answer,
                )
            }
        (all.filter { it.first == language.tag }.ifEmpty { all }).randomOrNull()?.second
    }.orNullLogging("la canción")

    /**
     * Todas las series con su nota de IMDb: nombre → nota.
     * Documento: { names: ["The Simpsons", "Los Simpson"], rating: 8.7 }
     * (en "names" van todos los nombres que valen: original, en español...).
     * Devuelve null si falla o si la colección está vacía.
     */
    suspend fun seriesRatings(): Map<String, Double>? = runCatching {
        db.collection(SERIES).get().await().documents
            .flatMap { doc ->
                val rating = doc.getDouble("rating") ?: return@flatMap emptyList()
                doc.stringList("names").filter { it.isNotBlank() }.map { it to rating }
            }
            .toMap()
            .takeIf { it.isNotEmpty() }
    }.orNullLogging("las series")

    private fun com.google.firebase.firestore.DocumentSnapshot.stringList(field: String): List<String> =
        (get(field) as? List<*>)?.filterIsInstance<String>().orEmpty()

    // ---------- Páginas web ----------

    /**
     * Palabra del día del Wordle de wordle.global, en el idioma de la app (wordle.global/es o /en).
     * La página trae sus datos en un JSON (<script id="__NUXT_DATA__">) en el que cada
     * valor es un índice a otra posición de la lista; buscamos "todays_word".
     */
    suspend fun wordleWordOfTheDay(language: AppLanguage): String? = runCatching {
        val html = getText("https://wordle.global/${language.tag}")
        val json = Regex("""<script[^>]*id="__NUXT_DATA__"[^>]*>(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.get(1) ?: return@runCatching null
        val data = JSONArray(json)
        for (i in 0 until data.length()) {
            val obj = data.opt(i) as? JSONObject ?: continue
            if (obj.has("todays_word")) {
                return@runCatching data.optString(obj.getInt("todays_word")).takeIf { it.isNotBlank() }
            }
        }
        null
    }.orNullLogging("la palabra del Wordle")

    /** Palabra del día del diccionario: la de la RAE en español y la de Merriam-Webster en inglés. */
    suspend fun wordOfTheDay(language: AppLanguage): String? = when (language) {
        AppLanguage.SPANISH -> raeWordOfTheDay()
        AppLanguage.ENGLISH -> merriamWebsterWordOfTheDay()
    }

    /**
     * Palabra del día de Merriam-Webster. La sacamos de su RSS (merriam-webster.com/wotd/feed/rss2):
     * el título del primer <item> es la palabra de hoy.
     */
    private suspend fun merriamWebsterWordOfTheDay(): String? = runCatching {
        val xml = getText("https://www.merriam-webster.com/wotd/feed/rss2")
        Regex("""<item>.*?<title>(?:<!\[CDATA\[)?(.*?)(?:]]>)?</title>""", RegexOption.DOT_MATCHES_ALL)
            .find(xml)?.groupValues?.get(1)?.let(::decodeHtml)?.trim()?.takeIf { it.isNotBlank() }
    }.orNullLogging("la palabra de Merriam-Webster")

    /**
     * Palabra del día de la RAE. Primero la buscamos en la portada de dle.rae.es; si la RAE
     * rechaza la conexión (a veces bloquea a las apps), usamos rae-api.com, que publica la misma.
     */
    private suspend fun raeWordOfTheDay(): String? =
        runCatching {
            val html = getText("https://dle.rae.es/")
            Regex("""class="c-word-day__word">([^<]+)<""").find(html)?.groupValues?.get(1)?.let(::decodeHtml)
        }.orNullLogging("la palabra de la RAE (dle.rae.es)")?.let(::cleanRaeWord)
            ?: runCatching {
                JSONObject(getText("https://rae-api.com/api/daily")).getJSONObject("data").getString("word")
            }.orNullLogging("la palabra de la RAE (rae-api.com)")?.let(::cleanRaeWord)

    /** Algunas vienen con el femenino: "blusero, blusera" → "blusero". */
    private fun cleanRaeWord(word: String): String? = word.substringBefore(",").trim().takeIf { it.isNotBlank() }

    /**
     * Artista con más oyentes mensuales en Spotify.
     * Spotify no tiene una API pública sin registrarse, así que lo sacamos de kworb.net,
     * que publica sus listas cada día. La primera fila de la tabla es el número 1.
     */
    suspend fun spotifyTopArtist(): String? = runCatching {
        val html = getText("https://kworb.net/spotify/listeners.html")
        Regex("""<td class="text"><div><a [^>]*>([^<]+)</a>""").find(html)?.groupValues?.get(1)
            ?.let(::decodeHtml)?.trim()
    }.orNullLogging("el artista de Spotify")

    /** Canción más escuchada de la historia de Spotify (kworb.net). La fila es "Artista - Canción". */
    suspend fun spotifyTopSong(): String? = runCatching {
        val html = getText("https://kworb.net/spotify/songs.html")
        val row = Regex("""<td class="text"><div>(.*?)</div>""").find(html)?.groupValues?.get(1)
            ?: return@runCatching null
        decodeHtml(row.replace(Regex("<[^>]*>"), "")) // quita los enlaces que pueda tener
            .substringAfter(" - ")
            .trim()
            .takeIf { it.isNotBlank() }
    }.orNullLogging("la canción de Spotify")

    /**
     * Duración en segundos de un vídeo de YouTube.
     * La API oficial necesita una clave, así que leemos "lengthSeconds" de la página del vídeo.
     */
    suspend fun youtubeDurationSeconds(videoId: String): Int? = runCatching {
        val html = getText("https://www.youtube.com/watch?v=$videoId")
        Regex(""""lengthSeconds":"(\d+)"""").find(html)?.groupValues?.get(1)?.toInt()
    }.orNullLogging("la duración del vídeo")

    // ---------- Ayudas ----------

    /**
     * Descarga una página como texto. Se ejecuta en segundo plano ([ioDispatcher]).
     * Usamos OkHttp y no el HttpURLConnection de Android porque algunas webs (la RAE)
     * rechazan las conexiones de este último con un error 403.
     */
    private suspend fun getText(url: String): String = withContext(ioDispatcher) {
        val request = Request.Builder()
            .url(url)
            // Algunas webs no responden igual si no pareces un navegador
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "es-ES,es;q=0.9,en;q=0.8")
            .build()
        httpClient.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "HTTP ${response.code}" }
            response.body?.string().orEmpty()
        }
    }

    private fun decodeHtml(text: String): String = text
        .replace("&amp;", "&")
        .replace("&#39;", "'")
        .replace("&#039;", "'")
        .replace("&quot;", "\"")
        .replace("&lt;", "<")
        .replace("&gt;", ">")

    /** Devuelve el dato o null, y deja en el Logcat (etiqueta "ChallengeRepository") por qué ha fallado. */
    private fun <T> Result<T?>.orNullLogging(what: String): T? {
        exceptionOrNull()?.let { Log.w(TAG, "No se pudo cargar $what", it) }
        return getOrNull().also { if (it == null && isSuccess) Log.w(TAG, "No se encontró $what") }
    }

    private companion object {
        const val TAG = "ChallengeRepository"
        const val TIMEOUT_SECONDS = 15L

        /** Un solo cliente para toda la app (reutiliza conexiones). */
        val httpClient: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Mobile Safari/537.36"
    }
}
