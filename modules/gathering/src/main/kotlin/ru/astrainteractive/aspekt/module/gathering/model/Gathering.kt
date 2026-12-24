package ru.astrainteractive.aspekt.module.gathering.model

import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

internal data class Gathering(
    val id: GatheringId,
    val name: LocalizedText,
    val barText: LocalizedText,
    val barColor: GatheringBarColor,
    val barStyle: GatheringBarStyle,
    val isBarDraining: Boolean,
    val duration: Duration,
    val schedule: GatheringSchedule?,
    val announceBefore: List<Duration>
) {
    init {
        require(duration in ALLOWED_DURATION) { "Duration of ${id.value} is $duration" }
        require(announceBefore.all(ALLOWED_DURATION::contains)) { "Announcements of ${id.value} are $announceBefore" }
    }

    companion object {
        val ALLOWED_DURATION = 1.seconds..7.days.minus(1.seconds)
        val DURATION_PATTERN = Regex("(\\d{1,6}[wdhms])+")
    }
}
