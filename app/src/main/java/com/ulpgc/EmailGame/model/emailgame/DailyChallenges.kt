package com.ulpgc.EmailGame.model.emailgame

import java.time.LocalDate
import kotlin.random.Random

/**
 * Los retos del día: cada día salen [PER_DAY] retos de [ALL_RULES]. Los [FIXED] salen siempre y los primeros;
 * el resto se reparten al azar. Cada jugador tiene su propia baraja
 * (depende de su uid), así que a cada uno le salen retos distintos y no se pueden copiar el email.
 *
 * Para que se repitan lo menos posible funciona como una baraja: se barajan los retos que no son fijos y
 * cada día se reparten los siguientes. Cuando se acaba la baraja se vuelve a barajar entera, pero los que
 * salieron ayer y hoy van al fondo. Así un reto no sale dos días seguidos y todos salen antes de repetir.
 *
 * No hace falta guardar nada: la baraja de cada jugador se calcula siempre igual desde [FIRST_DAY].
 */
object DailyChallenges {
    const val PER_DAY = 15

    /** Retos que salen todos los días, siempre los primeros y en este orden. */
    val FIXED: List<Rule> = listOf(RuleMinLength, RuleDigitSum, RuleHasAt, RuleDomain, RuleDomainName)

    /** Día desde el que se empieza a repartir. */
    val FIRST_DAY: LocalDate = LocalDate.of(2026, 1, 1)

    private const val SEED = 20260101L

    /**
     * Los retos de [day]: primero los [FIXED], luego los del azar ordenados de más fácil a más difícil
     * (en el orden de [rules]) y detrás los demás como reserva por si alguno no se puede cargar (sin Internet...).
     */
    fun forDay(day: LocalDate, player: String, rules: List<Rule> = ALL_RULES): List<Rule> {
        val fixed = fixedIn(rules)
        val random = randomPicksForDay(day, player, rules)
        val reserves = rules.filterNot { it in fixed || it in random }.shuffled(Random(seed(player) + day.toEpochDay()))
        return fixed + random.sortedBy { rules.indexOf(it) } + reserves
    }

    /** Los [PER_DAY] retos de [day] para [player]: los fijos más los del azar (sin ordenar). */
    fun picksForDay(day: LocalDate, player: String, rules: List<Rule> = ALL_RULES): Set<Rule> =
        fixedIn(rules).toSet() + randomPicksForDay(day, player, rules)

    private fun fixedIn(rules: List<Rule>): List<Rule> = FIXED.filter { it in rules }

    /** Los retos del azar de [day] (los que no son fijos). */
    private fun randomPicksForDay(day: LocalDate, player: String, rules: List<Rule>): Set<Rule> {
        val pool = rules - fixedIn(rules).toSet()
        val count = (PER_DAY - fixedIn(rules).size).coerceIn(0, pool.size)
        val days = (day.toEpochDay() - FIRST_DAY.toEpochDay()).coerceAtLeast(0)
        val random = Random(seed(player))
        val deck = ArrayDeque<Rule>()
        var picks = emptySet<Rule>()
        for (i in 0..days) picks = deal(deck, pool, count, random, yesterday = picks)
        return picks
    }

    /** Semilla de la baraja de cada jugador (el mismo uid da siempre la misma). */
    private fun seed(player: String): Long = SEED * 31 + player.hashCode()

    private fun deal(deck: ArrayDeque<Rule>, rules: List<Rule>, count: Int, random: Random, yesterday: Set<Rule>): Set<Rule> {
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
            // Los requisitos que son fijos ya salen siempre
            val needed = rule.requires.filter { it in rules && it !in picks } + rule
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
