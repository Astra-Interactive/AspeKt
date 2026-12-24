package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringTimeFormatError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import java.time.format.DateTimeFormatter
import kotlin.Result.Companion.success

internal fun parseTimeFormat(raw: String): Result<DateTimeFormatter> {
    return runCatching { DateTimeFormatter.ofPattern(raw) }
        .fold(
            onSuccess = ::success,
            onFailure = { t ->
                val formatError = when (t) {
                    is IllegalArgumentException -> {
                        GatheringTimeFormatError("'$raw' is not a date and time format: ${t.message}", t)
                    }

                    else -> GatheringUnknownError("Could not read the date and time format '$raw': $t", t)
                }
                Result.failure(formatError)
            }
        )
}
