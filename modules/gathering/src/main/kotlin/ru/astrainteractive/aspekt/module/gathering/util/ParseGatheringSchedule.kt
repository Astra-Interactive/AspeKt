package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringDayError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringTimeError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringTimeZoneError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import java.time.DateTimeException
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException
import kotlin.Result.Companion.success

private fun parseDay(raw: String): Result<DayOfWeek> {
    val day = DayOfWeek.entries.firstOrNull { entry -> entry.name.equals(raw.trim(), ignoreCase = true) }
        ?: return Result.failure(GatheringDayError("'$raw' is not a day, write it like SUNDAY"))
    return Result.success(day)
}

private fun parseTime(raw: String): Result<LocalTime> {
    return runCatching { LocalTime.parse(raw.trim()) }
        .fold(
            onSuccess = ::success,
            onFailure = { t ->
                val timeError = when (t) {
                    is DateTimeParseException -> GatheringTimeError("'$raw' is not a time, write it like 20:00", t)
                    else -> GatheringUnknownError("Could not read the time '$raw': $t", t)
                }
                Result.failure(timeError)
            }
        )
}

private fun parseTimeZone(raw: String): Result<ZoneId> {
    return runCatching { ZoneId.of(raw.trim()) }
        .fold(
            onSuccess = ::success,
            onFailure = { t ->
                val timeZoneError = when (t) {
                    is DateTimeException -> {
                        GatheringTimeZoneError("'$raw' is not a time zone, write it like Europe/Moscow", t)
                    }

                    else -> GatheringUnknownError("Could not read the time zone '$raw': $t", t)
                }
                Result.failure(timeZoneError)
            }
        )
}

internal fun parseGatheringSchedule(day: String, time: String, timeZone: String): Result<GatheringSchedule> {
    val schedule = GatheringSchedule(
        day = parseDay(day).getOrElse { t -> return Result.failure(t) },
        time = parseTime(time).getOrElse { t -> return Result.failure(t) },
        timeZone = parseTimeZone(timeZone).getOrElse { t -> return Result.failure(t) }
    )
    return Result.success(schedule)
}
