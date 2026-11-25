package com.ulpgc.EmailGame.view.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.ulpgc.EmailGame.model.trivia.LocalizedText

/** El texto en el idioma en que se está viendo la app (se actualiza solo al cambiar de idioma). */
@Composable
fun LocalizedText.localized(): String =
    inLanguage(LocalConfiguration.current.locales[0]?.language.orEmpty())
