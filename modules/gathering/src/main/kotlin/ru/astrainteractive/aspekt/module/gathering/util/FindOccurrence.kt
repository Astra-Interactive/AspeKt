package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringOccurrence
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

internal fun findDueOccurrence(gathering: Gathering, state: GatheringState, now: Instant): GatheringOccurrence? {
    val schedule = gathering.schedule ?: return null
    val start = schedule.computeStartAtOrBefore(now)
    if (start + gathering.duration <= now) return null
    if (state.isFinished(gathering.id, start)) return null
    return GatheringOccurrence(
        gathering = gathering,
        start = start,
        timeZone = schedule.timeZone
    )
}

internal fun findNextOccurrence(
    gathering: Gathering,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): GatheringOccurrence? {
    val schedule = gathering.schedule ?: return null
    val nextStart = generateSequence(schedule.computeStartAfter(now), schedule::computeStartAfter)
        .first { start ->
            isStartPossible(
                id = gathering.id,
                start = start,
                state = state,
                settings = settings,
                now = now
            )
        }
    return GatheringOccurrence(
        gathering = gathering,
        start = nextStart,
        timeZone = schedule.timeZone
    )
}

internal fun findNearestOccurrence(
    gathering: Gathering,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): GatheringOccurrence? {
    val due = findDueOccurrence(
        gathering = gathering,
        state = state,
        now = now
    )
    if (due != null) return due
    return findNextOccurrence(
        gathering = gathering,
        state = state,
        settings = settings,
        now = now
    )
}

internal fun findOverlappedOccurrence(
    running: RunningGathering,
    settings: GatheringSettings,
    state: GatheringState,
    now: Instant
): GatheringOccurrence? {
    return settings.catalog.gatherings
        .filter { gathering -> gathering.id != running.id }
        .mapNotNull { gathering ->
            findNearestOccurrence(
                gathering = gathering,
                state = state,
                settings = settings,
                now = now
            )
        }
        .filter { occurrence -> occurrence.start < running.computeEnd() }
        .minByOrNull(GatheringOccurrence::start)
}
