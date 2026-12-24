package ru.astrainteractive.aspekt.feature.file

import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.feature.model.FeatureFlag
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FileFeatureFlagReaderTest {
    private val folder: File = Files.createTempDirectory("feature_flag_reader_test").toFile()

    @AfterTest
    fun cleanup() {
        folder.deleteRecursively()
    }

    private fun buildReader(file: File): FileFeatureFlagReader {
        return FileFeatureFlagReader(Json, file)
    }

    @Test
    fun GIVEN_missing_file_WHEN_read_THEN_feature_disabled_and_default_file_written() {
        val file = folder.resolve(FLAG_FILE_NAME)

        val flag = buildReader(file).read()

        assertEquals(FeatureFlag.DISABLED, flag)
        assertTrue(file.exists())
    }

    @Test
    fun GIVEN_parent_is_regular_file_WHEN_read_THEN_feature_disabled_without_exception() {
        val blocker = folder.resolve(BLOCKER_FILE_NAME).apply { writeText(BLOCKER_TEXT) }
        val file = blocker.resolve(FLAG_FILE_NAME)

        val flag = buildReader(file).read()

        assertEquals(FeatureFlag.DISABLED, flag)
    }

    @Test
    fun GIVEN_unreadable_content_WHEN_read_THEN_feature_disabled_and_file_kept() {
        val file = folder.resolve(FLAG_FILE_NAME).apply { writeText(UNREADABLE_TEXT) }

        val flag = buildReader(file).read()

        assertEquals(FeatureFlag.DISABLED, flag)
        assertEquals(UNREADABLE_TEXT, file.readText())
    }

    @Test
    fun GIVEN_enabled_flag_in_file_WHEN_read_THEN_enabled_flag_returned() {
        val file = folder.resolve(FLAG_FILE_NAME).apply {
            writeText(Json.encodeToString(FeatureFlag.serializer(), FeatureFlag(true)))
        }

        val flag = buildReader(file).read()

        assertEquals(FeatureFlag(true), flag)
    }

    private companion object {
        const val FLAG_FILE_NAME = "feature.json"
        const val BLOCKER_FILE_NAME = "blocker"
        const val BLOCKER_TEXT = "not a directory"
        const val UNREADABLE_TEXT = "not json {"
    }
}
