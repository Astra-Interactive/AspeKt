@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.newbee.krate

import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import java.io.File
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NewBeeConfigurationKrateTest {
    private val json = Json { encodeDefaults = true }
    private lateinit var directory: Path
    private lateinit var file: File

    @BeforeTest
    fun setup() {
        directory = createTempDirectory("newbee")
        file = directory.resolve(CONFIGURATION_FILE_NAME).toFile()
    }

    @AfterTest
    fun tearDown() {
        directory.toFile().deleteRecursively()
    }

    @Test
    fun GIVEN_file_with_invalid_duration_WHEN_configuration_is_read_THEN_no_permissions_and_join_message_disabled() {
        file.writeText(INVALID_DURATION_TEXT)
        val krate = NewBeeConfigurationKrate(file = file, stringFormat = json)

        val configuration = krate.getValue()

        assertTrue(configuration.permissions.isEmpty())
        assertFalse(configuration.isJoinMessageEnabled)
        assertEquals(INVALID_DURATION_TEXT, file.readText())
    }

    @Test
    fun GIVEN_readable_file_replaced_by_invalid_duration_WHEN_read_again_THEN_no_permissions_and_no_join_message() {
        file.writeText(READABLE_TEXT)
        val krate = NewBeeConfigurationKrate(file = file, stringFormat = json)
        val firstConfiguration = krate.getValue()
        assertEquals(listOf(CUSTOM_PERMISSION), firstConfiguration.permissions)

        file.writeText(INVALID_DURATION_TEXT)
        val configuration = krate.getValue()

        assertTrue(configuration.permissions.isEmpty())
        assertFalse(configuration.isJoinMessageEnabled)
        assertEquals(configuration, krate.cachedValue)
    }

    @Test
    fun GIVEN_missing_file_WHEN_configuration_is_read_THEN_defaults_are_returned_and_file_is_created() {
        val krate = NewBeeConfigurationKrate(file = file, stringFormat = json)

        val configuration = krate.getValue()

        assertEquals(NewBeeConfiguration(), configuration)
        assertTrue(file.exists())
    }

    private companion object {
        const val CONFIGURATION_FILE_NAME = "newbee.json"
        const val CUSTOM_PERMISSION = "custom.permission"
        const val READABLE_TEXT = """{"is_enabled": true, "permissions": ["$CUSTOM_PERMISSION"]}"""
        const val INVALID_DURATION_TEXT = """{"is_enabled": true, "newbee_duration": "abc"}"""
    }
}
