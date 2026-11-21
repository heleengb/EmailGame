package com.ulpgc.EmailGame.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.TextHint
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary

private val DialogShape = RoundedCornerShape(28.dp)

/**
 * Plantilla de diálogo con un campo de texto, con el estilo de la app
 * (cambiar el nombre, añadir un amigo por email...).
 *
 * @param initialValue texto con el que empieza el campo.
 * @param maxLength máximo de caracteres (el campo no deja escribir más y muestra un contador).
 * @param error mensaje de error en rojo bajo el campo, o null.
 * @param isLoading true mientras se guarda: el botón muestra una rueda y no se puede pulsar.
 * @param onConfirm se llama al pulsar el botón principal (o "Hecho" en el teclado), con el texto escrito.
 */
@Composable
fun TextInputDialog(
    icon: ImageVector,
    title: String,
    message: String,
    initialValue: String,
    placeholder: String,
    confirmText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    maxLength: Int = Int.MAX_VALUE,
    error: String? = null,
    isLoading: Boolean = false,
) {
    // El texto que se está escribiendo es algo solo visual: se guarda aquí, no en el ViewModel.
    // Empieza con el cursor al final del texto inicial.
    var value by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialValue, TextRange(initialValue.length)))
    }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(DialogShape)
                .background(NightSurface)
                .border(1.dp, NightBorder, DialogShape)
                .padding(24.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SelectedTab),
            ) {
                Icon(icon, contentDescription = null, tint = Lavender, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = value,
                onValueChange = { if (it.text.length <= maxLength) value = it },
                placeholder = { Text(placeholder, color = TextHint) },
                singleLine = true,
                enabled = !isLoading,
                isError = error != null,
                shape = RoundedCornerShape(14.dp),
                supportingText = {
                    // Error (si lo hay) y, si hay máximo, el contador "7/20"
                    Text(
                        error ?: if (maxLength != Int.MAX_VALUE) "${value.text.length}/$maxLength" else "",
                        color = if (error != null) MaterialTheme.colorScheme.error else TextSecondary,
                        textAlign = if (error != null) TextAlign.Start else TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (!isLoading) onConfirm(value.text) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Night,
                    unfocusedContainerColor = Night,
                    disabledContainerColor = Night,
                    focusedBorderColor = Lavender,
                    unfocusedBorderColor = NightBorder,
                    cursorColor = Lavender,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    disabledTextColor = TextSecondary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            GradientButton(
                text = confirmText,
                onClick = { onConfirm(value.text) },
                isLoading = isLoading,
                enabled = value.text.isNotBlank(),
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDismiss, enabled = !isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel), color = TextSecondary, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
