package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import kotlin.time.Instant

internal fun isStartPossible(
    id: GatheringId,
    start: Instant,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): Boolean {
    if (state.isFinished(id, start)) return false
    val running = state.running ?: return true
    if (running.id != id && isReplacedBySchedule(running, settings)) return true
    val end = computeRunningEnd(
        running = running,
        state = state,
        settings = settings,
        now = now
    )
    return start >= end
}
