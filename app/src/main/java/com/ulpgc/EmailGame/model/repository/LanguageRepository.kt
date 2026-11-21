package com.ulpgc.EmailGame.model.repository

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** Idiomas de la app. [tag] es el código del idioma. El primero es el idioma por defecto. */
enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    SPANISH("es"),
    ;

    companion object {
        /** Idioma que se usa si el móvil está en uno que no tenemos (el de res/values/). */
        val DEFAULT = ENGLISH

        fun fromTag(tag: String?): AppLanguage? = entries.firstOrNull { it.tag == tag }
    }
}

/**
 * Idioma de la app. Lo guarda y lo aplica AppCompat (librería androidx.appcompat).
 *
 * - Si el usuario nunca lo ha cambiado, la app sigue el idioma del móvil.
 * - Si lo elige en Ajustes, se queda con ese aunque cambie el del móvil.
 */
class LanguageRepository {

    /** El idioma en el que se está viendo la app ahora mismo. */
    fun current(): AppLanguage {
        // 1) Si el usuario eligió uno en Ajustes, ese
        AppLanguage.fromTag(AppCompatDelegate.getApplicationLocales()[0]?.language)?.let { return it }

        // 2) Si no, el mismo que elige Android: el primero de la lista de idiomas
        //    del móvil que tengamos traducido; si ninguno, el idioma por defecto
        val phoneLocales = LocaleListCompat.getAdjustedDefault()
        for (i in 0 until phoneLocales.size()) {
            AppLanguage.fromTag(phoneLocales[i]?.language)?.let { return it }
        }
        return AppLanguage.DEFAULT
    }

    /** Cambia el idioma. La pantalla se vuelve a dibujar sola con los nuevos textos. */
    fun set(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }
}
