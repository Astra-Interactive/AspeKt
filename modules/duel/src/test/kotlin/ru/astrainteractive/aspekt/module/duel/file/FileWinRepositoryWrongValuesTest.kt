@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.test.TestScope
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.io.File
import java.util.UUID
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FileWinRepositoryWrongValuesTest {
    private val directory: File = createTempDirectory().toFile()
    private val winsFile = directory.resolve("duel_wins.yml")
    private val queuedScope = TestScope()
    private val queuedTextFile = QueuedTextFile(
        atomicTextFile = AtomicTextFile(winsFile),
        ioScope = queuedScope
    )
    private val repository = FileWinRepository(
        queuedTextFile = queuedTextFile,
        stringFormat = Yaml.default
    )

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    private fun reopenRepository(): FileWinRepository {
        return FileWinRepository(
            queuedTextFile = QueuedTextFile(
                atomicTextFile = AtomicTextFile(winsFile),
                ioScope = queuedScope
            ),
            stringFormat = Yaml.default
        )
    }

    @Test
    fun GIVEN_wrong_values_in_wins_file_WHEN_reloaded_THEN_repository_is_not_ready_and_file_is_unchanged() {
        WRONG_TEXTS.forEach { text ->
            winsFile.writeText(text)

            repository.reload()
            queuedTextFile.awaitWrites()

            assertFalse(repository.isReady(), text)
            assertNull(repository.findWins(PLAYER_ID))
            assertTrue(repository.addWin(PLAYER_ID).isFailure)
            assertEquals(text, winsFile.readText())
        }
    }

    @Test
    fun GIVEN_count_at_max_int_WHEN_win_is_added_and_reopened_THEN_count_stays_at_max_int_and_repository_is_ready() {
        winsFile.writeText("wins:\n  $PLAYER_KEY: ${Int.MAX_VALUE}\n")
        repository.reload()

        assertTrue(repository.addWin(PLAYER_ID).isSuccess)
        assertEquals(Int.MAX_VALUE, repository.findWins(PLAYER_ID))
        queuedTextFile.awaitWrites()

        val reopened = reopenRepository()
        reopened.reload()
        assertTrue(reopened.isReady())
        assertEquals(Int.MAX_VALUE, reopened.findWins(PLAYER_ID))
    }

    private companion object {
        const val PLAYER_KEY = "550e8400-e29b-41d4-a716-446655440001"
        val PLAYER_ID = PlayerId(UUID.fromString(PLAYER_KEY))
        val WRONG_TEXTS = listOf(
            "wins:\n  $PLAYER_KEY: -1\n",
            "wins:\n  not-a-uuid: 1\n",
            "wins:\n  ${PLAYER_KEY.uppercase()}: 1\n",
            "wins:\n  $PLAYER_KEY: many\n"
        )
    }
}
