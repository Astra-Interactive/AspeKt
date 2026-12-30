package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringDurationError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringDurationSerializer
import kotlin.time.Duration

internal fun parseDuration(raw: String, allowed: ClosedRange<Duration>): Result<Duration> {
    val duration = GatheringDurationSerializer.toDurationOrNull(raw)
        ?: return Result.failure(GatheringDurationError("'$raw' is not a duration, write it like 1h30m"))
    if (duration !in allowed) {
        val range = "from ${allowed.start} to ${allowed.endInclusive}"
        return Result.failure(GatheringDurationError("Duration '$raw' is out of range, it has to be $range"))
    }
    return Result.success(duration)
}
