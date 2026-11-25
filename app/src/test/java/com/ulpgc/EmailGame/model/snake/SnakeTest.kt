package com.ulpgc.EmailGame.model.snake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeTest {

    /** Serpiente de 3 en un tablero de 10×10, cabeza en (5,5) mirando a la derecha y comida delante. */
    private val game = SnakeGame(
        cols = 10,
        rows = 10,
        body = listOf(Point(5, 5), Point(4, 5), Point(3, 5)),
        direction = Direction.RIGHT,
        food = Point(6, 5),
    )

    @Test
    fun alComerCreceYSumaPuntos() {
        val after = game.step()
        assertEquals(Point(6, 5), after.head)
        assertEquals(4, after.body.size)
        assertEquals(1, after.foodEaten)
        assertEquals(SnakeRules.POINTS_PER_FOOD, SnakeRules.score(after))
        assertTrue(after.food != null && after.food !in after.body)
    }

    @Test
    fun sinComerSoloSeMueve() {
        val after = game.copy(food = Point(0, 0)).step()
        assertEquals(listOf(Point(6, 5), Point(5, 5), Point(4, 5)), after.body)
    }

    @Test
    fun noPuedeDarseLaVuelta() {
        val after = game.copy(food = Point(0, 0)).turn(Direction.LEFT).step()
        assertEquals(Point(6, 5), after.head)
        assertFalse(after.isOver)
    }

    @Test
    fun chocarConLaParedTermina() {
        var g = game.copy(food = Point(0, 0))
        repeat(5) { g = g.step() }
        assertTrue(g.isOver)
    }

    @Test
    fun chocarConsigoMismaTermina() {
        val long = SnakeGame(
            cols = 10, rows = 10,
            body = listOf(Point(5, 5), Point(4, 5), Point(4, 6), Point(5, 6), Point(6, 6)),
            direction = Direction.RIGHT, food = Point(0, 0),
        )
        assertTrue(long.turn(Direction.DOWN).step().isOver)
    }

    @Test
    fun vaMasRapidoAlComer() {
        assertEquals(SnakeRules.START_TICK_MS, SnakeRules.tickMillis(0))
        assertTrue(SnakeRules.tickMillis(5) < SnakeRules.tickMillis(0))
        assertEquals(SnakeRules.MIN_TICK_MS, SnakeRules.tickMillis(1000))
    }
}
