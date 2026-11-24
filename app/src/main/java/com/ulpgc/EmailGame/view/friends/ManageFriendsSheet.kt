package com.ulpgc.EmailGame.view.friends

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.view.components.AppBottomSheet
import com.ulpgc.EmailGame.view.components.ConfirmDialog
import com.ulpgc.EmailGame.view.components.GradientButton
import com.ulpgc.EmailGame.view.components.asString
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextHint
import com.ulpgc.EmailGame.view.theme.TextPrimary
import com.ulpgc.EmailGame.view.theme.TextSecondary
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.view.theme.VioletDeep
import com.ulpgc.EmailGame.viewmodel.ManageFriendsViewModel

private val CardShape = RoundedCornerShape(18.dp)
private val SmallButtonShape = RoundedCornerShape(12.dp)
private val RemoveRed = Color(0xFFFF8FA3)

/** Estilo de los botones pequeños de cada fila. */
private enum class RowButtonStyle { PRIMARY, SECONDARY, DANGER }

/**
 * Panel "Gestionar amigos": añadir por ID, lista de amigos, solicitudes recibidas y enviadas.
 * Las listas se actualizan en tiempo real desde Firestore.
 */
@Composable
fun ManageFriendsSheet(
    onDismiss: () -> Unit,
    viewModel: ManageFriendsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    AppBottomSheet(
        title = stringResource(R.string.friends_manage),
        subtitle = stringResource(R.string.manage_subtitle),
        onDismiss = onDismiss,
        showCloseButton = true,
    ) {
        // --- Añadir por ID ---
        Text(
            stringResource(R.string.manage_add_by_id),
            color = Lavender,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.searchInput,
                onValueChange = viewModel::onSearchInputChange,
                placeholder = { Text(stringResource(R.string.manage_search_placeholder), color = TextHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                enabled = !state.isSearching,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters, // los IDs van en mayúsculas
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(onSearch = { viewModel.onSearch() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Night,
                    unfocusedContainerColor = Night,
                    disabledContainerColor = Night,
                    focusedBorderColor = Lavender,
                    unfocusedBorderColor = NightBorder,
                    cursorColor = Lavender,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier.weight(1f),
            )
            GradientButton(
                text = stringResource(R.string.manage_search),
                onClick = viewModel::onSearch,
                enabled = state.searchInput.isNotBlank(),
                isLoading = state.isSearching,
                height = 56.dp,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.width(104.dp),
            )
        }
        state.searchMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(
                message.text.asString(),
                color = if (message.isError) MaterialTheme.colorScheme.error else Lavender,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        state.actionError?.let { error ->
            Spacer(Modifier.height(8.dp))
            Text(error.asString(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        // --- Tus amigos ---
        Section(stringResource(R.string.manage_your_friends), state.friends.size) {
            if (state.friends.isEmpty()) EmptyText(stringResource(R.string.manage_no_friends))
            state.friends.forEachIndexed { i, friend ->
                if (i > 0) RowDivider()
                PersonRow(name = friend.name, subtitle = "@${friend.publicId}") {
                    RowButton(
                        stringResource(R.string.manage_remove),
                        RowButtonStyle.DANGER,
                        enabled = friend.uid !in state.busyIds,
                    ) { viewModel.onRemoveClick(friend) }
                }
            }
        }

        // --- Solicitudes recibidas ---
        Section(stringResource(R.string.manage_received), state.incoming.size) {
            if (state.incoming.isEmpty()) EmptyText(stringResource(R.string.manage_no_received))
            state.incoming.forEachIndexed { i, request ->
                if (i > 0) RowDivider()
                val enabled = request.id !in state.busyIds
                PersonRow(name = request.fromName, subtitle = "@${request.fromPublicId}") {
                    RowButton(stringResource(R.string.manage_reject), RowButtonStyle.SECONDARY, enabled) {
                        viewModel.onDeleteRequest(request)
                    }
                    RowButton(stringResource(R.string.manage_accept), RowButtonStyle.PRIMARY, enabled) {
                        viewModel.onAccept(request)
                    }
                }
            }
        }

        // --- Pendientes de respuesta (enviadas) ---
        Section(stringResource(R.string.manage_pending), state.outgoing.size) {
            if (state.outgoing.isEmpty()) EmptyText(stringResource(R.string.manage_no_pending))
            state.outgoing.forEachIndexed { i, request ->
                if (i > 0) RowDivider()
                PersonRow(name = request.toName, subtitle = stringResource(R.string.manage_request_sent)) {
                    RowButton(
                        stringResource(R.string.cancel),
                        RowButtonStyle.SECONDARY,
                        enabled = request.id !in state.busyIds,
                    ) { viewModel.onDeleteRequest(request) }
                }
            }
        }
    }

    // Confirmación antes de eliminar a un amigo
    state.friendToRemove?.let { friend ->
        ConfirmDialog(
            icon = Icons.Outlined.PersonRemove,
            title = stringResource(R.string.remove_friend_title, friend.name),
            message = stringResource(R.string.remove_friend_message),
            confirmText = stringResource(R.string.manage_remove),
            onConfirm = viewModel::onRemoveConfirm,
            onDismiss = viewModel::onRemoveDismiss,
        )
    }
}

/** Título de sección con su contador a la derecha, y una tarjeta con las filas debajo. */
@Composable
private fun Section(title: String, count: Int, content: @Composable ColumnScope.() -> Unit) {
    Spacer(Modifier.height(24.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(SelectedTab)
                .padding(horizontal = 10.dp, vertical = 2.dp),
        ) {
            Text("$count", color = TextPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(10.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Night)
            .border(1.dp, NightBorder, CardShape),
        content = content,
    )
}

/** Una persona: avatar con su inicial, nombre, texto pequeño debajo y los botones a la derecha. */
@Composable
private fun PersonRow(name: String, subtitle: String, actions: @Composable RowScope.() -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SelectedTab),
        ) {
            Text(
                name.firstOrNull()?.uppercase() ?: "?",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Lavender,
            )
        }
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}

/** Botón pequeño de las filas (Eliminar, Rechazar, Aceptar, Cancelar). */
@Composable
private fun RowButton(text: String, style: RowButtonStyle, enabled: Boolean, onClick: () -> Unit) {
    val (background, content) = when (style) {
        RowButtonStyle.PRIMARY -> Violet to VioletDeep
        RowButtonStyle.SECONDARY -> SelectedTab to Lavender
        RowButtonStyle.DANGER -> SelectedTab to RemoveRed
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = SmallButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = content,
            disabledContainerColor = background.copy(alpha = 0.5f),
            disabledContentColor = content.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(16.dp),
    )
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = NightBorder, modifier = Modifier.padding(horizontal = 14.dp))
}
