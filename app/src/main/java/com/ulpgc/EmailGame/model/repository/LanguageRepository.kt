package com.ulpgc.EmailGame.model.repository

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** Idiomas que puede elegir el usuario. [tag] es el código del idioma (null = el del móvil). */
enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    SPANISH("es"),
    ENGLISH("en"),
}

/**
 * Idioma de la app, independiente del idioma del móvil.
 * Lo guarda y lo aplica AppCompat (librería androidx.appcompat).
 */
class LanguageRepository {

    /** El idioma elegido dentro de la app (SYSTEM si se usa el del móvil). */
    fun current(): AppLanguage {
        val tag = AppCompatDelegate.getApplicationLocales()[0]?.language
        return AppLanguage.entries.firstOrNull { it.tag != null && it.tag == tag } ?: AppLanguage.SYSTEM
    }

    /** Cambia el idioma. La pantalla se vuelve a dibujar sola con los nuevos textos. */
    fun set(language: AppLanguage) {
        val locales = language.tag?.let { LocaleListCompat.forLanguageTags(it) }
            ?: LocaleListCompat.getEmptyLocaleList()
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
