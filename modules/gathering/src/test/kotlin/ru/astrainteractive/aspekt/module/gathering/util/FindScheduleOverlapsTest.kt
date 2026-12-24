@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringOverlap
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class FindScheduleOverlapsTest {
    private val moscow = ZoneId.of("Europe/Moscow")
    private val now = Instant.parse("2026-12-24T12:00:00Z")
    private val sunday = buildGathering(
        id = "sunday",
        schedule = GatheringSchedule(
            day = DayOfWeek.SUNDAY,
            time = LocalTime.of(20, 0),
            timeZone = moscow
        ),
        duration = 2.hours
    )
    private val party = buildGathering(
        id = "party",
        schedule = GatheringSchedule(
            day = DayOfWeek.SUNDAY,
            time = LocalTime.of(21, 0),
            timeZone = moscow
        ),
        duration = 1.hours
    )
    private val wednesday = buildGathering(
        id = "wednesday",
        schedule = GatheringSchedule(
            day = DayOfWeek.WEDNESDAY,
            time = LocalTime.of(12, 0),
            timeZone = moscow
        ),
        duration = 1.hours
    )

    private fun buildGathering(id: String, schedule: GatheringSchedule?, duration: Duration): Gathering {
        return Gathering(
            id = GatheringId(id),
            name = LocalizedText.shared(id),
            barText = LocalizedText.shared("%name% %time%"),
            barColor = GatheringBarColor.BLUE,
            barStyle = GatheringBarStyle.PROGRESS,
            isBarDraining = true,
            duration = duration,
            schedule = schedule,
            announceBefore = emptyList()
        )
    }

    @Test
    fun GIVEN_sunday_and_party_overlapping_WHEN_checked_THEN_one_pair_is_found() {
        val gatherings = listOf(
            sunday,
            party,
            wednesday
        )
        val overlaps = findScheduleOverlaps(gatherings, now)

        assertEquals(listOf(GatheringOverlap(firstId = sunday.id, secondId = party.id)), overlaps)
    }

    @Test
    fun GIVEN_same_pair_in_reversed_order_WHEN_checked_THEN_same_pair_is_found() {
        val gatherings = listOf(
            party,
            sunday,
            wednesday
        )
        val overlaps = findScheduleOverlaps(gatherings, now)

        assertEquals(
            setOf(sunday.id, party.id),
            overlaps.map { overlap -> setOf(overlap.firstId, overlap.secondId) }.single()
        )
    }

    @Test
    fun GIVEN_back_to_back_gatherings_WHEN_checked_THEN_no_pair_is_found() {
        val firstHour = buildGathering(
            id = "sunday",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(20, 0),
                timeZone = moscow
            ),
            duration = 1.hours
        )

        val overlaps = findScheduleOverlaps(listOf(firstHour, party), now)

        assertEquals(emptyList<GatheringOverlap>(), overlaps)
    }

    @Test
    fun GIVEN_gathering_crossing_the_week_edge_WHEN_checked_THEN_one_pair_is_found() {
        val night = buildGathering(
            id = "night",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(23, 0),
                timeZone = moscow
            ),
            duration = 3.hours
        )
        val monday = buildGathering(
            id = "monday",
            schedule = GatheringSchedule(
                day = DayOfWeek.MONDAY,
                time = LocalTime.of(1, 0),
                timeZone = moscow
            ),
            duration = 1.hours
        )

        val overlaps = findScheduleOverlaps(listOf(night, monday), now)

        assertEquals(listOf(GatheringOverlap(firstId = night.id, secondId = monday.id)), overlaps)
    }

    @Test
    fun GIVEN_gatherings_in_different_zones_WHEN_checked_THEN_one_pair_is_found() {
        val utcSunday = buildGathering(
            id = "utc-sunday",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(17, 30),
                timeZone = ZoneId.of("UTC")
            ),
            duration = 1.hours
        )
        val moscowSunday = buildGathering(
            id = "sunday",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(20, 0),
                timeZone = moscow
            ),
            duration = 1.hours
        )

        val overlaps = findScheduleOverlaps(listOf(moscowSunday, utcSunday), now)

        assertEquals(listOf(GatheringOverlap(firstId = moscowSunday.id, secondId = utcSunday.id)), overlaps)
    }

    @Test
    fun GIVEN_gathering_without_schedule_WHEN_checked_THEN_no_pair_is_found() {
        val unscheduled = buildGathering(
            id = "unscheduled",
            schedule = null,
            duration = 1.hours
        )

        val overlaps = findScheduleOverlaps(listOf(sunday, unscheduled), now)

        assertEquals(emptyList<GatheringOverlap>(), overlaps)
    }
}
