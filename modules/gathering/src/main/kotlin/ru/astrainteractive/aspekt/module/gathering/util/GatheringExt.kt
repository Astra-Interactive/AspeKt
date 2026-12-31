package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringIdError

private fun GatheringId.ensureValid(): Result<GatheringId> {
    if (value.matches(GatheringId.PATTERN)) return Result.success(this)
    val message = "'$value' is not an id, use latin letters, digits, '_', '-', '.' and '+'"
    return Result.failure(GatheringIdError(message))
}

internal fun Gathering.ensureValid(): Result<Gathering> {
    val durationChecks = announceBefore
        .map { before -> before.ensureIn(name = "announce_before", allowed = Gathering.ALLOWED_DURATION) }
        .plus(duration.ensureIn(name = "duration", allowed = Gathering.ALLOWED_DURATION))
    val failure = listOf(id.ensureValid())
        .plus(durationChecks)
        .firstNotNullOfOrNull(Result<*>::exceptionOrNull)
        ?: return Result.success(this)
    return Result.failure(failure)
}
