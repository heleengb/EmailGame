package com.ulpgc.EmailGame.model.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.ulpgc.EmailGame.model.PlayerStats
import com.ulpgc.EmailGame.model.Streak
import com.ulpgc.EmailGame.model.User
import java.time.LocalDate

// Conversión de documentos users/{uid} de Firestore a clases del Model.
// Se escribe a mano (getString, getLong...) en vez de con toObject() para que
// la versión release (R8) no rompa nada al renombrar clases.

// Nombres de los campos del documento users/{uid}
internal const val PUBLIC_ID = "publicId"
internal const val STREAK_DAYS = "streakDays"
internal const val STREAK_LAST_PLAYED = "streakLastPlayed"
internal const val TOTAL_POINTS = "totalPoints"
internal const val DAY_KEY = "dayKey"
internal const val DAY_POINTS = "dayPoints"
internal const val MONTH_KEY = "monthKey"
internal const val MONTH_POINTS = "monthPoints"

/** Convierte un documento en un User (null si no existe). */
internal fun DocumentSnapshot.toUser(): User? {
    if (!exists()) return null
    return User(
        uid = id,
        name = getString("name").orEmpty(),
        email = getString("email").orEmpty(),
    )
}

/** Lee la racha. Si el documento no tiene, devuelve una racha vacía. */
internal fun DocumentSnapshot.toStreak(): Streak = Streak(
    days = (getLong(STREAK_DAYS) ?: 0L).toInt(),
    lastPlayed = getString(STREAK_LAST_PLAYED)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
)

/** Lee los puntos. Si el documento no tiene, devuelve todo a 0. */
internal fun DocumentSnapshot.toPlayerStats(): PlayerStats = PlayerStats(
    totalPoints = (getLong(TOTAL_POINTS) ?: 0L).toInt(),
    dayKey = getString(DAY_KEY),
    dayPoints = (getLong(DAY_POINTS) ?: 0L).toInt(),
    monthKey = getString(MONTH_KEY),
    monthPoints = (getLong(MONTH_POINTS) ?: 0L).toInt(),
)
