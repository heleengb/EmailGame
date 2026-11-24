package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import coil3.compose.rememberAsyncImagePainter
import com.ulpgc.EmailGame.R
import java.security.SecureRandom

// Piezas de las tarjetas de los retos: la foto que se amplía y el captcha.

/**
 * Miniatura de la foto. Al tocarla se abre a pantalla completa y se puede ampliar.
 * Si [is360] es true, a pantalla completa se puede girar arrastrando (foto panorámica 360º).
 */
@Composable
fun ZoomablePhoto(url: String, is360: Boolean = false) {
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
        if (is360) {
            Text(
                text = "360°",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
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
            if (is360) {
                PanoramaImage(url = url, description = description, onClose = { fullScreen = false })
            } else {
                ZoomableImage(url = url, description = description, onClose = { fullScreen = false })
            }
        }
    }
}

/** Foto a pantalla completa: se amplía con dos dedos y se mueve arrastrando. Doble toque = volver al tamaño normal. */
@Composable
private fun ZoomableImage(url: String, description: String, onClose: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { _, zoomChange, panChange, _ ->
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

/**
 * Foto 360º a pantalla completa. Las fotos 360 son "equirectangulares": el doble de anchas que
 * de altas, y el borde derecho continúa en el izquierdo. Aquí la foto llena el alto de la pantalla
 * y se repite a los lados, así que al arrastrar se da la vuelta completa sin llegar nunca al final.
 * Con dos dedos se amplía (y entonces también se puede mirar arriba y abajo).
 */
@Composable
private fun PanoramaImage(url: String, description: String, onClose: () -> Unit) {
    val painter = rememberAsyncImagePainter(url)
    var zoom by remember { mutableFloatStateOf(1f) }
    var yaw by remember { mutableFloatStateOf(0f) }   // giro izquierda-derecha (en píxeles)
    var pitch by remember { mutableFloatStateOf(0f) } // giro arriba-abajo (en píxeles)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        zoom = (zoom * zoomChange).coerceIn(1f, 4f)
                        yaw += pan.x
                        val maxPitch = size.height * (zoom - 1f) / 2f
                        pitch = (pitch + pan.y).coerceIn(-maxPitch, maxPitch)
                    }
                },
        ) {
            val height = size.height * zoom
            val width = height * 2f
            val top = (size.height - height) / 2f + pitch.coerceIn(-(height - size.height) / 2f, (height - size.height) / 2f)
            // Primera copia que asoma por la izquierda; después se van poniendo copias hasta llenar
            var left = ((yaw % width) + width) % width - width
            while (left < size.width) {
                translate(left = left, top = top) {
                    with(painter) { draw(Size(width, height)) }
                }
                left += width
            }
        }
        Text(
            text = stringResource(R.string.email_game_photo_360),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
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

    // Números aleatorios del dibujo (posición de rayas y letras, giros...). Se generan UNA vez
    // por código y se recuerdan: así el captcha no cambia cada vez que se redibuja la pantalla.
    // SecureRandom: generador seguro (no hace falta aquí, pero así no hay números predecibles).
    val noise = remember(code) {
        val secureRandom = SecureRandom()
        FloatArray(NOISE_LINES * 5 + code.length * 3 + 2) { secureRandom.nextFloat() }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .width(220.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE5E7EB)),
        ) {
            var next = 0
            fun nextNoise(): Float = noise[next++] // el siguiente número de la lista

            // Rayas de fondo para despistar
            repeat(NOISE_LINES) {
                drawLine(
                    color = Color(0xFF6B7280).copy(alpha = 0.6f),
                    start = Offset(nextNoise() * size.width, nextNoise() * size.height),
                    end = Offset(nextNoise() * size.width, nextNoise() * size.height),
                    strokeWidth = 2f + nextNoise() * 2f,
                )
            }

            // Cada letra con su giro y su altura
            val slot = size.width / (code.length + 1)
            code.forEachIndexed { index, char ->
                val layout = textMeasurer.measure(char.toString(), style)
                val x = slot * (index + 0.5f) + nextNoise() * slot * 0.3f
                val y = (size.height - layout.size.height) / 2 + (nextNoise() - 0.5f) * 16f
                val center = Offset(x + layout.size.width / 2f, y + layout.size.height / 2f)
                rotate(degrees = nextNoise() * 50f - 25f, pivot = center) {
                    drawText(layout, topLeft = Offset(x, y))
                }
            }

            // Una raya por encima de las letras
            drawLine(
                color = Color(0xFF374151),
                start = Offset(0f, size.height * nextNoise()),
                end = Offset(size.width, size.height * nextNoise()),
                strokeWidth = 2.5f,
            )
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.email_game_new_captcha))
        }
    }
}

/** Rayas de fondo del captcha. */
private const val NOISE_LINES = 6
