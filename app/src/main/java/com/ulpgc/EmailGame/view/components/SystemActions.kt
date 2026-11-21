package com.ulpgc.EmailGame.view.components

import android.content.Context
import android.content.Intent

// Acciones que abren otras apps del móvil (compartir, correo, navegador...).
// No necesitan pantalla propia: Android muestra la suya.

/**
 * Abre el menú "Compartir" de Android (WhatsApp, Telegram, Gmail...) con [text] ya escrito.
 * @param chooserTitle título que aparece arriba del menú.
 */
fun Context.shareText(text: String, chooserTitle: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(send, chooserTitle))
}
