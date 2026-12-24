@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.file

import kotlinx.coroutines.test.TestScope
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class QueuedTextFileTest {
    private val directory: File = createTempDirectory().toFile()
    private val file = directory.resolve("queued.yml")

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    @Test
    fun GIVEN_write_whose_job_never_ran_WHEN_awaited_THEN_pending_text_is_written() {
        val queued = QueuedTextFile(atomicTextFile = AtomicTextFile(file), ioScope = TestScope())

        queued.write("count: 1\n")
        assertFalse(file.exists())
        queued.awaitWrites()

        assertEquals("count: 1\n", file.readText())
    }
}
