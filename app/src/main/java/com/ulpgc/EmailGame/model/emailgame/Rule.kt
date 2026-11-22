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

    /** Valores que rellenan los %1$s, %2$d... del texto (p. ej. la duración del vídeo). */
    fun descriptionArgs(ctx: RuleContext): List<Any> = emptyList()

    /** Devuelve true si el texto cumple la regla. */
    fun isValid(text: String, ctx: RuleContext): Boolean

    /**
     * Si los datos que necesita la regla ya están listos.
     * Si fallan (sin Internet, base de datos vacía...), la regla se salta.
     */
    fun availability(ctx: RuleContext): Availability = Availability.READY

    /** Algo extra que pintar en la tarjeta: una foto, un captcha, un acertijo... */
    fun extra(ctx: RuleContext): RuleExtra? = null
}

enum class Availability { READY, LOADING, UNAVAILABLE }

/** Contenido extra de la tarjeta de una regla. La View decide cómo pintarlo. */
sealed interface RuleExtra {
    /** Una foto que se puede ampliar. */
    data class Image(val url: String) : RuleExtra

    /** Un captcha que se puede cambiar por otro. */
    data class Captcha(val code: String) : RuleExtra

    /** Un texto en dos idiomas (p. ej. la pregunta de un acertijo). */
    data class Text(val es: String, val en: String) : RuleExtra
}
