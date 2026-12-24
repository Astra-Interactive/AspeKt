@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import java.io.File
import java.nio.file.Files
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

    @AfterTest
    fun cleanup() {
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

    private companion object {
        val SUNDAY_START: Instant = Instant.parse("2026-12-27T17:00:00Z")
    }
}
