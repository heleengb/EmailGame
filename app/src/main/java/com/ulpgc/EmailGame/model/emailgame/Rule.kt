package com.ulpgc.EmailGame.model.emailgame

import androidx.annotation.StringRes

/**
 * Una regla (reto) que el email debe cumplir.
 *
 * Para crear una regla nueva:
 *   1. Crea un "object" que implemente Rule (mira EmailRules.kt).
 *   2. Añádelo a la lista ALL_RULES en el orden en que quieres que aparezca
 *      (de más fácil a más difícil).
 *
 * Las reglas que necesitan datos de fuera (Internet, base de datos, el captcha...)
 * los leen de [RuleContext], que prepara el ViewModel.
 */
interface Rule {
    /** Número único de la regla. No repitas ids. */
    val id: Int

    /** Texto que verá el jugador (su clave en strings.xml, para que se traduzca). */
    @get:StringRes
    val descriptionRes: Int

    /**
     * Valores que rellenan los %1$s, %2$d... del texto (p. ej. la duración del vídeo).
     * Si un valor tiene que traducirse (p. ej. el nombre de un tipo Pokémon), usa [StringArg].
     */
    fun descriptionArgs(ctx: RuleContext): List<Any> = emptyList()

    /** Devuelve true si el texto cumple la regla. */
    fun isValid(text: String, ctx: RuleContext): Boolean

    /**
     * Si los datos que necesita la regla ya están listos.
     * Si fallan (sin Internet, base de datos vacía...), la regla se salta.
     */
    fun availability(ctx: RuleContext): Availability = Availability.READY

    /**
     * Reglas sin las que esta no tiene sentido (p. ej. "letra entre la @ y el dominio" necesita
     * la @ y el dominio). Si sale en los retos del día, salen también estas.
     */
    val requires: List<Rule> get() = emptyList()

    /** Algo extra que pintar en la tarjeta: una foto, un captcha, un acertijo... */
    fun extra(ctx: RuleContext): RuleExtra? = null
}

/** Un valor de [Rule.descriptionArgs] que es a su vez un texto de strings.xml (la View lo traduce). */
data class StringArg(@StringRes val id: Int)

enum class Availability { READY, LOADING, UNAVAILABLE }

/** Contenido extra de la tarjeta de una regla. La View decide cómo pintarlo. */
sealed interface RuleExtra {
    /** Una foto que se puede ampliar. Si [is360], además se puede girar 360º. */
    data class Image(val url: String, val is360: Boolean = false) : RuleExtra

    /** Un tablero de ajedrez (dibujado desde el FEN o en foto) y con qué color juegas. */
    data class Chess(val fen: String?, val imageUrl: String?, val playerIsWhite: Boolean) : RuleExtra

    /** Un captcha que se puede cambiar por otro. */
    data class Captcha(val code: String) : RuleExtra

    /** Un texto en dos idiomas (p. ej. la pregunta de un acertijo). */
    data class Text(val es: String, val en: String) : RuleExtra
}
