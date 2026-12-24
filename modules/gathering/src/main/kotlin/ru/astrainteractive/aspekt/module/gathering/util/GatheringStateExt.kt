package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import kotlin.time.Instant

internal fun GatheringState.isFinished(id: GatheringId, start: Instant): Boolean {
    val lastStart = finished[id] ?: return false
    return start <= lastStart
}

internal fun GatheringState.withFinished(id: GatheringId, start: Instant): GatheringState {
    val updated = buildMap {
        putAll(finished)
        put(id, start)
    }
    return copy(finished = updated)
}

internal fun GatheringState.withAnnounced(
    id: GatheringId,
    occurrence: GatheringState.AnnouncedOccurrence
): GatheringState {
    val updated = buildMap {
        putAll(announced)
        put(id, occurrence)
    }
    return copy(announced = updated)
}

internal fun GatheringState.withStopped(now: Instant, isRestarted: Boolean): GatheringState {
    val stopped = copy(running = null)
    val id = running?.id ?: return stopped
    return if (isRestarted && isFinished(id, now)) stopped.withFinished(id, now) else stopped
}
