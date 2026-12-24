@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.arena.usecase

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.model.SetPointResult
import ru.astrainteractive.aspekt.module.duel.file.AtomicTextFile
import ru.astrainteractive.aspekt.module.duel.file.FileDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.file.QueuedTextFile
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testArenaPoints
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.testLocation
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SetArenaPointUseCaseTest {
    private val directory: File = createTempDirectory().toFile()
    private val configurationFile = directory.resolve("duel.yml")
    private val temporaryFile = directory.resolve("duel.yml.tmp")
    private val newFirstStart = testLocation(
        x = 3.0,
        y = 61.0,
        z = 6.0
    )
    private val otherNewFirstStart = testLocation(
        x = 4.0,
        y = 61.0,
        z = 7.0
    )
    private val newExit = testLocation(
        x = 25.0,
        y = 61.0,
        z = 5.0
    )

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    private fun TestScope.openRepository(): FileDuelConfigurationRepository {
        return FileDuelConfigurationRepository(
            queuedTextFile = QueuedTextFile(
                atomicTextFile = AtomicTextFile(configurationFile),
                ioScope = backgroundScope
            ),
            stringFormat = Yaml.default
        )
    }

    private fun TestScope.openUseCase(repository: FileDuelConfigurationRepository): SetArenaPointUseCase {
        return SetArenaPointUseCase(
            duelConfigurationRepository = repository,
            ioDispatcher = StandardTestDispatcher(testScheduler)
        )
    }

    private fun seedWorkingArena() {
        configurationFile.writeText(Yaml.default.encodeToString(testConfiguration()))
    }

    private fun blockWrites() {
        assertTrue(temporaryFile.mkdir())
    }

    private fun unblockWrites() {
        assertTrue(temporaryFile.delete())
    }

    private fun TestScope.freshConfiguration(): DuelConfiguration? {
        return openRepository().apply { reload() }.find()
    }

    @Test
    fun GIVEN_write_fails_WHEN_point_is_set_THEN_not_saved_and_old_points_are_kept(): TestResult {
        return runTest {
            seedWorkingArena()
            val repository = openRepository()
            repository.reload()
            blockWrites()

            val result = openUseCase(repository).invoke(ArenaPointKind.EXIT, newExit)

            assertEquals(SetPointResult.NotSaved, result)
            assertEquals(testConfiguration(), repository.find())
            repository.reload()
            assertEquals(testConfiguration(), repository.find())
            assertEquals(testConfiguration(), freshConfiguration())
        }
    }

    @Test
    fun GIVEN_two_points_launched_at_once_WHEN_both_set_THEN_both_saved_and_in_file(): TestResult {
        return runTest {
            seedWorkingArena()
            val repository = openRepository()
            repository.reload()
            val useCase = openUseCase(repository)

            val first = async { useCase.invoke(ArenaPointKind.FIRST_START, newFirstStart) }
            val second = async { useCase.invoke(ArenaPointKind.EXIT, newExit) }

            assertIs<SetPointResult.Saved>(first.await())
            assertIs<SetPointResult.Saved>(second.await())
            val expected = testArenaPoints().copy(firstStart = newFirstStart, exit = newExit)
            assertEquals(expected, freshConfiguration()?.arena)
        }
    }

    @Test
    fun GIVEN_first_point_failed_and_obstacle_removed_WHEN_second_set_THEN_only_second_is_saved(): TestResult {
        return runTest {
            seedWorkingArena()
            val repository = openRepository()
            repository.reload()
            blockWrites()
            val useCase = openUseCase(repository)
            assertEquals(SetPointResult.NotSaved, useCase.invoke(ArenaPointKind.FIRST_START, otherNewFirstStart))
            unblockWrites()

            val result = useCase.invoke(ArenaPointKind.EXIT, newExit)

            assertIs<SetPointResult.Saved>(result)
            val expected = testConfiguration().copy(arena = testArenaPoints().copy(exit = newExit))
            assertEquals(expected, repository.find())
            assertEquals(expected, freshConfiguration())
        }
    }

    @Test
    fun GIVEN_write_succeeds_WHEN_point_is_set_THEN_saved_and_point_is_in_file_when_call_returns(): TestResult {
        return runTest {
            seedWorkingArena()
            val repository = openRepository()
            repository.reload()

            val result = openUseCase(repository).invoke(ArenaPointKind.EXIT, newExit)

            assertIs<SetPointResult.Saved>(result)
            val stored = Yaml.default.decodeFromString<DuelConfiguration>(configurationFile.readText())
            assertEquals(testArenaPoints().copy(exit = newExit), stored.arena)
        }
    }
}
