package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import ru.astrainteractive.aspekt.module.gathering.serialization.GatheringDurationListSerializer
import ru.astrainteractive.aspekt.module.gathering.serialization.GatheringDurationSerializer
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class Gathering(
    @Transient
    val id: GatheringId = GatheringId(""),
    @SerialName("name")
    val name: LocalizedText,
    @SerialName("bar_text")
    val barText: LocalizedText,
    @SerialName("bar_color")
    val barColor: GatheringBarColor = GatheringBarColor.BLUE,
    @SerialName("bar_style")
    val barStyle: GatheringBarStyle = GatheringBarStyle.PROGRESS,
    @SerialName("bar_drains")
    val isBarDraining: Boolean = true,
    @SerialName("duration")
    @Serializable(with = GatheringDurationSerializer::class)
    val duration: Duration,
    @SerialName("schedule")
    val schedule: GatheringSchedule? = null,
    @SerialName("announce_before")
    @Serializable(with = GatheringDurationListSerializer::class)
    val announceBefore: List<Duration> = listOf(
        1.days,
        1.hours,
        10.minutes
    )
) {
    companion object {
        val ALLOWED_DURATION = 1.seconds..7.days.minus(1.seconds)
    }
}
