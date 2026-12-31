package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.module.gathering.serialization.DayOfWeekSerializer
import ru.astrainteractive.aspekt.module.gathering.serialization.LocalTimeSerializer
import ru.astrainteractive.aspekt.module.gathering.serialization.ZoneIdSerializer
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.days

@Serializable
internal data class GatheringSchedule(
    @SerialName("day")
    @Serializable(with = DayOfWeekSerializer::class)
    val day: DayOfWeek,
    @SerialName("time")
    @Serializable(with = LocalTimeSerializer::class)
    val time: LocalTime,
    @SerialName("time_zone")
    @Serializable(with = ZoneIdSerializer::class)
    val timeZone: ZoneId
) {
    companion object {
        val PERIOD = 7.days
    }
}
