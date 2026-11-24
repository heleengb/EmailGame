package com.ulpgc.EmailGame.view.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.User
import com.ulpgc.EmailGame.view.components.ConfirmDialog
import com.ulpgc.EmailGame.view.components.TextInputDialog
import com.ulpgc.EmailGame.view.components.asString
import com.ulpgc.EmailGame.view.components.copyToClipboard
import com.ulpgc.EmailGame.view.components.openUrl
import com.ulpgc.EmailGame.view.components.sendEmail
import com.ulpgc.EmailGame.view.components.shareText
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.viewmodel.SettingsSheet
import com.ulpgc.EmailGame.viewmodel.SettingsViewModel

private val CardShape = RoundedCornerShape(20.dp)

/**
 * Ajustes del usuario: perfil, preferencias, compartir y acerca de.
 * De momento los botones no hacen nada (están marcados con TODO), salvo "Cerrar sesión".
 *
 * @param onLogout se llama al pulsar "Cerrar sesión".
 */
@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val appName = stringResource(R.string.app_name) // "Nexo"
    val context = LocalContext.current
    // Mensaje para invitar a un amigo (se comparte con WhatsApp, Telegram...)
    val inviteMessage = stringResource(R.string.invite_message, state.userId)
    val inviteTitle = stringResource(R.string.invite_chooser_title)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Resplandor morado suave detrás de la tarjeta de perfil
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Violet.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * 0.15f),
                        radius = size.width,
                    )
                )
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // --- Cabecera ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                SectionLabel(stringResource(R.string.settings_header, appName.uppercase()), color = Lavender)
                Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            }
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Lavender, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(20.dp))

        // --- Perfil ---
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SelectedTab)
                        .border(1.dp, NightBorder, RoundedCornerShape(14.dp)),
                ) {
                    Text(state.initial, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_username), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(state.userName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                SmallIconButton(Icons.Outlined.Edit, onClick = { viewModel.onOpenSheet(SettingsSheet.EDIT_NAME) })
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
            ) {
                Text(
                    stringResource(R.string.settings_user_id, state.userId),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                val idCopied = stringResource(R.string.id_copied)
                val idLabel = stringResource(R.string.settings_copy_id)
                IconButton(onClick = { context.copyToClipboard(idLabel, state.userId, idCopied) }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.settings_copy_id), tint = TextSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        // --- Preferencias ---
        Section(stringResource(R.string.settings_preferences)) {
            SettingsRow(
                Icons.Outlined.Language,
                stringResource(R.string.settings_language),
                value = languageName(state.language),
                onClick = { viewModel.onOpenSheet(SettingsSheet.LANGUAGE) },
            )
            RowDivider()
            SettingsRow(
                Icons.AutoMirrored.Outlined.VolumeUp,
                stringResource(R.string.settings_sounds),
                onClick = { viewModel.onOpenSheet(SettingsSheet.SOUNDS) },
            )
        }

        // --- Compartir ---
        Section(stringResource(R.string.settings_social)) {
            SettingsRow(
                Icons.Outlined.PersonAddAlt,
                stringResource(R.string.settings_invite),
                onClick = { context.shareText(inviteMessage, inviteTitle) },
            )
            RowDivider()
            SettingsRow(
                Icons.Outlined.ChatBubbleOutline,
                stringResource(R.string.settings_feedback),
                onClick = { viewModel.onOpenSheet(SettingsSheet.FEEDBACK) },
            )
        }

        // --- Acerca de ---
        Section(stringResource(R.string.settings_about, appName.uppercase())) {
            SettingsRow(
                Icons.Outlined.Description,
                stringResource(R.string.settings_terms),
                trailingIcon = Icons.Outlined.NorthEast,
                onClick = { viewModel.onOpenSheet(SettingsSheet.TERMS) },
            )
            RowDivider()
            SettingsRow(Icons.Outlined.Info, stringResource(R.string.settings_version), value = state.appVersion, trailingIcon = null)
        }

        // --- Cuenta ---
        Spacer(Modifier.height(24.dp))
        SettingsCard {
            SettingsRow(
                Icons.AutoMirrored.Outlined.Logout,
                stringResource(R.string.settings_logout),
                color = MaterialTheme.colorScheme.error,
                trailingIcon = null,
                onClick = onLogout,
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    // --- Ventanas (solo se muestra la que esté abierta) ---
    when (state.openSheet) {
        SettingsSheet.LANGUAGE -> LanguageSheet(
            selected = state.language,
            onSelect = viewModel::onLanguageSelected,
            onDismiss = viewModel::onCloseSheet,
        )
        SettingsSheet.SOUNDS -> SoundsSheet(
            audio = state.audio,
            onMusicVolumeChange = viewModel::onMusicVolumeChange,
            onEffectsVolumeChange = viewModel::onEffectsVolumeChange,
            onDismiss = viewModel::onCloseSheet,
        )
        SettingsSheet.FEEDBACK -> FeedbackDialog(
            appVersion = state.appVersion,
            userId = state.userId,
            onDismiss = viewModel::onCloseSheet,
        )
        SettingsSheet.TERMS -> TermsDialog(onDismiss = viewModel::onCloseSheet)
        SettingsSheet.EDIT_NAME -> TextInputDialog(
            icon = Icons.Outlined.Edit,
            title = stringResource(R.string.edit_name_title),
            message = stringResource(R.string.edit_name_message),
            initialValue = state.userName,
            placeholder = stringResource(R.string.edit_name_placeholder),
            confirmText = stringResource(R.string.save),
            onConfirm = viewModel::onSaveName,
            onDismiss = viewModel::onCloseSheet,
            maxLength = User.NAME_MAX_LENGTH,
            error = state.nameError?.asString(),
            isLoading = state.isSavingName,
        )
        null -> Unit
    }
}

/** Título de sección en mayúsculas con letras separadas. */
@Composable
private fun SectionLabel(text: String, color: Color = TextSecondary) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        color = color,
    )
}

/** Una sección: su título y una tarjeta con las filas. */
@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Spacer(Modifier.height(24.dp))
    SectionLabel(title)
    Spacer(Modifier.height(10.dp))
    SettingsCard(content)
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(NightSurface.copy(alpha = 0.8f))
            .border(1.dp, NightBorder, CardShape),
        content = content,
    )
}

