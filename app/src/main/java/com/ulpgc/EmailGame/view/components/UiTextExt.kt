package com.ulpgc.EmailGame.view.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.ulpgc.EmailGame.viewmodel.UiText

/** Convierte un UiText del ViewModel en el texto del idioma actual. */
@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Res -> stringResource(id, *args.toTypedArray())
    is UiText.Plural -> pluralStringResource(id, count, count)
}
