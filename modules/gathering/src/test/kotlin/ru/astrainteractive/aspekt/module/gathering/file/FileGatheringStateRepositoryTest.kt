@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.module.gathering.fake.FakeLogHandler
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import java.io.File
import java.nio.file.Files
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class FileGatheringStateRepositoryTest {
    private val folder = Files.createTempDirectory("gathering_state_test").toFile()
    private val file = File(folder, "gathering_state.json")
    private val json = Json { ignoreUnknownKeys = true }
    private val logHandler = FakeLogHandler()
    private val logger = Logger.getLogger("AspeKt-FileGatheringStateRepository")

    @AfterTest
    fun cleanup() {
        logger.removeHandler(logHandler)
        folder.deleteRecursively()
    }

    @Test
    fun GIVEN_state_saved_WHEN_read_by_new_repository_THEN_same_state_is_restored(): TestResult {
        return runTest {
            val state = GatheringState(
                running = RunningGathering(
                    id = GatheringId("sunday"),
                    startedAt = SUNDAY_START,
                    countedFrom = SUNDAY_START,
                    duration = 2.hours,
                    isDurationOverridden = false,
                    isScheduled = true
                ),
                finished = mapOf(GatheringId("party") to SUNDAY_START + 1.hours),
                announced = mapOf(
                    GatheringId("sunday") to GatheringState.AnnouncedOccurrence(start = SUNDAY_START, before = 1.hours)
                )
            )
            FileGatheringStateRepository(file = file, jsonFormat = json).saveState(state).getOrThrow()

            val restored = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            assertEquals(state, restored.getOrThrow())
        }
    }

    @Test
    fun GIVEN_no_file_WHEN_state_is_read_THEN_state_is_empty(): TestResult {
        return runTest {
            val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            assertEquals(GatheringState(), state.getOrThrow())
        }
    }

    @Test
    fun GIVEN_broken_file_WHEN_state_is_read_THEN_read_fails_and_file_is_kept(): TestResult {
        return runTest {
            val broken = "{ \"running\": "
            file.writeText(broken)

            val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            assertTrue(state.isFailure)
            assertEquals(broken, file.readText())
        }
    }

    private fun writeRunningState(
        duration: String,
        countedFrom: Long = SUNDAY_START.toEpochMilliseconds(),
        isScheduled: Boolean = true
    ) {
        file.writeText(
            """
            {
              "running": {
                "id": "sunday",
                "started_at": ${SUNDAY_START.toEpochMilliseconds()},
                "counted_from": $countedFrom,
                "duration": "$duration",
                "is_duration_overridden": false,
                "is_scheduled": $isScheduled
              },
              "finished": {
                "party": ${PREVIOUS_FINISH.toEpochMilliseconds()}
              },
              "announced": {}
            }
            """.trimIndent()
        )
    }

    @Test
    fun GIVEN_bad_running_duration_WHEN_state_is_read_THEN_running_is_dropped_with_one_severe_log(): TestResult {
        return runTest {
            logger.addHandler(logHandler)
            val expected = GatheringState(finished = mapOf(GatheringId("party") to PREVIOUS_FINISH))
            listOf(
                "0s",
                "-1d",
                "7d"
            ).forEach { duration ->
                logHandler.records.clear()
                writeRunningState(duration = duration)

                val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

                assertEquals(expected, state.getOrThrow())
                val severe = logHandler.records.filter { record -> record.level == Level.SEVERE }
                assertEquals(1, severe.size)
                assertTrue(severe.single().message.contains("sunday"))
            }
        }
    }

    @Test
    fun GIVEN_dropped_running_WHEN_state_is_read_twice_THEN_severe_log_is_written_once(): TestResult {
        return runTest {
            logger.addHandler(logHandler)
            writeRunningState(duration = "0s")
            val repository = FileGatheringStateRepository(file = file, jsonFormat = json)

            repository.loadState()
            repository.loadState()

            assertEquals(1, logHandler.records.count { record -> record.level == Level.SEVERE })
        }
    }

    @Test
    fun GIVEN_running_counted_from_far_future_WHEN_state_is_read_THEN_running_is_dropped(): TestResult {
        return runTest {
            logger.addHandler(logHandler)
            writeRunningState(duration = "2h", countedFrom = Long.MAX_VALUE)

            val expected = GatheringState(finished = mapOf(GatheringId("party") to PREVIOUS_FINISH))

            val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            assertEquals(expected, state.getOrThrow())
            val severe = logHandler.records.filter { record -> record.level == Level.SEVERE }
            assertEquals(1, severe.size)
            assertTrue(severe.single().message.contains("sunday"))
        }
    }

    @Test
    fun GIVEN_early_start_counted_from_scheduled_start_WHEN_state_is_read_THEN_running_is_kept(): TestResult {
        return runTest {
            writeRunningState(
                duration = "2h",
                countedFrom = SUNDAY_START.plus(3.hours).toEpochMilliseconds(),
                isScheduled = false
            )

            val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            val running = RunningGathering(
                id = GatheringId("sunday"),
                startedAt = SUNDAY_START,
                countedFrom = SUNDAY_START + 3.hours,
                duration = 2.hours,
                isDurationOverridden = false,
                isScheduled = false
            )
            val expected = GatheringState(running = running, finished = mapOf(GatheringId("party") to PREVIOUS_FINISH))
            assertEquals(expected, state.getOrThrow())
        }
    }

    @Test
    fun GIVEN_running_with_not_a_duration_WHEN_state_is_read_THEN_read_fails_and_file_is_kept(): TestResult {
        return runTest {
            writeRunningState(duration = "soon")
            val content = file.readText()

            val state = FileGatheringStateRepository(file = file, jsonFormat = json).loadState()

            assertTrue(state.isFailure)
            assertEquals(content, file.readText())
        }
    }

    private companion object {
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
        val PREVIOUS_FINISH: Instant = Instant.parse("2026-12-20T17:00:00Z")
    }
}
