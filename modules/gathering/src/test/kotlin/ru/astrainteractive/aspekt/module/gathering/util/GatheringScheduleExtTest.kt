@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class GatheringScheduleExtTest {
    private val moscow = ZoneId.of("Europe/Moscow")
    private val sundayStart = Instant.parse("2026-12-27T17:00:00Z")
    private val sundaySchedule = GatheringSchedule(
        day = DayOfWeek.SUNDAY,
        time = LocalTime.of(20, 0),
        timeZone = moscow
    )

    private fun buildNightGathering(): Gathering {
        return Gathering(
            id = GatheringId("night"),
            name = LocalizedText.shared("Night"),
            barText = LocalizedText.shared("%name% %time%"),
            barColor = GatheringBarColor.BLUE,
            barStyle = GatheringBarStyle.PROGRESS,
            isBarDraining = true,
            duration = 3.hours,
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(23, 0),
                timeZone = moscow
            ),
            announceBefore = emptyList()
        )
    }

    @Test
    fun GIVEN_moment_before_this_weeks_start_WHEN_next_start_is_searched_THEN_returns_this_start() {
        val next = sundaySchedule.computeStartAfter(Instant.parse("2026-12-24T12:00:00Z"))

        assertEquals(sundayStart, next)
    }

    @Test
    fun GIVEN_moment_at_the_start_WHEN_starts_are_searched_THEN_next_is_next_week_and_previous_is_this_one() {
        val next = sundaySchedule.computeStartAfter(sundayStart)
        val previous = sundaySchedule.computeStartAtOrBefore(sundayStart)

        assertEquals(sundayStart + 7.days, next)
        assertEquals(sundayStart, previous)
    }

    @Test
    fun GIVEN_moment_one_second_before_the_start_WHEN_previous_start_is_searched_THEN_returns_last_weeks_start() {
        val previous = sundaySchedule.computeStartAtOrBefore(sundayStart - 1.seconds)

        assertEquals(sundayStart - 7.days, previous)
    }

    @Test
    fun GIVEN_schedule_on_a_later_day_WHEN_next_start_is_searched_THEN_returns_that_day_in_its_zone() {
        val mondaySchedule = GatheringSchedule(
            day = DayOfWeek.MONDAY,
            time = LocalTime.of(0, 30),
            timeZone = moscow
        )

        val next = mondaySchedule.computeStartAfter(Instant.parse("2026-12-27T21:00:00Z"))

        assertEquals(Instant.parse("2026-12-27T21:30:00Z"), next)
    }

    @Test
    fun GIVEN_gathering_crossing_midnight_WHEN_searched_after_midnight_THEN_returns_the_sunday_occurrence() {
        val occurrence = findDueOccurrence(
            gathering = buildNightGathering(),
            state = GatheringState(),
            now = Instant.parse("2026-12-27T22:00:00Z")
        )

        assertEquals(Instant.parse("2026-12-27T20:00:00Z"), occurrence?.start)
    }

    @Test
    fun GIVEN_gathering_crossing_midnight_WHEN_searched_at_its_end_THEN_nothing_is_due() {
        val occurrence = findDueOccurrence(
            gathering = buildNightGathering(),
            state = GatheringState(),
            now = Instant.parse("2026-12-27T23:00:00Z")
        )

        assertNull(occurrence)
    }

    @Test
    fun GIVEN_schedule_in_berlin_across_dst_WHEN_starts_are_searched_THEN_offsets_follow_the_zone() {
        val berlinSchedule = GatheringSchedule(
            day = DayOfWeek.SUNDAY,
            time = LocalTime.of(20, 0),
            timeZone = ZoneId.of("Europe/Berlin")
        )
        val moment = Instant.parse("2026-03-23T00:00:00Z")

        assertEquals(Instant.parse("2026-03-29T18:00:00Z"), berlinSchedule.computeStartAfter(moment))
        assertEquals(Instant.parse("2026-03-22T19:00:00Z"), berlinSchedule.computeStartAtOrBefore(moment))
    }
}
