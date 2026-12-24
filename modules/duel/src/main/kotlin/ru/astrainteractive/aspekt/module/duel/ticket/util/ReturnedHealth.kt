package ru.astrainteractive.aspekt.module.duel.ticket.util

import kotlin.math.min

internal fun computeClippedHealth(health: Double, maxHealth: Double): Double {
    return health.minus(maxHealth).coerceAtLeast(0.0)
}

internal fun computeReturnedHealth(
    health: Double,
    clippedHealth: Double,
    maxHealth: Double
): Double {
    return min(health + clippedHealth, maxHealth)
}