/**
 * Una fila de ajustes: icono, texto y, a la derecha, un valor y/o una flecha.
 * Si se pasa [trailing], se pone eso a la derecha (p. ej. un interruptor).
 */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    color: Color = TextPrimary,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (color == TextPrimary) TextSecondary else color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = color, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.width(8.dp))
        }
        when {
            trailing != null -> trailing()
            trailingIcon != null -> Icon(trailingIcon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = NightBorder, modifier = Modifier.padding(horizontal = 16.dp))
}

/** Botón cuadrado pequeño con fondo (el lápiz de editar). */
@Composable
private fun SmallIconButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SelectedTab)
            .clickable(onClick = onClick),
    ) {
        Icon(icon, contentDescription = stringResource(R.string.settings_edit), tint = Lavender, modifier = Modifier.size(18.dp))
    }
}

/**
 * "Enviar feedback": explica qué va a pasar y, si el usuario acepta, abre su app de correo
 * con el destinatario, el asunto y unos datos útiles (versión e ID) ya escritos.
 */
@Composable
private fun FeedbackDialog(appVersion: String, userId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val to = stringResource(R.string.feedback_email)
    val subject = stringResource(R.string.feedback_email_subject)
    // Deja espacio arriba para que el usuario escriba, y abajo los datos de la app
    val body = "\n\n\n---\n" + stringResource(R.string.feedback_email_footer, appVersion, userId)
    val noEmailApp = stringResource(R.string.no_email_app)

    ConfirmDialog(
        icon = Icons.Outlined.Email,
        title = stringResource(R.string.settings_feedback),
        message = stringResource(R.string.feedback_dialog_message),
        confirmText = stringResource(R.string.feedback_dialog_confirm),
        onConfirm = {
            onDismiss()
            if (!context.sendEmail(to, subject, body)) {
                Toast.makeText(context, noEmailApp, Toast.LENGTH_LONG).show()
            }
        },
        onDismiss = onDismiss,
    )
}

/** "Términos y condiciones": pregunta si abrir la web y, si el usuario acepta, la abre en el navegador. */
@Composable
private fun TermsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val url = stringResource(R.string.terms_url)
    val noBrowser = stringResource(R.string.no_browser_app)

    ConfirmDialog(
        icon = Icons.Outlined.Description,
        title = stringResource(R.string.settings_terms),
        message = stringResource(R.string.terms_dialog_message),
        confirmText = stringResource(R.string.terms_dialog_confirm),
        onConfirm = {
            onDismiss()
            if (!context.openUrl(url)) {
                Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show()
            }
        },
        onDismiss = onDismiss,
    )
}
