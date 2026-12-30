@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.module.gathering.fake.FakeClock
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.fake.FakeGatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.EarlyStartPolicy
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.aspekt.module.gathering.model.GatheringCatalog
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringIdError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.MissedAnnouncementPolicy
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class AdvanceGatheringUseCaseTest {
    private val sunday = buildSunday()
    private val party = buildParty()
    private val announcedParty = buildParty(announceBefore = listOf(30.minutes, 10.minutes))
    private val clock = FakeClock(SUNDAY_START - 2.days)
    private val repository = FakeGatheringStateRepository()
    private val notifier = FakeGatheringNotifier()
    private val barDisplay = FakeGatheringBarDisplay()
    private val settingsKrate = DefaultMutableKrate<GatheringSettings?>(
        factory = { buildSettings() },
        loader = { null }
    ).asCachedMutableKrate()
    private val useCase = buildUseCase()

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

    private fun buildSunday(duration: Duration = 2.hours, time: LocalTime = LocalTime.of(20, 0)): Gathering {
        return buildGathering(
            id = "sunday",
            name = "Sunday gathering",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = time,
                timeZone = MOSCOW
            ),
            duration = duration,
            announceBefore = listOf(
                1.days,
                1.hours,
                10.minutes
            )
        )
    }

    private fun buildParty(announceBefore: List<Duration> = emptyList()): Gathering {
        return buildGathering(
            id = "party",
            name = "Party",
            schedule = GatheringSchedule(
                day = DayOfWeek.SUNDAY,
                time = LocalTime.of(21, 0),
                timeZone = MOSCOW
            ),
            duration = 1.hours,
            announceBefore = announceBefore
        )
    }

    private fun buildSettings(
        gatherings: List<Gathering> = listOf(sunday),
        invalidIds: Set<GatheringId> = emptySet(),
        missedAnnouncements: MissedAnnouncementPolicy = MissedAnnouncementPolicy.SINGLE,
        overlap: OverlapPolicy = OverlapPolicy.REFUSE,
        isRestartedAfterStop: Boolean = false
    ): GatheringSettings {
        return GatheringSettings(
            tickInterval = 1.seconds,
            missedAfter = 1.minutes,
            missedAnnouncements = missedAnnouncements,
            isWaitingForPlayers = true,
            isStartMessageSent = true,
            isEndMessageSent = false,
            noticeCommands = emptyList(),
            noticeCommandsLocale = Locale.ROOT,
            isRestartedAfterStop = isRestartedAfterStop,
            earlyStart = EarlyStartPolicy.OWN_DURATION,
            earlyStartWindow = 3.hours,
            overlap = overlap,
            timeFormat = "HH:mm",
            dateTimeFormat = "dd.MM HH:mm",
            catalog = GatheringCatalog(
                gatherings = gatherings,
                errorById = invalidIds.associateWith { id -> GatheringIdError(id.value) }
            )
        )
    }

    private fun buildUseCase(): AdvanceGatheringUseCase {
        return AdvanceGatheringUseCase(
            settingsKrate = settingsKrate,
            stateRepository = repository,
            notifier = notifier,
            barDisplay = barDisplay,
            clock = clock,
            mutex = Mutex()
        )
    }

    private suspend fun AdvanceGatheringUseCase.tickAt(moment: Instant): Result<Unit> {
        clock.current = moment
        return invoke()
    }

    @Test
    fun GIVEN_sunday_scheduled_WHEN_ticks_approach_start_THEN_one_notice_per_announcement(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START - 1.days - 1.seconds)
            assertEquals(emptyList<GatheringNotice>(), notifier.notices)

            useCase.tickAt(SUNDAY_START - 1.days)
            assertEquals(listOf(GatheringNotice.Approaching(sunday, 1.days)), notifier.notices)

            useCase.tickAt(SUNDAY_START - 23.hours)
            useCase.tickAt(SUNDAY_START - 2.hours)
            assertEquals(1, notifier.notices.size)

            useCase.tickAt(SUNDAY_START - 1.hours)
            useCase.tickAt(SUNDAY_START - 10.minutes)
            assertEquals(
                listOf(
                    GatheringNotice.Approaching(sunday, 1.days),
                    GatheringNotice.Approaching(sunday, 1.hours),
                    GatheringNotice.Approaching(sunday, 10.minutes)
                ),
                notifier.notices
            )
        }
    }

    @Test
    fun GIVEN_hour_announcement_sent_WHEN_new_use_case_ticks_before_start_THEN_no_repeat(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START - 1.hours)

            buildUseCase().tickAt(SUNDAY_START - 59.minutes)

            assertEquals(listOf(GatheringNotice.Approaching(sunday, 1.hours)), notifier.notices)
        }
    }

    @Test
    fun GIVEN_first_tick_thirty_minutes_before_WHEN_ticked_THEN_single_late_notice_is_sent(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START - 30.minutes)
            assertEquals(listOf(GatheringNotice.Approaching(sunday, 30.minutes)), notifier.notices)

            useCase.tickAt(SUNDAY_START - 10.minutes)
            assertEquals(
                listOf(
                    GatheringNotice.Approaching(sunday, 30.minutes),
                    GatheringNotice.Approaching(sunday, 10.minutes)
                ),
                notifier.notices
            )
        }
    }

    @Test
    fun GIVEN_skipped_missed_announcements_WHEN_first_tick_is_late_THEN_late_notice_is_silent(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(missedAnnouncements = MissedAnnouncementPolicy.SKIP))

            useCase.tickAt(SUNDAY_START - 30.minutes)
            assertEquals(emptyList<GatheringNotice>(), notifier.notices)

            useCase.tickAt(SUNDAY_START - 10.minutes)
            assertEquals(listOf(GatheringNotice.Approaching(sunday, 10.minutes)), notifier.notices)
        }
    }

    @Test
    fun GIVEN_no_recipients_WHEN_late_tick_THEN_announcement_waits_for_recipients(): TestResult {
        return runTest {
            notifier.hasAnyRecipient = false
            useCase.tickAt(SUNDAY_START - 30.minutes)
            assertTrue(notifier.notices.isEmpty())

            notifier.hasAnyRecipient = true
            useCase.tickAt(SUNDAY_START - 25.minutes)

            assertEquals(listOf(GatheringNotice.Approaching(sunday, 25.minutes)), notifier.notices)
        }
    }

    @Test
    fun GIVEN_start_time_WHEN_ticked_THEN_gathering_starts_and_bar_is_shown(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)

            assertEquals(listOf(GatheringNotice.Started(sunday, 2.hours)), notifier.notices)
            assertEquals(SUNDAY_START, repository.state.running?.countedFrom)
            assertNotNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_its_end_is_reached_THEN_ends_and_bar_is_hidden(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)

            useCase.tickAt(SUNDAY_START + 2.hours)

            assertNull(repository.state.running)
            assertNull(barDisplay.bar)
            val ended = GatheringNotice.Ended(
                id = sunday.id,
                gathering = sunday,
                isLate = false
            )
            assertEquals(ended, notifier.notices.last())
            useCase.tickAt(SUNDAY_START + 2.hours + 1.seconds)
            assertNull(repository.state.running)
            assertEquals(2, notifier.notices.size)
        }
    }

    @Test
    fun GIVEN_first_tick_in_the_middle_WHEN_ticked_THEN_starts_with_remaining_time(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START + 30.minutes)

            assertEquals(listOf(GatheringNotice.Started(sunday, 90.minutes)), notifier.notices)
            assertEquals(SUNDAY_START, repository.state.running?.startedAt)
        }
    }

    @Test
    fun GIVEN_first_tick_after_the_end_WHEN_ticked_THEN_nothing_starts(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START + 2.hours)

            assertTrue(notifier.notices.isEmpty())
            assertNull(repository.state.running)
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_new_use_case_ticks_THEN_keeps_running_without_second_start(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)

            buildUseCase().tickAt(SUNDAY_START + 1.hours)

            assertEquals(listOf(GatheringNotice.Started(sunday, 2.hours)), notifier.notices)
            assertNotNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_duration_is_shortened_to_one_hour_THEN_ends_at_the_new_end(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)
            settingsKrate.save(buildSettings(gatherings = listOf(buildSunday(duration = 1.hours))))

            useCase.tickAt(SUNDAY_START + 30.minutes)
            assertEquals(1.hours, repository.state.running?.duration)

            useCase.tickAt(SUNDAY_START + 1.hours)
            assertNull(repository.state.running)
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_duration_is_shortened_below_elapsed_time_THEN_ends_at_once(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)
            settingsKrate.save(buildSettings(gatherings = listOf(buildSunday(duration = 20.minutes))))

            useCase.tickAt(SUNDAY_START + 30.minutes)

            assertNull(repository.state.running)
            assertTrue(notifier.notices.last() is GatheringNotice.Ended)
        }
    }

    @Test
    fun GIVEN_overridden_duration_WHEN_settings_change_THEN_duration_is_kept(): TestResult {
        return runTest {
            repository.state = GatheringState(
                running = RunningGathering(
                    id = sunday.id,
                    startedAt = SUNDAY_START,
                    countedFrom = SUNDAY_START,
                    duration = 3.hours,
                    isDurationOverridden = true,
                    isScheduled = false
                )
            )
            settingsKrate.save(buildSettings(gatherings = listOf(buildSunday(duration = 1.hours))))

            useCase.tickAt(SUNDAY_START + 90.minutes)

            assertEquals(3.hours, repository.state.running?.duration)
            assertNotNull(repository.state.running)
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_removed_from_settings_THEN_ends_without_gathering(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)
            settingsKrate.save(buildSettings(gatherings = emptyList()))

            useCase.tickAt(SUNDAY_START + 30.minutes)

            val ended = GatheringNotice.Ended(
                id = sunday.id,
                gathering = null,
                isLate = false
            )
            assertEquals(ended, notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_running_gathering_WHEN_marked_invalid_THEN_keeps_running_without_bar(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)
            settingsKrate.save(buildSettings(gatherings = emptyList(), invalidIds = setOf(sunday.id)))

            useCase.tickAt(SUNDAY_START + 30.minutes)

            assertNotNull(repository.state.running)
            assertNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_no_settings_WHEN_ticked_THEN_state_is_kept_and_bar_is_hidden(): TestResult {
        return runTest {
            useCase.tickAt(SUNDAY_START)
            val stateBefore = repository.state
            settingsKrate.save(null)

            useCase.tickAt(SUNDAY_START + 30.minutes)

            assertEquals(stateBefore, repository.state)
            assertEquals(1, notifier.notices.size)
            assertNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_state_cannot_be_saved_WHEN_gathering_is_due_THEN_no_notice_is_sent(): TestResult {
        return runTest {
            repository.isSaveFailing = true

            val result = useCase.tickAt(SUNDAY_START)

            assertTrue(result.isFailure)
            assertTrue(notifier.notices.isEmpty())
            assertNull(repository.state.running)
            assertNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_overlapping_gatherings_WHEN_ticked_THEN_later_one_is_skipped_and_marked_finished(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))

            useCase.tickAt(SUNDAY_START)
            useCase.tickAt(SUNDAY_START + 1.hours)

            assertEquals(
                listOf(
                    GatheringNotice.Started(sunday, 2.hours),
                    GatheringNotice.Skipped(id = party.id, runningId = sunday.id)
                ),
                notifier.notices
            )
            assertEquals(SUNDAY_START + 1.hours, repository.state.finished[party.id])
            assertEquals(sunday.id, repository.state.running?.id)
        }
    }

    @Test
    fun GIVEN_overlapped_gathering_skipped_WHEN_running_one_ends_THEN_skipped_one_does_not_start(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, party)))
            useCase.tickAt(SUNDAY_START)
            useCase.tickAt(SUNDAY_START + 1.hours)

            useCase.tickAt(SUNDAY_START + 2.hours)

            assertNull(repository.state.running)
            val partyStarted = notifier.notices.any { notice ->
                notice is GatheringNotice.Started && notice.gathering.id == party.id
            }
            assertFalse(partyStarted)
        }
    }

    @Test
    fun GIVEN_party_overlapped_by_sunday_with_announcements_WHEN_ticked_THEN_only_skip_is_sent(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, announcedParty)))

            useCase.tickAt(SUNDAY_START)
            useCase.tickAt(SUNDAY_START + 30.minutes)
            useCase.tickAt(SUNDAY_START + 50.minutes)
            useCase.tickAt(SUNDAY_START + 1.hours)

            assertEquals(
                listOf(
                    GatheringNotice.Started(sunday, 2.hours),
                    GatheringNotice.Skipped(id = announcedParty.id, runningId = sunday.id)
                ),
                notifier.notices
            )
        }
    }

    @Test
    fun GIVEN_party_overlapped_WHEN_sunday_ends_early_THEN_held_announcement_uses_real_time_left(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, announcedParty)))
            useCase.tickAt(SUNDAY_START)
            useCase.tickAt(SUNDAY_START + 30.minutes)
            assertEquals(listOf(GatheringNotice.Started(sunday, 2.hours)), notifier.notices)
            val shortSunday = buildSunday(duration = 40.minutes)
            settingsKrate.save(buildSettings(gatherings = listOf(shortSunday, announcedParty)))

            useCase.tickAt(SUNDAY_START + 40.minutes)
            val ended = GatheringNotice.Ended(
                id = sunday.id,
                gathering = shortSunday,
                isLate = false
            )
            assertEquals(
                listOf(
                    GatheringNotice.Started(sunday, 2.hours),
                    ended,
                    GatheringNotice.Approaching(announcedParty, 20.minutes)
                ),
                notifier.notices
            )

            useCase.tickAt(SUNDAY_START + 50.minutes)
            assertEquals(GatheringNotice.Approaching(announcedParty, 10.minutes), notifier.notices.last())

            useCase.tickAt(SUNDAY_START + 1.hours)
            assertEquals(GatheringNotice.Started(announcedParty, 1.hours), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_replace_policy_and_manual_sunday_WHEN_ticked_THEN_party_announcement_is_sent(): TestResult {
        return runTest {
            val partyAt10 = buildParty(announceBefore = listOf(10.minutes))
            settingsKrate.save(buildSettings(gatherings = listOf(sunday, partyAt10), overlap = OverlapPolicy.REPLACE))
            repository.state = GatheringState(
                running = RunningGathering(
                    id = sunday.id,
                    startedAt = SUNDAY_START,
                    countedFrom = SUNDAY_START,
                    duration = 2.hours,
                    isDurationOverridden = true,
                    isScheduled = false
                ),
                finished = mapOf(sunday.id to SUNDAY_START)
            )

            useCase.tickAt(SUNDAY_START + 50.minutes)

            assertEquals(listOf(GatheringNotice.Approaching(partyAt10, 10.minutes)), notifier.notices)
        }
    }

    @Test
    fun GIVEN_finished_mark_after_next_start_WHEN_ticked_THEN_mark_is_ignored_once_and_sunday_starts(): TestResult {
        return runTest {
            repository.state = GatheringState(finished = mapOf(sunday.id to SUNDAY_START + 14.days))

            useCase.tickAt(SUNDAY_START - 1.hours)
            assertEquals(
                listOf(
                    GatheringNotice.FinishedStartIgnored(id = sunday.id, finishedStart = SUNDAY_START + 14.days),
                    GatheringNotice.Approaching(sunday, 1.hours)
                ),
                notifier.notices
            )

            useCase.tickAt(SUNDAY_START - 59.minutes)
            assertEquals(1, notifier.notices.count { notice -> notice is GatheringNotice.FinishedStartIgnored })

            useCase.tickAt(SUNDAY_START)
            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_start_already_marked_finished_WHEN_ticked_before_and_at_start_THEN_nothing_happens(): TestResult {
        return runTest {
            repository.state = GatheringState(finished = mapOf(sunday.id to SUNDAY_START))

            useCase.tickAt(SUNDAY_START - 10.minutes)
            useCase.tickAt(SUNDAY_START)

            assertTrue(notifier.notices.isEmpty())
            assertNull(repository.state.running)
        }
    }

    private fun buildScheduledSunday(startedAt: Instant): RunningGathering {
        return RunningGathering(
            id = sunday.id,
            startedAt = startedAt,
            countedFrom = startedAt,
            duration = 2.hours,
            isDurationOverridden = false,
            isScheduled = true
        )
    }

    private fun buildImpossibleRunningState(): GatheringState {
        return GatheringState(
            running = buildScheduledSunday(startedAt = SUNDAY_START + 28.days),
            finished = mapOf(sunday.id to SUNDAY_START + 28.days)
        )
    }

    @Test
    fun GIVEN_finish_mark_28_days_ahead_WHEN_ticked_THEN_ignored_once_and_sunday_starts(): TestResult {
        return runTest {
            repository.state = GatheringState(finished = mapOf(sunday.id to SUNDAY_START + 28.days))

            useCase.tickAt(SUNDAY_START - 1.hours)
            assertEquals(
                listOf(
                    GatheringNotice.FinishedStartIgnored(id = sunday.id, finishedStart = SUNDAY_START + 28.days),
                    GatheringNotice.Approaching(sunday, 1.hours)
                ),
                notifier.notices
            )

            useCase.tickAt(SUNDAY_START - 59.minutes)
            assertEquals(1, notifier.notices.count { notice -> notice is GatheringNotice.FinishedStartIgnored })

            useCase.tickAt(SUNDAY_START)
            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_sunday_moved_earlier_WHEN_ticked_before_new_start_THEN_nothing_is_sent(): TestResult {
        return runTest {
            settingsKrate.save(buildSettings(gatherings = listOf(buildSunday(time = LocalTime.of(19, 0)))))
            repository.state = GatheringState(finished = mapOf(sunday.id to SUNDAY_START))

            useCase.tickAt(SUNDAY_START - 90.minutes)
            useCase.tickAt(SUNDAY_START - 1.hours)

            assertTrue(notifier.notices.isEmpty())
            assertNull(repository.state.running)
            assertEquals(SUNDAY_START, repository.state.finished[sunday.id])
        }
    }

    @Test
    fun GIVEN_impossible_running_WHEN_ticked_at_start_THEN_it_ends_and_sunday_starts(): TestResult {
        return runTest {
            repository.state = buildImpossibleRunningState()

            useCase.tickAt(SUNDAY_START)

            assertEquals(
                listOf(
                    GatheringNotice.FinishedStartIgnored(id = sunday.id, finishedStart = SUNDAY_START + 28.days),
                    GatheringNotice.ImpossibleRunningEnded(id = sunday.id, startedAt = SUNDAY_START + 28.days),
                    GatheringNotice.Started(sunday, 2.hours)
                ),
                notifier.notices
            )
            assertEquals(SUNDAY_START, repository.state.running?.startedAt)
            assertNotNull(barDisplay.bar)

            useCase.tickAt(SUNDAY_START + 1.seconds)
            assertEquals(3, notifier.notices.size)
        }
    }

    @Test
    fun GIVEN_impossible_running_and_bar_shown_WHEN_ticked_THEN_running_ends_and_bar_hides(): TestResult {
        return runTest {
            repository.state = GatheringState(running = buildScheduledSunday(startedAt = SUNDAY_START - 1.hours))
            useCase.tickAt(SUNDAY_START - 1.hours)
            assertNotNull(barDisplay.bar)

            repository.state = buildImpossibleRunningState()
            useCase.tickAt(SUNDAY_START - 2.hours)

            assertEquals(
                listOf(GatheringNotice.ImpossibleRunningEnded(id = sunday.id, startedAt = SUNDAY_START + 28.days)),
                notifier.notices.filterIsInstance<GatheringNotice.ImpossibleRunningEnded>()
            )
            assertTrue(notifier.notices.none { notice -> notice is GatheringNotice.Ended })
            assertNull(repository.state.running)
            assertNull(barDisplay.bar)
        }
    }

    @Test
    fun GIVEN_running_three_days_ahead_WHEN_ticked_THEN_ends_and_sunday_starts_at_its_start(): TestResult {
        return runTest {
            repository.state = GatheringState(
                running = buildScheduledSunday(startedAt = SUNDAY_START),
                finished = mapOf(sunday.id to SUNDAY_START)
            )

            useCase.tickAt(SUNDAY_START - 3.days)

            assertEquals(
                listOf(GatheringNotice.ImpossibleRunningEnded(id = sunday.id, startedAt = SUNDAY_START)),
                notifier.notices
            )
            assertNull(repository.state.running)

            useCase.tickAt(SUNDAY_START)
            assertEquals(GatheringNotice.Started(sunday, 2.hours), notifier.notices.last())
        }
    }

    @Test
    fun GIVEN_running_one_minute_ahead_WHEN_ticked_THEN_still_running_without_notices(): TestResult {
        return runTest {
            repository.state = GatheringState(
                running = buildScheduledSunday(startedAt = SUNDAY_START),
                finished = mapOf(sunday.id to SUNDAY_START)
            )

            useCase.tickAt(SUNDAY_START - 1.minutes)

            assertTrue(notifier.notices.isEmpty())
            assertNotNull(repository.state.running)
        }
    }

    private companion object {
        val MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
    }
}
