package ru.astrainteractive.aspekt.core.util

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringFormatExtTest {
    private val folder: File = Files.createTempDirectory("string_format_test").toFile()
    private val file = folder.resolve("stored.json")

    @AfterTest
    fun cleanup() {
        folder.deleteRecursively()
    }

    private fun createKrate(): DefaultMutableKrate<StoredValue> {
        return Json.krateOf<StoredValue>(
            file = file,
            factory = { DEFAULT_VALUE }
        )
    }

    private fun brokenSiblings(): List<File> {
        return folder.listFiles().orEmpty().filter { sibling -> sibling.extension == BROKEN_EXTENSION }
    }

    private fun storedValueInFile(): StoredValue {
        return Json.decodeFromString<StoredValue>(file.readText())
    }

    @Test
    fun GIVEN_broken_file_WHEN_value_is_read_THEN_factory_value_is_returned_and_content_is_kept() {
        file.writeText(BROKEN_CONTENT)

        val value = createKrate().getValue()

        assertEquals(DEFAULT_VALUE, value)
        assertEquals(BROKEN_CONTENT, file.readText())
    }

    @Test
    fun GIVEN_broken_file_WHEN_value_is_saved_THEN_new_value_is_written_and_broken_content_is_copied() {
        file.writeText(BROKEN_CONTENT)

        createKrate().save(NEW_VALUE)

        assertEquals(NEW_VALUE, storedValueInFile())
        val brokenCopies = brokenSiblings()
        assertEquals(1, brokenCopies.size)
        assertEquals(BROKEN_CONTENT, brokenCopies.single().readText())
    }

    @Test
    fun GIVEN_readable_file_WHEN_value_is_saved_THEN_new_value_is_written_without_broken_copy() {
        file.writeText(READABLE_CONTENT)

        createKrate().save(NEW_VALUE)

        assertEquals(NEW_VALUE, storedValueInFile())
        assertTrue(brokenSiblings().isEmpty())
    }

    @Test
    fun GIVEN_missing_file_WHEN_value_is_read_and_saved_THEN_no_broken_copy_is_created() {
        val krate = createKrate()

        krate.getValue()
        krate.save(NEW_VALUE)

        assertEquals(NEW_VALUE, storedValueInFile())
        assertTrue(brokenSiblings().isEmpty())
    }

    @Serializable
    private data class StoredValue(
        @SerialName("count")
        val count: Int
    )

    private companion object {
        const val BROKEN_EXTENSION = "broken"
        const val BROKEN_CONTENT = "{ broken"
        const val READABLE_CONTENT = """{"count":1}"""
        val DEFAULT_VALUE = StoredValue(count = 0)
        val NEW_VALUE = StoredValue(count = 2)
    }
}
