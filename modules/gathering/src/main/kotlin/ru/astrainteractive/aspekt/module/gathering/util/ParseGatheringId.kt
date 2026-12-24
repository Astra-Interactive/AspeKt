package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringIdError

private val ID_PATTERN = Regex("[A-Za-z0-9_.+-]+")

internal fun parseGatheringId(raw: String): Result<GatheringId> {
    if (!raw.matches(ID_PATTERN)) {
        return Result.failure(GatheringIdError("'$raw' is not an id, use latin letters, digits, '_', '-', '.' and '+'"))
    }
    return Result.success(GatheringId(raw))
}
