package com.ulpgc.EmailGame.view.auth

import kotlinx.coroutines.flow.drop
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import com.ulpgc.EmailGame.view.components.asString
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.User
import com.ulpgc.EmailGame.view.components.ButtonShape
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.NightSurface
import com.ulpgc.EmailGame.view.theme.TextHint
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.viewmodel.AuthMode
import com.ulpgc.EmailGame.viewmodel.AuthViewModel
import com.ulpgc.EmailGame.viewmodel.MIN_PASSWORD_LENGTH

private val FieldShape = RoundedCornerShape(14.dp)

/**
 * Pantalla de acceso: iniciar sesión o crear cuenta.
 * Solo pinta el estado del ViewModel y le avisa de lo que hace el usuario.
 */
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val state by viewModel.uiState.collectAsState()
    val isRegister = state.mode == AuthMode.REGISTER


    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .background(topGlow()),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight) // ocupa toda la pantalla para poder empujar el pie abajo
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // --- Cabecera: nombre y logo ---
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.CenterHorizontally),
            )

            // --- Título ---
            Text(
                stringResource(if (isRegister) R.string.auth_title_register else R.string.auth_title_login),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(if (isRegister) R.string.auth_subtitle_register else R.string.auth_subtitle_login),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(24.dp))

            // --- Campos ---
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (isRegister) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AuthField(
                        label = stringResource(R.string.auth_nickname_label),
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        placeholder = stringResource(R.string.auth_nickname_placeholder),
                    )
                    Text(
                        stringResource(R.string.auth_nickname_hint, User.NAME_MIN_LENGTH, User.NAME_MAX_LENGTH),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                AuthField(
                    label = stringResource(R.string.auth_email_label),
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = stringResource(R.string.auth_email_placeholder),
                    keyboardType = KeyboardType.Email,
                )
                PasswordField(
                    label = stringResource(R.string.auth_password_label),
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = stringResource(if (isRegister) R.string.auth_password_placeholder_register else R.string.auth_password_placeholder_login),
                    onDone = viewModel::onSubmit,
                )
            }

            if (isRegister) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.auth_password_hint, MIN_PASSWORD_LENGTH),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            } else {
                TextButton(
                    onClick = viewModel::onForgotPassword,
                    enabled = !state.isLoading,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(
                        stringResource(R.string.auth_forgot_password),
                        color = Lavender,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // --- Mensajes ---
            state.error?.let { Message(it.asString(), MaterialTheme.colorScheme.error) }
            state.info?.let { Message(it.asString(), Lavender) }
            Spacer(Modifier.height(16.dp))

            // --- Botones ---
            GradientButton(
                text = stringResource(if (isRegister) R.string.auth_button_register else R.string.auth_button_login),
                onClick = viewModel::onSubmit,
                enabled = state.canSubmit,
                isLoading = state.isLoading,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = viewModel::onToggleMode,
                enabled = !state.isLoading,
                shape = ButtonShape,
                border = BorderStroke(1.dp, NightBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (isRegister) {
                    Text(
                        stringResource(R.string.auth_have_account),
                        color = Lavender,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else {
                    Text(
                        buildAnnotatedString {
                            append(stringResource(R.string.auth_no_account) + " ")
                            withStyle(SpanStyle(color = Lavender, fontWeight = FontWeight.SemiBold)) {
                                append(stringResource(R.string.auth_sign_up))
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // --- Pie (al final de la pantalla) ---
            Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
            if (isRegister) {
                Text(
                    buildAnnotatedString {
                        append(stringResource(R.string.auth_terms_prefix) + " ")
                        withStyle(SpanStyle(color = Lavender)) { append(stringResource(R.string.auth_terms)) }
                        append("\n" + stringResource(R.string.auth_terms_middle) + " ")
                        withStyle(SpanStyle(color = Lavender)) { append(stringResource(R.string.auth_privacy)) }
                        append(".")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    stringResource(R.string.auth_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Resplandor morado suave detrás del logo. */
@Composable
private fun topGlow(): Brush {
    val density = LocalDensity.current
    return with(density) {
        Brush.radialGradient(
            colors = listOf(Violet.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(x = 200.dp.toPx(), y = 160.dp.toPx()),
            radius = 320.dp.toPx(),
        )
    }
}

/** Campo de texto con la etiqueta encima, como en el diseño. */
@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextHint) },
            singleLine = true,
            shape = FieldShape,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            colors = authFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Campo de contraseña, con el botón "Ver" / "Ocultar".
 * Usa OutlinedSecureTextField, el campo de Compose pensado para contraseñas
 * (por ejemplo, no deja copiar lo escrito).
 */
@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onDone: () -> Unit,
) {
    // Mostrar u ocultar la contraseña es algo puramente visual: se guarda aquí, no en el ViewModel
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val fieldState = rememberTextFieldState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    // Lo que escribe el usuario se le pasa al ViewModel
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.drop(1).collect { currentOnValueChange(it) }
    }
    // Si el ViewModel cambia la contraseña (p. ej. la vacía al entrar), el campo también cambia
    LaunchedEffect(value) {
        if (fieldState.text.toString() != value) fieldState.setTextAndPlaceCursorAtEnd(value)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
        )
        OutlinedSecureTextField(
            state = fieldState,
            placeholder = { Text(placeholder, color = TextHint) },
            shape = FieldShape,
            // Oculta (•••) salvo la última letra al escribirla; con "Ver" se ve entera
            textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(
                        stringResource(if (showPassword) R.string.auth_password_hide else R.string.auth_password_show),
                        color = Lavender,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            onKeyboardAction = { onDone() },
            colors = authFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Colores de los campos de texto del acceso (fondo oscuro, borde lila al escribir). */
@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = NightSurface,
    unfocusedContainerColor = NightSurface,
    focusedBorderColor = Lavender,
    unfocusedBorderColor = NightBorder,
    cursorColor = Lavender,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
)

@Composable
private fun Message(text: String, color: Color) {
    Text(
        text,
        color = color,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(top = 8.dp),
    )
}
