package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringIdError

internal fun parseGatheringId(raw: String): Result<GatheringId> {
    if (!raw.matches(GatheringId.PATTERN)) {
        return Result.failure(GatheringIdError("'$raw' is not an id, use latin letters, digits, '_', '-', '.' and '+'"))
    }
    return Result.success(GatheringId(raw))
}
