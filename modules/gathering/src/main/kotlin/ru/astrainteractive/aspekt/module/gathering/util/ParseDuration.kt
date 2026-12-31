package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.serialization.GatheringDurationSerializer
import kotlin.time.Duration

internal fun parseDuration(raw: String, allowed: ClosedRange<Duration>): Result<Duration> {
    val duration = GatheringDurationSerializer.parse(raw).getOrElse { t -> return Result.failure(t) }
    return duration.ensureIn(name = "duration", allowed = allowed)
}
