@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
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

class FileWinRepositoryTest {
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
    fun GIVEN_no_wins_file_WHEN_reloaded_THEN_repository_is_ready_with_no_wins() {
        repository.reload()

        assertTrue(repository.isReady())
        assertEquals(0, repository.findWins(FIRST_PLAYER_ID))
    }

    @Test
    fun GIVEN_win_added_twice_WHEN_awaited_THEN_new_repository_reads_two_wins_and_no_temporary_file_is_left() {
        repository.reload()
        assertTrue(repository.addWin(FIRST_PLAYER_ID).isSuccess)
        assertTrue(repository.addWin(FIRST_PLAYER_ID).isSuccess)

        queuedTextFile.awaitWrites()
        val reloaded = reopenRepository()
        reloaded.reload()

        assertEquals(2, reloaded.findWins(FIRST_PLAYER_ID))
        assertEquals(0, reloaded.findWins(SECOND_PLAYER_ID))
        assertFalse(directory.resolve("duel_wins.yml.tmp").exists())
    }

    @Test
    fun GIVEN_unreadable_wins_file_WHEN_reloaded_THEN_repository_is_not_ready_and_file_is_kept() {
        val text = "wins:\n  not-a-uuid: 1\n"
        winsFile.writeText(text)

        repository.reload()

        assertFalse(repository.isReady())
        assertNull(repository.findWins(FIRST_PLAYER_ID))
        assertTrue(repository.addWin(FIRST_PLAYER_ID).isFailure)
        assertEquals(text, winsFile.readText())
    }

    @Test
    fun GIVEN_win_added_WHEN_write_has_not_run_THEN_count_grows_at_once_and_file_is_not_written() {
        repository.reload()

        assertTrue(repository.addWin(FIRST_PLAYER_ID).isSuccess)

        assertEquals(1, repository.findWins(FIRST_PLAYER_ID))
        assertFalse(winsFile.exists())
    }

    @Test
    fun GIVEN_pending_wins_WHEN_reloaded_THEN_pending_count_is_kept() {
        repository.reload()
        assertTrue(repository.addWin(FIRST_PLAYER_ID).isSuccess)
        assertTrue(repository.addWin(FIRST_PLAYER_ID).isSuccess)

        repository.reload()

        assertEquals(2, repository.findWins(FIRST_PLAYER_ID))
    }

    @Test
    fun GIVEN_quick_wins_on_multithreaded_scope_WHEN_awaited_THEN_file_holds_last_count() {
        val scope = CoroutineScope(Dispatchers.Default)
        repeat(ITERATIONS) { iteration ->
            val file = directory.resolve("wins-$iteration.yml")
            val writer = QueuedTextFile(atomicTextFile = AtomicTextFile(file), ioScope = scope)
            val wins = FileWinRepository(queuedTextFile = writer, stringFormat = Yaml.default)
            wins.reload()
            repeat(QUICK_WINS) { attempt ->
                assertTrue(wins.addWin(FIRST_PLAYER_ID).isSuccess, "win $attempt")
            }

            writer.awaitWrites()
            val reloaded = FileWinRepository(
                queuedTextFile = QueuedTextFile(atomicTextFile = AtomicTextFile(file), ioScope = scope),
                stringFormat = Yaml.default
            )
            reloaded.reload()
            assertEquals(QUICK_WINS, reloaded.findWins(FIRST_PLAYER_ID))
        }
        scope.cancel()
    }

    @Test
    fun GIVEN_parent_path_is_a_regular_file_WHEN_win_is_written_THEN_count_stays_and_await_returns() {
        val blocker = directory.resolve("blocked")
        blocker.writeText("not a folder")
        val blockedQueue = QueuedTextFile(
            atomicTextFile = AtomicTextFile(blocker.resolve("duel_wins.yml")),
            ioScope = queuedScope
        )
        val blockedWins = FileWinRepository(queuedTextFile = blockedQueue, stringFormat = Yaml.default)
        blockedWins.reload()

        assertTrue(blockedWins.addWin(FIRST_PLAYER_ID).isSuccess)
        blockedQueue.awaitWrites()

        assertEquals(1, blockedWins.findWins(FIRST_PLAYER_ID))
    }

    private companion object {
        const val ITERATIONS = 20
        const val QUICK_WINS = 5
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
    }
}
