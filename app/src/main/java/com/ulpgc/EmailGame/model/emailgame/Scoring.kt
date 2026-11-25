package com.ulpgc.EmailGame.model.emailgame

/**
 * Puntos de EmailG@me: cada reto tiene [SECONDS_PER_RULE] segundos desde que aparece.
 * Al cumplirlo por primera vez te llevas un punto por cada segundo que sobraba.
 * Si se acaba el tiempo no pasa nada: hay que cumplirlo igual, pero ese reto da 0 puntos.
 */
object EmailGameScoring {
    const val SECONDS_PER_RULE = 100

    /** Suma de los puntos de todos los retos ya conseguidos. */
    fun total(progress: Collection<RuleProgress>): Int = progress.sumOf { it.points ?: 0 }
}

/**
 * El reloj y los puntos de un reto.
 * @param points null mientras no se ha conseguido; después, los puntos que dio (0 si se acabó el tiempo).
 */
data class RuleProgress(
    val secondsLeft: Int = EmailGameScoring.SECONDS_PER_RULE,
    val points: Int? = null,
) {
    val isDone: Boolean get() = points != null
    val isTimeUp: Boolean get() = secondsLeft == 0

    /** Pasa un segundo (el reloj se para al llegar a 0 o al conseguir el reto). */
    fun tick(): RuleProgress = if (isDone) this else copy(secondsLeft = (secondsLeft - 1).coerceAtLeast(0))

    /** Se ha cumplido el reto: se apuntan los segundos que sobraban. Solo cuenta la primera vez. */
    fun complete(): RuleProgress = if (isDone) this else copy(points = secondsLeft)
}
