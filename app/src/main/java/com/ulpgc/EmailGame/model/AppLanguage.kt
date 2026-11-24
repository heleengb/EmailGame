package com.ulpgc.EmailGame.model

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
