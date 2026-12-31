package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import kotlin.time.Duration

internal fun GatheringSettings.ensureValid(): Result<GatheringSettings> {
    val failure = listOf(
        tickInterval.ensureIn(name = "tick_interval", allowed = GatheringSettings.ALLOWED_TICK_INTERVAL),
        missedAfter.ensureIn(name = "missed_after", allowed = GatheringSettings.ALLOWED_WINDOW),
        earlyStartWindow.ensureIn(name = "early_start_window", allowed = GatheringSettings.ALLOWED_WINDOW),
        parseTimeFormat(timeFormat),
        parseTimeFormat(dateTimeFormat)
    ).firstNotNullOfOrNull(Result<*>::exceptionOrNull) ?: return Result.success(this)
    return Result.failure(failure)
}

internal fun GatheringSettings.findGathering(id: GatheringId): Gathering? = gatherings[id]

internal fun GatheringSettings.isLate(lateness: Duration): Boolean = lateness > missedAfter + tickInterval
