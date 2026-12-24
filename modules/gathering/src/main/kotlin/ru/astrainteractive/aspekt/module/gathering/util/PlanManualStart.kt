package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.EarlyStartPolicy
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.ManualStart
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Duration
import kotlin.time.Instant

internal fun planManualStart(
    gathering: Gathering,
    requestedDuration: Duration?,
    settings: GatheringSettings,
    state: GatheringState,
    now: Instant
): ManualStart {
    val running = RunningGathering(
        id = gathering.id,
        startedAt = now,
        countedFrom = now,
        duration = requestedDuration ?: gathering.duration,
        isDurationOverridden = requestedDuration != null,
        isScheduled = false
    )
    val end = computeRunningEnd(
        running = running,
        state = state,
        settings = settings,
        now = now
    )
    val nearest = findNearestOccurrence(
        gathering = gathering,
        state = state,
        settings = settings,
        now = now
    )
    val counted = nearest?.takeIf { occurrence ->
        val isInWindow = occurrence.start - now <= settings.earlyStartWindow
        isInWindow || occurrence.start < end
    }
    val isScheduledEndKept = requestedDuration == null && settings.earlyStart == EarlyStartPolicy.SCHEDULED_END
    val countedFrom = counted?.start?.takeIf { isScheduledEndKept } ?: now
    return ManualStart(running = running.copy(countedFrom = countedFrom), countedOccurrence = counted)
}
