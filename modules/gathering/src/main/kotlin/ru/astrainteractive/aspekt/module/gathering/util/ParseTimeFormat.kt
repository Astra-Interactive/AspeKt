package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringTimeFormatError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import java.time.DateTimeException
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.Result.Companion.success
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal fun parseTimeFormat(raw: String): Result<DateTimeFormatter> {
    val sampleStart = Instant.parse("2026-09-30T23:59:00Z").toJavaInstant().atZone(ZoneOffset.UTC)
    return runCatching { DateTimeFormatter.ofPattern(raw).also { format -> format.format(sampleStart) } }
        .fold(
            onSuccess = ::success,
            onFailure = { t ->
                val formatError = when (t) {
                    is IllegalArgumentException -> {
                        GatheringTimeFormatError("'$raw' is not a date and time format: ${t.message}", t)
                    }

                    is DateTimeException -> {
                        GatheringTimeFormatError("'$raw' cannot show a date and time: ${t.message}", t)
                    }

                    else -> GatheringUnknownError("Could not read the date and time format '$raw': $t", t)
                }
                Result.failure(formatError)
            }
        )
}
