@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.module.gathering.fake.FakeClock
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.fake.FakeLogHandler
import ru.astrainteractive.aspekt.module.gathering.model.EarlyStartPolicy
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.MissedAnnouncementPolicy
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.aspekt.module.gathering.model.StartGatheringResult
import ru.astrainteractive.aspekt.module.gathering.model.StopGatheringResult
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class StopGatheringUseCaseTest {
    private val sunday = buildSunday()
    private val party = buildParty(announceBefore = listOf(10.minutes))
    private val logHandler = FakeLogHandler()
    private val logger = Logger.getLogger("AspeKt-StopGatheringUseCase")
    private val clock = FakeClock(SUNDAY_START - 2.days)
    private val repository = FakeGatheringStateRepository()
    private val notifier = FakeGatheringNotifier()
    private val barDisplay = FakeGatheringBarDisplay()
    private val settingsKrate = DefaultMutableKrate<GatheringSettings?>(
        factory = { buildSettings() },
        loader = { null }
    ).asCachedMutableKrate()
    private val mutex = Mutex()
    private val startUseCase = StartGatheringUseCase(
        settingsKrate = settingsKrate,
        stateRepository = repository,
        notifier = notifier,
        barDisplay = barDisplay,
        clock = clock,
        mutex = mutex
    )
    private val advanceUseCase = AdvanceGatheringUseCase(
        settingsKrate = settingsKrate,
        stateRepository = repository,
        notifier = notifier,
        barDisplay = barDisplay,
        clock = clock,
        mutex = mutex
    )
    private val stopUseCase = StopGatheringUseCase(
        settingsKrate = settingsKrate,
        stateRepository = repository,
        notifier = notifier,
        barDisplay = barDisplay,
        clock = clock,
        mutex = mutex
    )

    private fun buildSunday(): Gathering {
        return Gathering(
            id = GatheringId("sunday"),
            name = LocalizedText.shared("Sunday gathering"),
            barText = LocalizedText.shared("%name% %time%"),
            barColor = GatheringBarColor.BLUE,
            barStyle = GatheringBarStyle.PROGRESS,
            isBarDraining = true,
            duration = 2.hours,
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(20, 0),
                timeZone = MOSCOW
            ),
            announceBefore = listOf(
                1.days,
                1.hours,
                10.minutes
            )
        )
    }

    private fun buildParty(announceBefore: List<Duration>): Gathering {
        return Gathering(
            id = GatheringId("party"),
            name = LocalizedText.shared("Party"),
            barText = LocalizedText.shared("%name% %time%"),
            barColor = GatheringBarColor.BLUE,
            barStyle = GatheringBarStyle.PROGRESS,
            isBarDraining = true,
            duration = 1.hours,
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(21, 0),
                timeZone = MOSCOW
            ),
            announceBefore = announceBefore
        )
    }

    private fun buildSettings(
        gatherings: List<Gathering> = listOf(sunday),
        isRestartedAfterStop: Boolean = false
    ): GatheringSettings {
        return GatheringSettings(
            tickInterval = 1.seconds,
            missedAfter = 1.minutes,
            missedAnnouncements = MissedAnnouncementPolicy.SINGLE,
            isWaitingForPlayers = true,
            isStartMessageSent = true,
            isEndMessageSent = false,
            noticeCommands = emptyList(),
            noticeCommandsLocale = Locale.ROOT,
            isRestartedAfterStop = isRestartedAfterStop,
            earlyStart = EarlyStartPolicy.OWN_DURATION,
            earlyStartWindow = 3.hours,
            overlap = OverlapPolicy.REFUSE,
            timeFormat = DateTimeFormatter.ofPattern("HH:mm"),
            dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM HH:mm"),
            gatherings = gatherings,
            invalidIds = emptySet()
        )
    }

    private suspend fun start(moment: Instant, id: GatheringId, duration: Duration? = null): StartGatheringResult {
        clock.current = moment
        return startUseCase.invoke(id, duration)
    }

    private suspend fun tick(moment: Instant) {
        clock.current = moment
        advanceUseCase.invoke().getOrThrow()
    }

    private suspend fun stop(moment: Instant): StopGatheringResult {
        clock.current = moment
        return stopUseCase.invoke()
    }

    @AfterTest
    fun removeLogHandler() {
        logger.removeHandler(logHandler)
    }

    @Test
    fun GIVEN_running_gathering_WHEN_stopped_THEN_stays_stopped_until_next_week(): TestResult {
        return runTest {
            tick(SUNDAY_START)

            val result = stop(SUNDAY_START + 30.minutes)

            assertEquals(StopGatheringResult.Stopped(sunday.id), result)
            assertNull(barDisplay.bar)
            tick(SUNDAY_START + 31.minutes)
            tick(SUNDAY_START + 1.hours)
            assertNull(repository.state.running)
            assertEquals(1, notifier.notices.count { notice -> notice is GatheringNotice.Started })

            tick(SUNDAY_START + 7.days)

            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_nothing_running_WHEN_stopped_THEN_reports_nothing_running(): TestResult {
        return runTest {
            val result = stop(SUNDAY_START)

            assertEquals(StopGatheringResult.NothingRunning, result)
        }
    }

    @Test
    fun GIVEN_early_start_stopped_before_start_WHEN_start_comes_THEN_scheduled_start_does_not_run(): TestResult {
        return runTest {
            assertIs<StartGatheringResult.Started>(start(SUNDAY_START - 1.hours, sunday.id))
            stop(SUNDAY_START - 30.minutes)

            tick(SUNDAY_START)

            assertNull(repository.state.running)
            assertEquals(1, notifier.notices.count { notice -> notice is GatheringNotice.Started })
        }
    }

    @Test
    fun GIVEN_running_sunday_stopped_WHEN_ticked_THEN_party_announcement_is_sent(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))
            tick(SUNDAY_START)
            stop(SUNDAY_START + 30.minutes)

            tick(SUNDAY_START + 50.minutes)

            assertEquals(GatheringNotice.Approaching(party, 10.minutes), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_state_cannot_be_saved_WHEN_stopped_THEN_unavailable_and_failure_is_logged_once(): TestResult {
        return runTest {
            logger.addHandler(logHandler)
            assertIs<StartGatheringResult.Started>(start(SUNDAY_START - 1.hours, sunday.id))
            repository.isSaveFailing = true

            val result = stop(SUNDAY_START - 30.minutes)

            assertEquals(StopGatheringResult.Unavailable, result)
            val record = logHandler.records.single()
            assertEquals(Level.SEVERE, record.level)
            val thrown = assertIs<IllegalStateException>(record.thrown)
            assertEquals("Disk is full", thrown.message)
        }
    }

    @Test
    fun GIVEN_restart_after_stop_WHEN_start_comes_THEN_scheduled_start_runs(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(isRestartedAfterStop = true))
            assertIs<StartGatheringResult.Started>(start(SUNDAY_START - 1.hours, sunday.id))
            stop(SUNDAY_START - 30.minutes)

            tick(SUNDAY_START)

            assertEquals(SUNDAY_START, repository.state.running?.startedAt)
        }
    }

    private companion object {
        val MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
    }
}
