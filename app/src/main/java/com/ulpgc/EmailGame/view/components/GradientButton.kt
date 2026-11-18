package com.ulpgc.EmailGame.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.view.theme.PrimaryGradient
import com.ulpgc.EmailGame.view.theme.Violet
import com.ulpgc.EmailGame.view.theme.VioletDeep

val ButtonShape = RoundedCornerShape(16.dp)

/**
 * Botón principal de la app: degradado morado con un ligero resplandor.
 * Se usa en el login ("Iniciar sesión") y en la pantalla principal ("Jugar").
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 58.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    // Un botón transparente encima de una caja con el degradado
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled || isLoading) 1f else 0.5f)
            .shadow(18.dp, ButtonShape, ambientColor = Violet, spotColor = Violet)
            .clip(ButtonShape)
            .background(PrimaryGradient),
    ) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled && !isLoading,
            shape = ButtonShape,
            border = null,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = VioletDeep,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = VioletDeep,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = VioletDeep, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        // En botones bajos (p. ej. "Añadir amigos") el icono es más pequeño
                        Icon(icon, contentDescription = null, modifier = Modifier.size(if (height < 56.dp) 20.dp else 28.dp))
                        Spacer(Modifier.width(if (height < 56.dp) 8.dp else 12.dp))
                    }
                    Text(text, style = textStyle)
                }
            }
        }
    }
}
