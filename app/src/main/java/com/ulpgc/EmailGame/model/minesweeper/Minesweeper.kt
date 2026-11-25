package com.ulpgc.EmailGame.model.minesweeper

import kotlin.random.Random

/** Una casilla del tablero. */
data class Cell(
    val isMine: Boolean = false,
    /** Minas que hay alrededor (de 0 a 8). */
    val adjacentMines: Int = 0,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false,
)

enum class MinesweeperStatus { PLAYING, WON, LOST }

/**
 * El tablero del Buscaminas. Es inmutable: cada jugada devuelve un tablero nuevo.
 * Las minas no se colocan hasta el primer toque, para que nunca se pierda a la primera.
 */
data class MinesweeperBoard(
    val rows: Int,
    val cols: Int,
    val mineCount: Int,
    val cells: List<Cell> = List(rows * cols) { Cell() },
    val minesPlaced: Boolean = false,
    val status: MinesweeperStatus = MinesweeperStatus.PLAYING,
) {
    fun cell(row: Int, col: Int): Cell = cells[row * cols + col]

    val flagsPlaced: Int get() = cells.count { it.isFlagged }
    val revealedSafeCells: Int get() = cells.count { it.isRevealed && !it.isMine }

    /** Descubre una casilla. Si es un 0, descubre también las de alrededor (en cadena). */
    fun reveal(row: Int, col: Int, random: Random = Random.Default): MinesweeperBoard {
        if (status != MinesweeperStatus.PLAYING) return this
        val board = if (minesPlaced) this else placeMines(safeRow = row, safeCol = col, random = random)
        val start = board.cell(row, col)
        if (start.isRevealed || start.isFlagged) return board

        if (start.isMine) {
            // Se enseñan todas las minas
            val shown = board.cells.map { if (it.isMine) it.copy(isRevealed = true) else it }
            return board.copy(cells = shown, status = MinesweeperStatus.LOST)
        }

        val cells = board.floodReveal(row, col)
        val won = cells.none { !it.isMine && !it.isRevealed }
        return board.copy(cells = cells, status = if (won) MinesweeperStatus.WON else MinesweeperStatus.PLAYING)
    }

    /** Descubre la casilla y, si es un 0, sigue en cadena por las de alrededor. */
    private fun floodReveal(row: Int, col: Int): List<Cell> {
        val cells = cells.toMutableList()
        val pending = ArrayDeque(listOf(row to col))
        while (pending.isNotEmpty()) {
            val (r, c) = pending.removeFirst()
            val index = r * cols + c
            val current = cells[index]
            if (current.isRevealed || current.isFlagged || current.isMine) continue
            cells[index] = current.copy(isRevealed = true)
            if (current.adjacentMines == 0) pending.addAll(neighbours(r, c))
        }
        return cells
    }

    /** Pone o quita una bandera en una casilla tapada. */
    fun toggleFlag(row: Int, col: Int): MinesweeperBoard {
        val current = cell(row, col)
        if (status != MinesweeperStatus.PLAYING || current.isRevealed) return this
        val cells = cells.toMutableList()
        cells[row * cols + col] = current.copy(isFlagged = !current.isFlagged)
        return copy(cells = cells)
    }

    /** Coloca las minas al azar, sin poner ninguna en la casilla tocada ni a su alrededor. */
    internal fun placeMines(safeRow: Int, safeCol: Int, random: Random = Random.Default): MinesweeperBoard {
        val safe = (neighbours(safeRow, safeCol) + (safeRow to safeCol)).map { (r, c) -> r * cols + c }.toSet()
        // Si el tablero es muy pequeño, al menos se respeta la casilla tocada
        val candidates = cells.indices.filter { it !in safe }.ifEmpty { cells.indices.filter { it != safeRow * cols + safeCol } }
        val mines = candidates.shuffled(random).take(mineCount).toSet()
        return withMines(mines)
    }

    /** Pone las minas en esas posiciones (índice = fila × columnas + columna) y calcula los números. */
    internal fun withMines(mines: Set<Int>): MinesweeperBoard {
        val cells = List(rows * cols) { index ->
            val (r, c) = index / cols to index % cols
            Cell(
                isMine = index in mines,
                adjacentMines = neighbours(r, c).count { (nr, nc) -> nr * cols + nc in mines },
                isFlagged = this.cells[index].isFlagged,
            )
        }
        return copy(cells = cells, mineCount = mines.size, minesPlaced = true)
    }

    private fun neighbours(row: Int, col: Int): List<Pair<Int, Int>> =
        (-1..1).flatMap { dr -> (-1..1).map { dc -> row + dr to col + dc } }
            .filter { (r, c) -> (r != row || c != col) && r in 0 until rows && c in 0 until cols }
}

/** Reglas y puntos del Buscaminas. */
object MinesweeperRules {
    const val ROWS = 10
    const val COLS = 8
    const val MINES = 12

    /** Puntos por cada casilla sin mina descubierta. */
    const val POINTS_PER_CELL = 5
    /** Premio por ganar, más un extra por cada segundo que sobre de [TIME_BONUS_SECONDS]. */
    const val WIN_BONUS = 500
    const val TIME_BONUS_SECONDS = 300
    const val POINTS_PER_SECOND_LEFT = 2

    fun newBoard() = MinesweeperBoard(ROWS, COLS, MINES)

    /** Ej.: ganar en 100 s = 68 casillas × 5 + 500 + 200 × 2 = 1240 puntos. Perder: solo las casillas. */
    fun score(board: MinesweeperBoard, seconds: Int): Int {
        val cells = board.revealedSafeCells * POINTS_PER_CELL
        if (board.status != MinesweeperStatus.WON) return cells
        return cells + WIN_BONUS + (TIME_BONUS_SECONDS - seconds).coerceAtLeast(0) * POINTS_PER_SECOND_LEFT
    }
}
