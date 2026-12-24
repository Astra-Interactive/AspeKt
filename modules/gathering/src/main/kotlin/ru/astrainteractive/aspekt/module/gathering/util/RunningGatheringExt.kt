package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

internal fun RunningGathering.isPossible(): Boolean {
    val countedShift = countedFrom.minus(startedAt).absoluteValue
    return duration in Gathering.ALLOWED_DURATION && countedShift < GatheringSchedule.PERIOD
}

internal fun RunningGathering.computeEnd(): Instant = countedFrom + duration

internal fun RunningGathering.computeRemainingFraction(end: Instant, now: Instant): Float {
    val fraction = (end - now) / (end - startedAt)
    return fraction.toFloat().coerceIn(0f, 1f)
}
