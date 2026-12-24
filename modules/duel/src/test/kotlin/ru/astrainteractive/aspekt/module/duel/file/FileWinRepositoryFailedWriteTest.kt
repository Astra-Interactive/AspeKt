@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FileWinRepositoryFailedWriteTest {
    private val directory: File = createTempDirectory().toFile()
    private val winsFile = directory.resolve("duel_wins.yml")
    private val temporaryFile = directory.resolve("duel_wins.yml.tmp")
    private val ioScope = CoroutineScope(Dispatchers.Unconfined)

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    private fun reopenRepository(): FileWinRepository {
        return FileWinRepository(
            queuedTextFile = QueuedTextFile(
                atomicTextFile = AtomicTextFile(winsFile),
                ioScope = ioScope,
                shouldKeepFailedText = true
            ),
            stringFormat = Yaml.default
        )
    }

    private fun seedOneWin() {
        val seedQueue = QueuedTextFile(atomicTextFile = AtomicTextFile(winsFile), ioScope = ioScope)
        val seedRepository = FileWinRepository(queuedTextFile = seedQueue, stringFormat = Yaml.default)
        seedRepository.reload()
        assertTrue(seedRepository.addWin(firstPlayerId).isSuccess)
        seedQueue.awaitWrites()
    }

    private fun blockWrites() {
        assertTrue(temporaryFile.mkdir())
    }

    private fun unblockWrites() {
        assertTrue(temporaryFile.delete())
    }

    private fun storedWins(): Int? {
        val reopened = reopenRepository()
        reopened.reload()
        return reopened.findWins(firstPlayerId)
    }

    @Test
    fun GIVEN_write_failed_WHEN_reloaded_while_failing_THEN_count_from_memory_is_kept_and_repository_is_ready() {
        seedOneWin()
        val repository = reopenRepository()
        repository.reload()
        blockWrites()
        assertTrue(repository.addWin(firstPlayerId).isSuccess)
        assertEquals(1, storedWins())

        repository.reload()

        assertTrue(repository.isReady())
        assertEquals(2, repository.findWins(firstPlayerId))
        repository.reload()
        assertEquals(2, repository.findWins(firstPlayerId))
    }

    @Test
    fun GIVEN_write_failed_and_obstacle_removed_WHEN_reloaded_without_await_THEN_reload_retries_write() {
        seedOneWin()
        val repository = reopenRepository()
        repository.reload()
        blockWrites()
        assertTrue(repository.addWin(firstPlayerId).isSuccess)
        assertEquals(1, storedWins())
        unblockWrites()

        repository.reload()

        assertEquals(2, storedWins())
        assertEquals(2, repository.findWins(firstPlayerId))
    }

    @Test
    fun GIVEN_write_failed_and_reloaded_WHEN_win_added_after_obstacle_removed_THEN_count_grows_from_memory() {
        seedOneWin()
        val repository = reopenRepository()
        repository.reload()
        blockWrites()
        assertTrue(repository.addWin(firstPlayerId).isSuccess)
        repository.reload()
        unblockWrites()

        assertTrue(repository.addWin(firstPlayerId).isSuccess)

        assertEquals(3, repository.findWins(firstPlayerId))
        assertEquals(3, storedWins())
    }
}
