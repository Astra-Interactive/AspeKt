package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringDurationError
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import kotlin.time.Duration

internal fun parseDuration(raw: String, allowed: ClosedRange<Duration>): Result<Duration> {
    val text = raw.trim().lowercase()
    if (!text.matches(Gathering.DURATION_PATTERN)) {
        return Result.failure(GatheringDurationError("'$raw' is not a duration, write it like 1h30m"))
    }
    val duration = DurationSerializer.toDuration(text)
    if (duration !in allowed) {
        val range = "from ${allowed.start} to ${allowed.endInclusive}"
        return Result.failure(GatheringDurationError("Duration '$raw' is out of range, it has to be $range"))
    }
    return Result.success(duration)
}
