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
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class StartGatheringUseCaseTest {
    private val sunday = buildSunday()
    private val party = buildParty()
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

    private val logHandler = FakeLogHandler()
    private val logger = Logger.getLogger("AspeKt-StartGatheringUseCase")

    private fun buildGathering(
        id: String,
        name: String,
        schedule: GatheringSchedule?,
        duration: Duration,
        announceBefore: List<Duration>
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
            announceBefore = announceBefore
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
            duration = 2.hours,
            announceBefore = listOf(
                1.days,
                1.hours,
                10.minutes
            )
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
            duration = 1.hours,
            announceBefore = emptyList()
        )
    }

    private fun buildSettings(
        gatherings: List<Gathering> = listOf(sunday),
        overlap: OverlapPolicy = OverlapPolicy.REFUSE,
        earlyStart: EarlyStartPolicy = EarlyStartPolicy.OWN_DURATION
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
            isRestartedAfterStop = false,
            earlyStart = earlyStart,
            earlyStartWindow = 3.hours,
            overlap = overlap,
            timeFormat = DateTimeFormatter.ofPattern("HH:mm"),
            dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM HH:mm"),
            gatherings = gatherings,
            invalidIds = emptySet()
        )
    }

    private suspend fun start(
        moment: Instant,
        id: GatheringId,
        duration: Duration? = null
    ): StartGatheringResult {
        clock.current = moment
        return startUseCase.invoke(id, duration)
    }

    private suspend fun tick(moment: Instant) {
        clock.current = moment
        advanceUseCase.invoke().getOrThrow()
    }

    @AfterTest
    fun removeLogHandler() {
        logger.removeHandler(logHandler)
    }

    @Test
    fun GIVEN_early_start_without_duration_WHEN_started_THEN_counts_scheduled_start(): TestResult {
        return runTest {
            val result = start(SUNDAY_START - 10.minutes, sunday.id)

            val expected = StartGatheringResult.Started(
                name = sunday.name,
                timeLeft = 2.hours,
                countedStart = "20:00",
                replacement = null
            )
            assertEquals(expected, result)
            tick(SUNDAY_START)
            assertEquals(listOf(GatheringNotice.Started(sunday, 2.hours)), notifier.notices)
            tick(SUNDAY_START + 1.hours + 49.minutes)
            assertEquals(listOf(GatheringNotice.Started(sunday, 2.hours)), notifier.notices)
            assertNotNull(repository.state.running)

            tick(SUNDAY_START + 1.hours + 50.minutes + 1.seconds)
            tick(SUNDAY_START + 3.hours)

            assertNull(repository.state.running)
            assertEquals(1, notifier.notices.count { notice -> notice is GatheringNotice.Started })
        }
    }

    @Test
    fun GIVEN_start_outside_early_window_WHEN_started_THEN_scheduled_start_still_runs(): TestResult {
        return runTest {
            val result = start(
                moment = SUNDAY_START - 4.hours,
                id = sunday.id,
                duration = 1.hours
            )

            val expected = StartGatheringResult.Started(
                name = sunday.name,
                timeLeft = 1.hours,
                countedStart = null,
                replacement = null
            )
            assertEquals(expected, result)
            tick(SUNDAY_START)

            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
            assertEquals(SUNDAY_START, repository.state.running?.startedAt)
        }
    }

    @Test
    fun GIVEN_scheduled_end_policy_WHEN_early_start_THEN_runs_until_scheduled_end(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(earlyStart = EarlyStartPolicy.SCHEDULED_END))

            val result = start(SUNDAY_START - 10.minutes, sunday.id)

            val expected = StartGatheringResult.Started(
                name = sunday.name,
                timeLeft = 2.hours + 10.minutes,
                countedStart = "20:00",
                replacement = null
            )
            assertEquals(expected, result)
            assertEquals(SUNDAY_START, repository.state.running?.countedFrom)
            tick(SUNDAY_START + 2.hours)
            assertNull(repository.state.running)
        }
    }

    @Test
    fun GIVEN_party_overlapping_sunday_WHEN_started_for_an_hour_THEN_refused_with_sunday_start(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))
            val before = repository.state

            val result = start(
                moment = SUNDAY_START - 30.minutes,
                id = party.id,
                duration = 1.hours
            )

            assertEquals(StartGatheringResult.Overlapped(name = sunday.name, start = "20:00"), result)
            assertEquals(before, repository.state)
        }
    }

    @Test
    fun GIVEN_party_ending_before_sunday_WHEN_started_for_twenty_minutes_THEN_starts(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))

            val result = start(
                moment = SUNDAY_START - 30.minutes,
                id = party.id,
                duration = 20.minutes
            )

            val started = assertIs<StartGatheringResult.Started>(result)
            assertEquals(20.minutes, started.timeLeft)
        }
    }

    @Test
    fun GIVEN_skip_scheduled_policy_WHEN_overlapping_gathering_runs_THEN_sunday_is_skipped_for_good(): TestResult {
        return runTest {
            val skipping = buildSettings(gatherings = listOf(sunday, party), overlap = OverlapPolicy.SKIP_SCHEDULED)
            settingsKrate.save(skipping)
            val result = start(
                moment = SUNDAY_START - 30.minutes,
                id = party.id,
                duration = 1.hours
            )
            assertIs<StartGatheringResult.Started>(result)

            tick(SUNDAY_START)
            assertEquals(GatheringNotice.Skipped(id = sunday.id, runningId = party.id), notifier.notices.last())

            tick(SUNDAY_START + 31.minutes)

            val sundayStarted = notifier.notices.any { notice ->
                notice is GatheringNotice.Started && notice.gathering.id == sunday.id
            }
            assertFalse(sundayStarted)
        }
    }

    @Test
    fun GIVEN_replace_policy_WHEN_scheduled_gathering_is_due_THEN_manual_one_ends_and_sunday_starts(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party), overlap = OverlapPolicy.REPLACE))
            val result = start(
                moment = SUNDAY_START - 30.minutes,
                id = party.id,
                duration = 1.hours
            )
            val started = assertIs<StartGatheringResult.Started>(result)
            assertEquals(30.minutes, started.timeLeft)
            assertEquals(StartGatheringResult.Replacement(name = sunday.name, start = "20:00"), started.replacement)
            assertEquals(GatheringNotice.Started(party, 30.minutes), notifier.notices.first())

            tick(SUNDAY_START)

            val replaced = GatheringNotice.Ended(
                id = party.id,
                gathering = party,
                isLate = false
            )
            assertTrue(notifier.notices.contains(replaced))
            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
            assertEquals(sunday.id, repository.state.running?.id)
        }
    }

    @Test
    fun GIVEN_gathering_running_WHEN_another_started_THEN_already_running_is_reported(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))
            val first = start(
                moment = SUNDAY_START - 10.minutes,
                id = sunday.id,
                duration = 1.hours
            )
            assertIs<StartGatheringResult.Started>(first)

            val result = start(SUNDAY_START - 5.minutes, party.id)

            assertEquals(StartGatheringResult.AlreadyRunning(sunday.id), result)
        }
    }

    @Test
    fun GIVEN_unknown_id_WHEN_started_THEN_not_found_lists_known_ids(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))

            val missingId = GatheringId("missing")

            val result = start(SUNDAY_START - 10.minutes, missingId)

            val expected = StartGatheringResult.NotFound(id = missingId, knownIds = listOf(sunday.id, party.id))
            assertEquals(expected, result)
        }
    }

    @Test
    fun GIVEN_no_settings_WHEN_started_THEN_unavailable_and_nothing_is_sent(): TestResult {
        return runTest {
            settingsKrate.save(null)

            val result = start(SUNDAY_START - 10.minutes, sunday.id)

            assertEquals(StartGatheringResult.Unavailable, result)
            assertTrue(notifier.notices.isEmpty())
            assertNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_state_cannot_be_saved_WHEN_started_THEN_unavailable_and_failure_is_logged_once(): TestResult {
        return runTest {
            logger.addHandler(logHandler)
            repository.isSaveFailing = true

            val result = start(SUNDAY_START - 10.minutes, sunday.id)

            assertEquals(StartGatheringResult.Unavailable, result)
            assertTrue(notifier.notices.isEmpty())
            assertNull(repository.state.running)
            assertNull(barDisplay.bar)
            val record = logHandler.records.single()
            assertEquals(Level.SEVERE, record.level)
            val thrown = assertIs<IllegalStateException>(record.thrown)
            assertEquals("Disk is full", thrown.message)
        }
    }

    @Test
    fun GIVEN_replace_and_evening_gathering_WHEN_party_started_early_THEN_evening_replaces_it(): TestResult {
        return runTest {
            val evening = buildGathering(
                id = "evening",
                name = "Evening gathering",
                schedule = GatheringSchedule(
                    day = DayOfWeek.SUNDAY,
                    time = LocalTime.of(18, 0),
                    timeZone = MOSCOW
                ),
                duration = 1.hours,
                announceBefore = emptyList()
            )
            settingsKrate.save(buildSettings(gatherings = listOf(evening, party), overlap = OverlapPolicy.REPLACE))

            val result = start(
                moment = SUNDAY_START - 3.hours,
                id = party.id,
                duration = 5.hours
            )

            val expected = StartGatheringResult.Started(
                name = party.name,
                timeLeft = 1.hours,
                countedStart = null,
                replacement = StartGatheringResult.Replacement(name = evening.name, start = "18:00")
            )
            assertEquals(expected, result)

            tick(SUNDAY_START - 2.hours)
            assertEquals(GatheringNotice.Started(evening, 1.hours), notifier.notices.last())

            tick(SUNDAY_START - 1.hours)
            assertNull(repository.state.running)

            tick(SUNDAY_START + 1.hours)
            assertEquals(GatheringNotice.Started(party, 1.hours), notifier.notices.last())
            assertEquals(party.id, repository.state.running?.id)
        }
    }

    @Test
    fun GIVEN_replace_without_replacement_WHEN_party_started_early_THEN_full_duration_counts(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(party), overlap = OverlapPolicy.REPLACE))

            val result = start(
                moment = SUNDAY_START - 3.hours,
                id = party.id,
                duration = 5.hours
            )

            val expected = StartGatheringResult.Started(
                name = party.name,
                timeLeft = 5.hours,
                countedStart = "21:00",
                replacement = null
            )
            assertEquals(expected, result)
        }
    }

    private companion object {
        val MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
    }
}
