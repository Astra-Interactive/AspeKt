package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStep
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import kotlin.time.Instant

private fun GatheringState.ignoreImpossibleFinished(now: Instant): GatheringStep {
    val ignored = finished.filterValues { finishedStart -> finishedStart - now >= GatheringSchedule.PERIOD }
    return GatheringStep(
        state = copy(finished = finished - ignored.keys),
        notices = ignored.map { entry -> GatheringNotice.FinishedStartIgnored(entry.key, entry.value) }
    )
}

private fun GatheringState.endImpossibleRunning(now: Instant): GatheringStep {
    val impossible = running
        ?.takeIf { gathering -> gathering.startedAt - now > RunningGathering.ALLOWED_CLOCK_CORRECTION }
        ?: return GatheringStep(state = this, notices = emptyList())
    val possibleFinished = finished.filterNot { entry -> entry.key == impossible.id && entry.value > now }
    return GatheringStep(
        state = copy(running = null, finished = possibleFinished),
        notices = listOf(GatheringNotice.ImpossibleRunningEnded(impossible.id, impossible.startedAt))
    )
}

private fun settleRunning(state: GatheringState, settings: GatheringSettings, now: Instant): GatheringStep {
    val running = state.running ?: return GatheringStep(state = state, notices = emptyList())
    val gathering = settings.findGathering(running.id)
    val isRemoved = gathering == null && running.id !in settings.catalog.errorById
    val duration = gathering?.duration?.takeIf { !running.isDurationOverridden } ?: running.duration
    val current = running.copy(duration = duration)
    val overdue = now - current.computeEnd()
    if (!isRemoved && overdue.isNegative()) {
        return GatheringStep(state = state.copy(running = current), notices = emptyList())
    }
    val notice = GatheringNotice.Ended(
        id = running.id,
        gathering = gathering,
        isLate = settings.isLate(overdue)
    )
    return GatheringStep(state = state.copy(running = null), notices = listOf(notice))
}

internal fun settleState(state: GatheringState, settings: GatheringSettings, now: Instant): GatheringStep {
    val cleaned = state.ignoreImpossibleFinished(now)
    val possible = cleaned.state.endImpossibleRunning(now)
    val settled = settleRunning(
        state = possible.state,
        settings = settings,
        now = now
    )
    return GatheringStep(state = settled.state, notices = cleaned.notices + possible.notices + settled.notices)
}
