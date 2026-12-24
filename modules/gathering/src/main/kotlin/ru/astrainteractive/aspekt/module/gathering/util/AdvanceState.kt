package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringOccurrence
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStep
import ru.astrainteractive.aspekt.module.gathering.model.MissedAnnouncementPolicy
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

private fun startOccurrence(
    occurrence: GatheringOccurrence,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant
): GatheringStep {
    val gathering = occurrence.gathering
    val finished = state.withFinished(gathering.id, occurrence.start)
    val running = state.running
    if (running?.id == gathering.id) return GatheringStep(state = finished, notices = emptyList())
    if (running != null && !isReplacedBySchedule(running, settings)) {
        val notice = GatheringNotice.Skipped(id = gathering.id, runningId = running.id)
        return GatheringStep(state = finished, notices = listOf(notice))
    }
    val started = RunningGathering(
        id = gathering.id,
        startedAt = occurrence.start,
        countedFrom = occurrence.start,
        duration = gathering.duration,
        isDurationOverridden = false,
        isScheduled = true
    )
    val ended = running?.let { replaced ->
        GatheringNotice.Ended(
            id = replaced.id,
            gathering = settings.findGathering(replaced.id),
            isLate = false
        )
    }
    return GatheringStep(
        state = finished.copy(running = started),
        notices = listOfNotNull(ended, GatheringNotice.Started(gathering, started.computeEnd() - now))
    )
}

private fun announceNext(
    gathering: Gathering,
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant,
    hasRecipients: Boolean
): GatheringStep {
    val unchanged = GatheringStep(state = state, notices = emptyList())
    val start = gathering.schedule?.computeStartAfter(now) ?: return unchanged
    val isPossible = isStartPossible(
        id = gathering.id,
        start = start,
        state = state,
        settings = settings,
        now = now
    )
    if (!isPossible) return unchanged
    val timeLeft = start - now
    val before = gathering.announceBefore
        .filter { offset -> offset >= timeLeft }
        .minOrNull()
        ?: return unchanged
    val announced = state.announced[gathering.id]?.takeIf { occurrence -> occurrence.start == start }
    if (announced != null && announced.before <= before) return unchanged
    val isMissed = settings.isLate(before - timeLeft)
    if (isMissed && settings.isWaitingForPlayers && !hasRecipients) return unchanged
    val isSilent = isMissed && settings.missedAnnouncements == MissedAnnouncementPolicy.SKIP
    val notice = GatheringNotice.Approaching(gathering, timeLeft)
    return GatheringStep(
        state = state.withAnnounced(gathering.id, GatheringState.AnnouncedOccurrence(start, before)),
        notices = listOf(notice).filterNot { isSilent }
    )
}

internal fun advanceState(
    state: GatheringState,
    settings: GatheringSettings,
    now: Instant,
    hasRecipients: Boolean
): GatheringStep {
    val settled = settleState(
        state = state,
        settings = settings,
        now = now
    )
    val started = settings.gatherings
        .mapNotNull { gathering ->
            findDueOccurrence(
                gathering = gathering,
                state = settled.state,
                now = now
            )
        }
        .sortedBy(GatheringOccurrence::start)
        .fold(settled) { step, occurrence ->
            val next = startOccurrence(
                occurrence = occurrence,
                state = step.state,
                settings = settings,
                now = now
            )
            GatheringStep(state = next.state, notices = step.notices + next.notices)
        }
    return settings.gatherings.fold(started) { step, gathering ->
        val next = announceNext(
            gathering = gathering,
            state = step.state,
            settings = settings,
            now = now,
            hasRecipients = hasRecipients
        )
        GatheringStep(state = next.state, notices = step.notices + next.notices)
    }
}
