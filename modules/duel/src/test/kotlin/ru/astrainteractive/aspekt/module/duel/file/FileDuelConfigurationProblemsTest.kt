@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.test.TestScope
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FileDuelConfigurationProblemsTest {
    private val directory: File = createTempDirectory().toFile()
    private val configurationFile = directory.resolve("duel.yml")
    private val queuedScope = TestScope()
    private val queuedTextFile = QueuedTextFile(
        atomicTextFile = AtomicTextFile(configurationFile),
        ioScope = queuedScope
    )
    private val repository = FileDuelConfigurationRepository(
        queuedTextFile = queuedTextFile,
        stringFormat = Yaml.default
    )

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    @Test
    fun GIVEN_wrong_values_in_duel_yml_WHEN_reloaded_and_awaited_THEN_configuration_is_missing_and_file_is_unchanged() {
        WRONG_TEXTS.forEach { text ->
            configurationFile.writeText(text)

            repository.reload()
            queuedTextFile.awaitWrites()

            assertNull(repository.find(), text)
            assertEquals(text, configurationFile.readText())
        }
    }

    @Test
    fun GIVEN_wrong_file_then_corrected_file_WHEN_reloaded_THEN_configuration_is_opened_again() {
        configurationFile.writeText(WRONG_TEXTS.first())
        repository.reload()
        assertNull(repository.find())

        configurationFile.writeText(CORRECTED_TIME_LIMIT_TEXT)
        repository.reload()
        queuedTextFile.awaitWrites()

        assertEquals(CORRECTED_DURATION_SECONDS, repository.find()?.timeLimit?.durationSeconds)
    }

    @Test
    fun GIVEN_file_without_bounds_min_height_WHEN_reloaded_THEN_min_height_is_three() {
        configurationFile.writeText("bounds:\n  behaviour: DEFEAT\n")

        repository.reload()
        queuedTextFile.awaitWrites()

        assertNotNull(repository.find())
        assertEquals(DEFAULT_MIN_HEIGHT, repository.find()?.bounds?.minHeight)
    }

    private companion object {
        const val CORRECTED_TIME_LIMIT_TEXT = "time_limit:\n  duration_seconds: 60\n"
        const val CORRECTED_DURATION_SECONDS = 60
        const val DEFAULT_MIN_HEIGHT = 3
        val WRONG_TEXTS = listOf(
            "time_limit:\n  duration_seconds: 0\n",
            "bounds:\n  min_height: 1\n",
            """
                commands:
                  allowed:
                    - /
            """.trimIndent(),
            arenaPointText(
                world = "world",
                x = ".nan",
                y = "60.0"
            ),
            arenaPointText(
                world = "world",
                x = "0.0",
                y = ".inf"
            ),
            arenaPointText(
                world = "''",
                x = "0.0",
                y = "60.0"
            )
        )

        fun arenaPointText(world: String, x: String, y: String): String {
            return """
                arena:
                  pos1:
                    world: $world
                    x: $x
                    y: $y
                    z: 0.0
                    yaw: 0.0
                    pitch: 0.0
            """.trimIndent()
        }
    }
}
