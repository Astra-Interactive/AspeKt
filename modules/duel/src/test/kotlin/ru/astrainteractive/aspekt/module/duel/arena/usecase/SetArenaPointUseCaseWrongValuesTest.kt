@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.arena.usecase

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.arena.model.SetPointResult
import ru.astrainteractive.aspekt.module.duel.file.AtomicTextFile
import ru.astrainteractive.aspekt.module.duel.file.FileDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.file.QueuedTextFile
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.testLocation
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SetArenaPointUseCaseWrongValuesTest {
    private val directory: File = createTempDirectory().toFile()
    private val configurationFile = directory.resolve("duel.yml")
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

    private fun seedConfiguration(configuration: DuelConfiguration) {
        configurationFile.writeText(Yaml.default.encodeToString(configuration))
    }

    @Test
    fun GIVEN_location_with_blank_world_or_nan_WHEN_point_is_set_THEN_not_saved_and_file_is_unchanged(): TestResult {
        return runTest {
            seedConfiguration(testConfiguration())
            val text = configurationFile.readText()
            val useCase = openUseCase(openRepository())
            val wrongLocations = listOf(
                newExit.copy(world = ""),
                newExit.copy(x = Double.NaN)
            )

            wrongLocations.forEach { location ->
                assertEquals(SetPointResult.NotSaved, useCase.invoke(ArenaPointKind.EXIT, location))
            }
            assertEquals(text, configurationFile.readText())
        }
    }

    @Test
    fun GIVEN_min_height_of_twelve_on_eleven_high_arena_WHEN_point_is_set_THEN_saved_as_too_low(): TestResult {
        return runTest {
            seedConfiguration(testConfiguration().copy(bounds = DuelConfiguration.Bounds(minHeight = 12)))
            val repository = openRepository()
            repository.reload()

            val result = openUseCase(repository).invoke(ArenaPointKind.EXIT, newExit)

            assertEquals(SetPointResult.Saved(ArenaResolution.TooLow(12)), result)
        }
    }
}
