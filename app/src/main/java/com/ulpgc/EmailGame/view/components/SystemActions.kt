package com.ulpgc.EmailGame.view.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast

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

/**
 * Abre la app de correo con un email ya preparado para [to].
 * @return false si el móvil no tiene ninguna app de correo.
 */
fun Context.sendEmail(to: String, subject: String, body: String): Boolean {
    val uri = Uri.parse("mailto:" + Uri.encode(to) +
        "?subject=" + Uri.encode(subject) + "&body=" + Uri.encode(body))
    val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
        // Algunas apps de correo leen los datos de aquí en vez de del "mailto:"
        putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

/**
 * Abre [url] en el navegador.
 * @return false si el móvil no tiene ningún navegador.
 */
fun Context.openUrl(url: String): Boolean =
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

/**
 * Copia [text] al portapapeles y avisa con [confirmation] ("ID copiado").
 * Desde Android 13 el propio sistema ya muestra un aviso al copiar,
 * así que el nuestro solo sale en versiones anteriores (para no repetirlo).
 */
fun Context.copyToClipboard(label: String, text: String, confirmation: String) {
    val clipboard = getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(this, confirmation, Toast.LENGTH_SHORT).show()
    }
}
