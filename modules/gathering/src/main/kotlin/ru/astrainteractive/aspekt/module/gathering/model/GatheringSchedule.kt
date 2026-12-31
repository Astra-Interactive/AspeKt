@file:UseContextualSerialization(LocalTime::class, ZoneId::class)

package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseContextualSerialization
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.days

@Serializable
internal data class GatheringSchedule(
    @SerialName("day")
    val day: DayOfWeek,
    @SerialName("time")
    val time: LocalTime,
    @SerialName("time_zone")
    val timeZone: ZoneId
) {
    companion object {
        val PERIOD = 7.days
    }
}
