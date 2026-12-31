package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringDurationError
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import kotlin.time.Duration

internal fun parseDuration(raw: String): Result<Duration> {
    val text = raw.trim().lowercase()
    if (!text.matches(Gathering.DURATION_PATTERN)) {
        return Result.failure(GatheringDurationError("'$raw' is not a duration, write it like 1h30m"))
    }
    return Result.success(DurationSerializer.toDuration(text))
}

internal fun parseDuration(raw: String, allowed: ClosedRange<Duration>): Result<Duration> {
    val duration = parseDuration(raw).getOrElse { t -> return Result.failure(t) }
    return duration.ensureIn(name = "duration", allowed = allowed)
}
