package com.ulpgc.EmailGame.viewmodel

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/**
 * Un texto que el ViewModel quiere mostrar, pero SIN traducir todavía.
 *
 * El ViewModel no sabe en qué idioma está la app: solo dice QUÉ texto quiere
 * (su identificador en strings.xml). La View lo convierte al idioma actual con asString().
 */
sealed interface UiText {
    /** Un texto normal. Ej: UiText.Res(R.string.error_generic) */
    data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    /** Un texto que cambia según la cantidad. Ej: "1 punto" / "5 puntos" */
    data class Plural(@PluralsRes val id: Int, val count: Int) : UiText
}
