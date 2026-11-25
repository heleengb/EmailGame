package com.ulpgc.EmailGame.model.emailgame

import java.time.LocalDate
import kotlin.random.Random

/**
 * Los retos del día: cada día salen [PER_DAY] retos de [ALL_RULES]. Cada jugador tiene su propia baraja
 * (depende de su uid), así que a cada uno le salen retos distintos y no se pueden copiar el email.
 *
 * Para que se repitan lo menos posible funciona como una baraja: se barajan todos los retos y cada día
 * se reparten los [PER_DAY] siguientes. Cuando se acaba la baraja se vuelve a barajar entera, pero los que
 * salieron ayer y hoy van al fondo. Así un reto no sale dos días seguidos y todos salen antes de repetir.
 *
 * No hace falta guardar nada: la baraja de cada jugador se calcula siempre igual desde [FIRST_DAY].
 */
object DailyChallenges {
    const val PER_DAY = 10

    /** Día desde el que se empieza a repartir. */
    val FIRST_DAY: LocalDate = LocalDate.of(2026, 1, 1)

    private const val SEED = 20260101L

    /**
     * Los retos de [day], ordenados de más fácil a más difícil (en el orden de [rules]),
     * seguidos de los demás retos como reserva por si alguno no se puede cargar (sin Internet...).
     */
    fun forDay(day: LocalDate, player: String, rules: List<Rule> = ALL_RULES): List<Rule> {
        val picks = picksForDay(day, player, rules)
        val reserves = rules.filterNot { it in picks }.shuffled(Random(seed(player) + day.toEpochDay()))
        return picks.sortedBy { rules.indexOf(it) } + reserves
    }

    /** Los [PER_DAY] retos de [day] para [player] (sin ordenar). */
    fun picksForDay(day: LocalDate, player: String, rules: List<Rule> = ALL_RULES): Set<Rule> {
        val days = (day.toEpochDay() - FIRST_DAY.toEpochDay()).coerceAtLeast(0)
        val random = Random(seed(player))
        val deck = ArrayDeque<Rule>()
        var picks = emptySet<Rule>()
        for (i in 0..days) picks = deal(deck, rules, random, yesterday = picks)
        return picks
    }

    /** Semilla de la baraja de cada jugador (el mismo uid da siempre la misma). */
    private fun seed(player: String): Long = SEED * 31 + player.hashCode()

    private fun deal(deck: ArrayDeque<Rule>, rules: List<Rule>, random: Random, yesterday: Set<Rule>): Set<Rule> {
        val count = PER_DAY.coerceAtMost(rules.size)
        val picks = linkedSetOf<Rule>()
        val postponed = mutableListOf<Rule>()
        while (picks.size < count) {
            if (deck.isEmpty()) {
                // Baraja nueva: los que salieron ayer y los que ya han salido hoy, al fondo
                val fresh = rules.filterNot { it in yesterday || it in picks }
                deck += fresh.shuffled(random) + (yesterday - picks).shuffled(random) + picks.shuffled(random)
            }
            val rule = deck.removeFirst()
            if (rule in picks) continue
            val needed = rule.requires.filterNot { it in picks } + rule
            if (picks.size + needed.size > count) { // hoy no cabe con lo que necesita: sale la primera mañana
                postponed += rule
                continue
            }
            picks += needed
            deck.removeAll(needed.toSet())
        }
        deck.addAll(0, postponed.filterNot { it in deck })
        return picks
    }
}
