package com.ulpgc.EmailGame.model.snake

import kotlin.random.Random

/** Una casilla del tablero (x = columna, y = fila). */
data class Point(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    fun isOpposite(other: Direction) = dx + other.dx == 0 && dy + other.dy == 0
}

/**
 * Estado de una partida de Snake. Es inmutable: [step] devuelve el estado siguiente.
 * @param body la serpiente; el primer punto es la cabeza.
 */
data class SnakeGame(
    val cols: Int,
    val rows: Int,
    val body: List<Point>,
    val direction: Direction,
    val food: Point?,
    val foodEaten: Int = 0,
    val isOver: Boolean = false,
    /** Dirección que ha pedido el jugador; se aplica en el siguiente paso. */
    private val nextDirection: Direction = direction,
) {
    val head: Point get() = body.first()

    /** El jugador cambia de dirección. No puede darse la vuelta sobre sí mismo. */
    fun turn(to: Direction): SnakeGame =
        if (isOver || to.isOpposite(direction)) this else copy(nextDirection = to)

    /** Avanza una casilla: come, crece o choca. */
    fun step(random: Random = Random.Default): SnakeGame {
        if (isOver) return this
        val dir = nextDirection
        val newHead = Point(head.x + dir.dx, head.y + dir.dy)
        val eats = newHead == food
        // Si no come, la cola se mueve, así que puede pasar por donde estaba la cola
        val newBody = listOf(newHead) + if (eats) body else body.dropLast(1)

        val hitsWall = newHead.x !in 0 until cols || newHead.y !in 0 until rows
        val hitsItself = newHead in newBody.drop(1)
        if (hitsWall || hitsItself) return copy(direction = dir, isOver = true)

        return copy(
            body = newBody,
            direction = dir,
            nextDirection = dir,
            food = if (eats) randomFood(cols, rows, newBody, random) else food,
            foodEaten = foodEaten + if (eats) 1 else 0,
            // Si no queda sitio para más comida, la serpiente llena el tablero: fin
            isOver = eats && newBody.size == cols * rows,
        )
    }

    companion object {
        /** Serpiente de 3 casillas en el centro, mirando a la derecha. */
        fun new(cols: Int, rows: Int, random: Random = Random.Default): SnakeGame {
            val y = rows / 2
            val x = cols / 2
            val body = listOf(Point(x, y), Point(x - 1, y), Point(x - 2, y))
            return SnakeGame(cols, rows, body, Direction.RIGHT, randomFood(cols, rows, body, random))
        }

        private fun randomFood(cols: Int, rows: Int, body: List<Point>, random: Random): Point? {
            val occupied = body.toSet()
            val free = (0 until rows).flatMap { y -> (0 until cols).map { x -> Point(x, y) } }.filter { it !in occupied }
            return free.randomOrNull(random)
        }
    }
}

/** Reglas y puntos del Snake. */
object SnakeRules {
    const val COLS = 15
    const val ROWS = 18

    /** Puntos por cada comida. */
    const val POINTS_PER_FOOD = 10

    /** Tiempo entre pasos: empieza en [START_TICK_MS] y baja con cada comida hasta [MIN_TICK_MS]. */
    const val START_TICK_MS = 220L
    const val MIN_TICK_MS = 90L
    const val TICK_DECREASE_MS = 4L

    fun tickMillis(foodEaten: Int): Long = (START_TICK_MS - foodEaten * TICK_DECREASE_MS).coerceAtLeast(MIN_TICK_MS)

    fun score(game: SnakeGame): Int = game.foodEaten * POINTS_PER_FOOD
}
