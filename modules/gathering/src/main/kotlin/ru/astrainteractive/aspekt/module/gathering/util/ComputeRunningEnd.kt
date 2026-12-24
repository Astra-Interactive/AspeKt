package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringOccurrence
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

internal fun findReplacement(
    running: RunningGathering,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): GatheringOccurrence? {
    if (!isReplacedBySchedule(running, settings)) return null
    return findOverlappedOccurrence(
        running = running,
        settings = settings,
        state = state,
        now = now
    )
}

internal fun computeRunningEnd(
    running: RunningGathering,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): Instant {
    val replacement = findReplacement(
        running = running,
        state = state,
        settings = settings,
        now = now
    ) ?: return running.computeEnd()
    return replacement.start.coerceAtLeast(now)
}
