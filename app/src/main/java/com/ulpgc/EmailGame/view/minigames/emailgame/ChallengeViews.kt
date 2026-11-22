package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.ulpgc.EmailGame.R
import kotlin.random.Random

// Piezas de las tarjetas de los retos: la foto que se amplía y el captcha.

/** Miniatura de la foto. Al tocarla se abre a pantalla completa y se puede ampliar. */
@Composable
fun ZoomablePhoto(url: String) {
    var fullScreen by remember { mutableStateOf(false) }
    val description = stringResource(R.string.email_game_photo)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { fullScreen = true },
    ) {
        AsyncImage(
            model = url,
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Icon(
            imageVector = Icons.Default.ZoomIn,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                .padding(4.dp),
        )
    }

    if (fullScreen) {
        Dialog(
            onDismissRequest = { fullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            ZoomableImage(url = url, description = description, onClose = { fullScreen = false })
        }
    }
}

/** Foto a pantalla completa: se amplía con dos dedos y se mueve arrastrando. Doble toque = volver al tamaño normal. */
@Composable
private fun ZoomableImage(url: String, description: String, onClose: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 8f)
        offset = if (scale == 1f) Offset.Zero else offset + panChange * scale
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        AsyncImage(
            model = url,
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { scale = 1f; offset = Offset.Zero })
                }
                .transformable(state)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50)),
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.email_game_close_photo), tint = Color.White)
        }
    }
}

/** El captcha dibujado con letras torcidas y rayas, y un botón para pedir otro. */
@Composable
fun CaptchaBox(code: String, onRefresh: () -> Unit) {
    val textMeasurer = rememberTextMeasurer()
    val style = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        color = Color(0xFF1F2937),
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .width(220.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE5E7EB)),
        ) {
            // Misma "aleatoriedad" para el mismo código: así no cambia al redibujar
            val random = Random(code.hashCode())

            // Rayas de fondo para despistar
            repeat(6) {
                drawLine(
                    color = Color(0xFF6B7280).copy(alpha = 0.6f),
                    start = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height),
                    end = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height),
                    strokeWidth = 2f + random.nextFloat() * 2f,
                )
            }

            // Cada letra con su giro y su altura
            val slot = size.width / (code.length + 1)
            code.forEachIndexed { index, char ->
                val layout = textMeasurer.measure(char.toString(), style)
                val x = slot * (index + 0.5f) + random.nextFloat() * slot * 0.3f
                val y = (size.height - layout.size.height) / 2 + (random.nextFloat() - 0.5f) * 16f
                val center = Offset(x + layout.size.width / 2f, y + layout.size.height / 2f)
                rotate(degrees = random.nextFloat() * 50f - 25f, pivot = center) {
                    drawText(layout, topLeft = Offset(x, y))
                }
            }

            // Una raya por encima de las letras
            drawLine(
                color = Color(0xFF374151),
                start = Offset(0f, size.height * random.nextFloat()),
                end = Offset(size.width, size.height * random.nextFloat()),
                strokeWidth = 2.5f,
            )
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.email_game_new_captcha))
        }
    }
}
