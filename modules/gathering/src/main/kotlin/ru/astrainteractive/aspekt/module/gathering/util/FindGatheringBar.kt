package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringBar
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import kotlin.time.Instant

internal fun findGatheringBar(state: GatheringState, settings: GatheringSettings, now: Instant): GatheringBar? {
    val running = state.running ?: return null
    val gathering = settings.findGathering(running.id) ?: return null
    val end = computeRunningEnd(
        running = running,
        state = state,
        settings = settings,
        now = now
    )
    if (end <= now) return null
    return GatheringBar(
        text = gathering.barText.replaceAll(
            PlaceholderReplacement.plain("%time%", end.minus(now).formatTimer()),
            PlaceholderReplacement("%name%", gathering.name)
        ),
        color = gathering.barColor,
        style = gathering.barStyle,
        progress = if (gathering.isBarDraining) running.computeRemainingFraction(end, now) else 1f
    )
}
