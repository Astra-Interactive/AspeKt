package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

internal fun RunningGathering.computeEnd(): Instant = countedFrom + duration

internal fun RunningGathering.computeRemainingFraction(end: Instant, now: Instant): Float {
    val fraction = (end - now) / (end - startedAt)
    return fraction.toFloat().coerceIn(0f, 1f)
}
