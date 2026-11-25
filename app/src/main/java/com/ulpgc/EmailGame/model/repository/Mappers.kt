package com.ulpgc.EmailGame.model.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.ulpgc.EmailGame.model.GameStats
import com.ulpgc.EmailGame.model.Streak
import com.ulpgc.EmailGame.model.User
import java.time.LocalDate

// Conversión de documentos users/{uid} de Firestore a clases del Model.
// Se escribe a mano (getString, getLong...) en vez de con toObject() para que
// la versión release (R8) no rompa nada al renombrar clases.

// Nombres de los campos del documento users/{uid}
internal const val NAME = "name"
internal const val EMAIL = "email"
internal const val CREATED_AT = "createdAt" // también en friendRequests
internal const val PUBLIC_ID = "publicId"
internal const val STREAK_DAYS = "streakDays"
internal const val STREAK_LAST_PLAYED = "streakLastPlayed"

// Campo de users/{uid}/friends/{amigoUid}
internal const val SINCE = "since"

// Campos de friendRequests/{fromUid}_{toUid}
internal const val FROM = "from"
internal const val FROM_NAME = "fromName"
internal const val FROM_PUBLIC_ID = "fromPublicId"
internal const val TO = "to"
internal const val TO_NAME = "toName"
internal const val TO_PUBLIC_ID = "toPublicId"

/** Convierte un documento en un User (null si no existe). */
internal fun DocumentSnapshot.toUser(): User? {
    if (!exists()) return null
    return User(
        uid = id,
        name = getString(NAME).orEmpty(),
        email = getString(EMAIL).orEmpty(),
    )
}

/** Lee la racha. Si el documento no tiene, devuelve una racha vacía. */
internal fun DocumentSnapshot.toStreak(): Streak = Streak(
    days = (getLong(STREAK_DAYS) ?: 0L).toInt(),
    lastPlayed = getString(STREAK_LAST_PLAYED)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
)

// Campos de leaderboards/{gameId}/players/{uid} (mejores partidas en un juego)
internal const val BEST_SCORE = "bestScore"
internal const val DAY_KEY = "dayKey"
internal const val DAY_BEST = "dayBest"
internal const val MONTH_KEY = "monthKey"
internal const val MONTH_BEST = "monthBest"
internal const val UPDATED_AT = "updatedAt"

/** Lee las mejores partidas de un jugador en un juego. Si no ha jugado, cada valor es 0. */
internal fun DocumentSnapshot.toGameStats(): GameStats = GameStats(
    bestScore = (getLong(BEST_SCORE) ?: 0L).toInt(),
    dayKey = getString(DAY_KEY),
    dayBest = (getLong(DAY_BEST) ?: 0L).toInt(),
    monthKey = getString(MONTH_KEY),
    monthBest = (getLong(MONTH_BEST) ?: 0L).toInt(),
)

/** Lee un campo que es una lista de textos (vacía si no existe o no es una lista). */
internal fun DocumentSnapshot.stringList(field: String): List<String> =
    (get(field) as? List<*>)?.filterIsInstance<String>().orEmpty()
