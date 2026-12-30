package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class Gathering(
    @SerialName("id")
    val id: GatheringId,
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
    val announceBefore: List<
        @Serializable(with = GatheringDurationSerializer::class)
        Duration
        > = listOf(
        1.days,
        1.hours,
        10.minutes
    )
) {
    init {
        require(duration in ALLOWED_DURATION) {
            "duration '$duration' is out of range, it has to be from " +
                "${ALLOWED_DURATION.start} to ${ALLOWED_DURATION.endInclusive}"
        }
        require(announceBefore.all { before -> before in ALLOWED_DURATION }) {
            "announce_before $announceBefore has a value out of range, each has to be from " +
                "${ALLOWED_DURATION.start} to ${ALLOWED_DURATION.endInclusive}"
        }
    }

    companion object {
        val ALLOWED_DURATION = 1.seconds..7.days.minus(1.seconds)
        val DURATION_PATTERN = Regex("(\\d{1,6}[wdhms])+")
    }
}
