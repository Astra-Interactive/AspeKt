@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.module.gathering.fake.FakeClock
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.EarlyStartPolicy
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStatus
import ru.astrainteractive.aspekt.module.gathering.model.MissedAnnouncementPolicy
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FindGatheringStatusUseCaseTest {
    private val sunday = buildSunday()
    private val party = buildParty()
    private val clock = FakeClock(SUNDAY_START - 2.days)
    private val repository = FakeGatheringStateRepository()
    private val settingsKrate = DefaultMutableKrate<GatheringSettings?>(
        factory = { buildSettings() },
        loader = { null }
    ).asCachedMutableKrate()
    private val statusUseCase = FindGatheringStatusUseCase(
        settingsKrate = settingsKrate,
        stateRepository = repository,
        clock = clock,
        mutex = Mutex()
    )

    private fun buildGathering(
        id: String,
        name: String,
        schedule: GatheringSchedule,
        duration: Duration
    ): Gathering {
        return Gathering(
            id = GatheringId(id),
            name = LocalizedText.shared(name),
            barText = LocalizedText.shared("%name% %time%"),
            barColor = GatheringBarColor.BLUE,
            barStyle = GatheringBarStyle.PROGRESS,
            isBarDraining = true,
            duration = duration,
            schedule = schedule,
            announceBefore = emptyList()
        )
    }

    private fun buildSunday(): Gathering {
        return buildGathering(
            id = "sunday",
            name = "Sunday gathering",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(20, 0),
                timeZone = MOSCOW
            ),
            duration = 2.hours
        )
    }

    private fun buildParty(): Gathering {
        return buildGathering(
            id = "party",
            name = "Party",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(21, 0),
                timeZone = MOSCOW
            ),
            duration = 1.hours
        )
    }

    private fun buildSettings(overlap: OverlapPolicy = OverlapPolicy.REFUSE): GatheringSettings {
        return GatheringSettings(
            tickInterval = 1.seconds,
            missedAfter = 1.minutes,
            missedAnnouncements = MissedAnnouncementPolicy.SINGLE,
            isWaitingForPlayers = true,
            isStartMessageSent = true,
            isEndMessageSent = false,
            noticeCommands = emptyList(),
            noticeCommandsLocale = Locale.ROOT,
            isRestartedAfterStop = false,
            earlyStart = EarlyStartPolicy.OWN_DURATION,
            earlyStartWindow = 3.hours,
            overlap = overlap,
            timeFormat = DateTimeFormatter.ofPattern("HH:mm"),
            dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM HH:mm"),
            gatherings = listOf(sunday, party),
            invalidIds = emptySet()
        )
    }

    @Test
    fun GIVEN_scheduled_sunday_running_WHEN_status_is_read_THEN_next_is_sunday_next_week(): TestResult {
        return runTest {
            repository.state = GatheringState(
                running = RunningGathering(
                    id = sunday.id,
                    startedAt = SUNDAY_START,
                    countedFrom = SUNDAY_START,
                    duration = 2.hours,
                    isDurationOverridden = false,
                    isScheduled = true
                ),
                finished = mapOf(sunday.id to SUNDAY_START)
            )
            clock.current = SUNDAY_START + 30.minutes

            val status = assertIs<GatheringStatus.Known>(statusUseCase.invoke())

            val next = assertNotNull(status.next)
            assertEquals(sunday.name, next.name)
            assertEquals(7.days - 30.minutes, next.timeLeft)
        }
    }

    @Test
    fun GIVEN_manual_sunday_replace_policy_WHEN_read_THEN_next_is_party_in_thirty_minutes(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(overlap = OverlapPolicy.REPLACE))
            repository.state = GatheringState(
                running = RunningGathering(
                    id = sunday.id,
                    startedAt = SUNDAY_START,
                    countedFrom = SUNDAY_START,
                    duration = 2.hours,
                    isDurationOverridden = false,
                    isScheduled = false
                ),
                finished = mapOf(sunday.id to SUNDAY_START)
            )
            clock.current = SUNDAY_START + 30.minutes

            val status = assertIs<GatheringStatus.Known>(statusUseCase.invoke())

            assertEquals(30.minutes, assertNotNull(status.current).timeLeft)
            val next = assertNotNull(status.next)
            assertEquals(party.name, next.name)
            assertEquals(30.minutes, next.timeLeft)
        }
    }

    @Test
    fun GIVEN_finished_mark_after_next_start_WHEN_status_is_read_THEN_next_is_sunday_in_one_hour(): TestResult {
        return runTest {
            repository.state = GatheringState(finished = mapOf(sunday.id to SUNDAY_START + 14.days))
            clock.current = SUNDAY_START - 1.hours

            val status = assertIs<GatheringStatus.Known>(statusUseCase.invoke())

            val next = assertNotNull(status.next)
            assertEquals(sunday.name, next.name)
            assertEquals(1.hours, next.timeLeft)
        }
    }

    @Test
    fun GIVEN_unformattable_time_WHEN_status_is_read_THEN_start_is_local_date_time(): TestResult {
        return runTest {
            val unformattable = DateTimeFormatter.ofPattern("pH:mm")
            settingsKrate.save(buildSettings().copy(timeFormat = unformattable, dateTimeFormat = unformattable))
            clock.current = SUNDAY_START - 1.hours

            val status = assertIs<GatheringStatus.Known>(statusUseCase.invoke())

            assertEquals("2026-12-27T20:00", assertNotNull(status.next).start)
        }
    }

    private companion object {
        val MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
    }
}
