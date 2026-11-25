package com.ulpgc.EmailGame.model.minesweeper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MinesweeperTest {

    /** Tablero de 3×3 con una sola mina en la esquina de abajo a la derecha (índice 8). */
    private val board = MinesweeperBoard(rows = 3, cols = 3, mineCount = 1).withMines(setOf(8))

    @Test
    fun losNumerosCuentanLasMinasDeAlrededor() {
        assertEquals(1, board.cell(1, 1).adjacentMines)
        assertEquals(0, board.cell(0, 0).adjacentMines)
        assertEquals(1, board.cell(2, 1).adjacentMines)
    }

    @Test
    fun descubrirUnCeroAbreTodoYSeGana() {
        val after = board.reveal(0, 0)
        assertEquals(8, after.revealedSafeCells)
        assertEquals(MinesweeperStatus.WON, after.status)
    }

    @Test
    fun pisarUnaMinaPierde() {
        val after = board.reveal(2, 2)
        assertEquals(MinesweeperStatus.LOST, after.status)
        assertTrue(after.cell(2, 2).isRevealed)
    }

    @Test
    fun laBanderaProtegeLaCasilla() {
        val flagged = board.toggleFlag(2, 2)
        assertTrue(flagged.cell(2, 2).isFlagged)
        assertEquals(MinesweeperStatus.PLAYING, flagged.reveal(2, 2).status)
        assertFalse(flagged.toggleFlag(2, 2).cell(2, 2).isFlagged)
    }

    @Test
    fun elPrimerToqueNuncaEsMina() {
        repeat(50) { seed ->
            val fresh = MinesweeperRules.newBoard().reveal(4, 4, Random(seed))
            assertEquals(MinesweeperStatus.PLAYING, fresh.status)
            assertEquals(MinesweeperRules.MINES, fresh.cells.count { it.isMine })
            assertTrue(fresh.cell(4, 4).adjacentMines == 0) // tampoco hay minas alrededor: se abre una zona
        }
    }

    @Test
    fun puntos() {
        val won = board.reveal(0, 0)
        // 8 casillas × 5 + 500 + (300 - 100) × 2
        assertEquals(8 * 5 + 500 + 400, MinesweeperRules.score(won, seconds = 100))
        assertEquals(8 * 5 + 500, MinesweeperRules.score(won, seconds = 999)) // sin extra, pero nunca negativo
        assertEquals(0, MinesweeperRules.score(board.reveal(2, 2), seconds = 5))
    }
}
