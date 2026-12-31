package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringDurationError
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal fun Duration.formatTimer(): String {
    return toComponents { hours, minutes, seconds, _ ->
        val paddedSeconds = seconds.toString().padStart(2, '0')
        if (hours == 0L) return@toComponents "$minutes:$paddedSeconds"
        "$hours:${minutes.toString().padStart(2, '0')}:$paddedSeconds"
    }
}

internal fun Duration.roundUp(): Duration {
    val step = if (this < 1.minutes) 1.seconds else 1.minutes
    return step * ceil(this / step)
}

internal fun Duration.ensureIn(name: String, allowed: ClosedRange<Duration>): Result<Duration> {
    if (this in allowed) return Result.success(this)
    val range = "from ${allowed.start} to ${allowed.endInclusive}"
    return Result.failure(GatheringDurationError("$name '$this' is out of range, it has to be $range"))
}
