package ru.astrainteractive.aspekt.module.gathering.model

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

internal data class GatheringSchedule(
    val day: DayOfWeek,
    val time: LocalTime,
    val timeZone: ZoneId
)
