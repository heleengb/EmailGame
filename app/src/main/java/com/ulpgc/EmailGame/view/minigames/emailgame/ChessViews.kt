package com.ulpgc.EmailGame.view.minigames.emailgame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.emailgame.RuleExtra

// Reto del ajedrez: el tablero se dibuja a partir del FEN que viene de Firestore.

private val LIGHT_SQUARE = Color(0xFFEEEED2)
private val DARK_SQUARE = Color(0xFF769656)

/** Las piezas con el mismo dibujo (relleno) para los dos colores; luego se pintan de blanco o negro. */
private val PIECE_GLYPHS = mapOf('k' to "♚", 'q' to "♛", 'r' to "♜", 'b' to "♝", 'n' to "♞", 'p' to "♟")

/** "︎" pide a Android el símbolo de texto y no el emoji (el ♟ tiene versión emoji). */
private const val TEXT_STYLE_SELECTOR = "︎"

/** Cabecera "Juegas con blancas/negras" + el tablero (o la foto, si la posición no tiene FEN). */
@Composable
fun ChessPuzzleView(extra: RuleExtra.Chess) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (extra.playerIsWhite) R.string.chess_you_are_white else R.string.chess_you_are_black),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        when {
            extra.fen != null -> ChessBoard(fen = extra.fen, flipped = !extra.playerIsWhite)
            extra.imageUrl != null -> ZoomablePhoto(url = extra.imageUrl)
        }
    }
}

/**
 * Convierte la primera parte de un FEN en 8 filas de 8 casillas (de la fila 8 a la 1).
 * Letra = pieza (mayúscula blanca, minúscula negra), null = casilla vacía.
 * Devuelve null si el FEN está mal escrito.
 */
internal fun parseFenBoard(fen: String): List<List<Char?>>? {
    val rows = fen.trim().substringBefore(' ').split('/').map { row ->
        buildList {
            for (c in row) {
                if (c.isDigit()) repeat(c.digitToInt()) { add(null) } else add(c)
            }
        }
    }
    return rows.takeIf { it.size == 8 && it.all { row -> row.size == 8 } }
}

/** Tablero dibujado. Si juegas con negras se ve girado (tus piezas abajo), como en un tablero real. */
@Composable
private fun ChessBoard(fen: String, flipped: Boolean) {
    val board = remember(fen) { parseFenBoard(fen) } ?: return
    val description = stringResource(R.string.chess_board)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .semantics { contentDescription = description },
    ) {
        val pieceSize = with(LocalDensity.current) { (maxWidth / 8 * 0.78f).toSp() }

        Column {
            for (screenRow in 0 until 8) {
                val rank = if (flipped) 7 - screenRow else screenRow // 0 = fila 8
                Row(modifier = Modifier.weight(1f)) {
                    for (screenCol in 0 until 8) {
                        val file = if (flipped) 7 - screenCol else screenCol // 0 = columna a
                        val isLight = (rank + file) % 2 == 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (isLight) LIGHT_SQUARE else DARK_SQUARE),
                            contentAlignment = Alignment.Center,
                        ) {
                            board[rank][file]?.let { piece -> Piece(piece, pieceSize) }

                            // Coordenadas: números a la izquierda y letras abajo
                            val labelColor = if (isLight) DARK_SQUARE else LIGHT_SQUARE
                            if (screenCol == 0) {
                                Coordinate("${8 - rank}", labelColor, Modifier.align(Alignment.TopStart))
                            }
                            if (screenRow == 7) {
                                Coordinate("${'a' + file}", labelColor, Modifier.align(Alignment.BottomEnd))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Piece(piece: Char, size: androidx.compose.ui.unit.TextUnit) {
    val glyph = PIECE_GLYPHS[piece.lowercaseChar()] ?: return
    val isWhite = piece.isUpperCase()
    Text(
        text = glyph + TEXT_STYLE_SELECTOR,
        style = TextStyle(
            fontSize = size,
            color = if (isWhite) Color.White else Color.Black,
            // Un borde difuminado para que las blancas se vean sobre las casillas claras
            shadow = Shadow(
                color = if (isWhite) Color.Black else Color.White.copy(alpha = 0.5f),
                offset = Offset.Zero,
                blurRadius = 6f,
            ),
        ),
    )
}

@Composable
private fun Coordinate(text: String, color: Color, modifier: Modifier) {
    Text(
        text = text,
        color = color,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(horizontal = 2.dp),
    )
}
