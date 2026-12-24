@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.test.TestScope
import kotlinx.serialization.encodeToString
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FileDuelConfigurationRepositoryTest {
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

    private fun reopenRepository(): FileDuelConfigurationRepository {
        return FileDuelConfigurationRepository(
            queuedTextFile = QueuedTextFile(
                atomicTextFile = AtomicTextFile(configurationFile),
                ioScope = queuedScope
            ),
            stringFormat = Yaml.default
        )
    }

    private fun assertUnchangedAfterReload(text: String) {
        configurationFile.writeText(text)

        repository.reload()
        queuedTextFile.awaitWrites()

        assertEquals(text, configurationFile.readText())
    }

    @Test
    fun GIVEN_file_with_only_is_enabled_WHEN_reloaded_and_awaited_THEN_defaults_are_filled_and_flag_is_kept() {
        configurationFile.writeText("is_enabled: true\n")

        repository.reload()
        queuedTextFile.awaitWrites()

        assertTrue(configurationFile.readText().contains("time_limit:"))
        val reopened = reopenRepository()
        reopened.reload()
        assertEquals(DuelConfiguration(isEnabled = true), reopened.find())
    }

    @Test
    fun GIVEN_countdown_above_its_limit_WHEN_reloaded_THEN_configuration_is_missing_and_file_is_unchanged() {
        val text = "countdown:\n  duration_seconds: 61\n"
        configurationFile.writeText(text)

        repository.reload()

        assertNull(repository.find())
        assertEquals(text, configurationFile.readText())
    }

    @Test
    fun GIVEN_text_not_of_configuration_shape_WHEN_reloaded_THEN_configuration_is_missing_and_file_is_unchanged() {
        val text = "- first\n- second\n"
        configurationFile.writeText(text)

        repository.reload()

        assertNull(repository.find())
        assertEquals(text, configurationFile.readText())
    }

    @Test
    fun GIVEN_good_configuration_then_broken_file_WHEN_reloaded_THEN_configuration_is_missing() {
        configurationFile.writeText("is_enabled: true\n")
        repository.reload()
        queuedTextFile.awaitWrites()
        configurationFile.writeText("is_enabled: [\n")

        repository.reload()

        assertNull(repository.find())
    }

    @Test
    fun GIVEN_saved_configuration_WHEN_write_is_pending_THEN_find_and_reload_keep_it_until_awaited() {
        val saved = DuelConfiguration(
            isEnabled = true,
            timeLimit = DuelConfiguration.TimeLimit(durationSeconds = 120)
        )

        repository.save(saved)
        assertEquals(saved, repository.find())
        repository.reload()
        assertEquals(saved, repository.find())
        queuedTextFile.awaitWrites()

        val reopened = reopenRepository()
        reopened.reload()
        assertEquals(saved, reopened.find())
    }

    @Test
    fun GIVEN_files_with_comments_WHEN_reloaded_and_awaited_THEN_files_stay_byte_for_byte_unchanged() {
        assertUnchangedAfterReload("# duel config\n" + Yaml.default.encodeToString(DuelConfiguration()))
        assertUnchangedAfterReload(
            """
            # partial
            is_enabled: true
            countdown:
              duration_seconds: 10
            """.trimIndent()
        )
        assertUnchangedAfterReload("is_enabled: true # note\n")
    }
}
