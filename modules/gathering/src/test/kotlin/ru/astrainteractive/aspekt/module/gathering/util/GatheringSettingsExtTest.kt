@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.util

import com.charleskorn.kaml.PolymorphismStyle
import com.charleskorn.kaml.Yaml
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.util.readOrCreate
import ru.astrainteractive.aspekt.module.gathering.fake.FakeClock
import ru.astrainteractive.aspekt.module.gathering.fake.FakeLogHandler
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File
import java.nio.file.Files
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class GatheringSettingsExtTest {
    private val folder = Files.createTempDirectory("gathering_settings_test").toFile()
    private val file = File(folder, "gathering.yml")
    private val clock = FakeClock(Instant.parse("2026-12-24T12:00:00Z"))
    private val yamlFormat = YamlStringFormat(
        configuration = Yaml.default.configuration.copy(
            encodeDefaults = true,
            strictMode = false,
            polymorphismStyle = PolymorphismStyle.Property
        )
    )
    private val logHandler = FakeLogHandler()
    private val logger = Logger.getLogger("AspeKt-GatheringSettingsExtTest")

    @AfterTest
    fun cleanup() {
        logger.removeHandler(logHandler)
        folder.deleteRecursively()
    }

    private fun read(): GatheringSettings? {
        return yamlFormat
            .readOrCreate(
                serializer = serializer<GatheringSettings>(),
                file = file,
                factory = ::GatheringSettings
            )
            ?.toUsableSettings(now = clock.now(), logger = JUtiltLogger("AspeKt-GatheringSettingsExtTest"))
    }

    @Test
    fun GIVEN_overlapping_gatherings_WHEN_read_THEN_one_warning_names_the_pair() {
        logger.addHandler(logHandler)
        file.writeText(
            """
            is_enabled: true
            gatherings:
              sunday:
                name: "Sunday gathering"
                bar_text: "%name%"
                duration: "2h"
                schedule:
                  day: SUNDAY
                  time: "20:00"
                  time_zone: "Europe/Moscow"
              party:
                name: "Party"
                bar_text: "%name%"
                duration: "1h"
                schedule:
                  day: SUNDAY
                  time: "21:00"
                  time_zone: "Europe/Moscow"
              wednesday:
                name: "Wednesday gathering"
                bar_text: "%name%"
                duration: "1h"
                schedule:
                  day: WEDNESDAY
                  time: "12:00"
                  time_zone: "Europe/Moscow"
            """.trimIndent()
        )

        assertNotNull(read())

        val warnings = logHandler.records.filter { record -> record.level == Level.WARNING }
        assertEquals(1, warnings.size)
        val message = warnings.single().message
        assertTrue(message.contains("sunday"))
        assertTrue(message.contains("party"))
        assertFalse(message.contains("wednesday"))
    }

    @Test
    fun GIVEN_unreadable_value_in_one_gathering_WHEN_read_THEN_settings_are_null_and_file_is_kept() {
        val original = """
            is_enabled: true
            gatherings:
              sunday:
                name: "Sunday gathering"
                bar_text: "%name% %time%"
                duration: "2h"
                schedule:
                  day: SUNDAY
                  time: "20:00"
                  time_zone: "Europe/Moscow"
              broken:
                name: "Broken"
                bar_text: "Broken"
                duration: "90"
        """.trimIndent()
        file.writeText(original)

        assertNull(read())

        assertEquals(original, file.readText())
    }

    @Test
    fun GIVEN_empty_file_WHEN_read_THEN_file_is_filled_with_all_keys_and_stays_unchanged() {
        file.writeText("")

        val first = assertNotNull(read())
        val filled = file.readText()
        REQUIRED_KEYS.forEach { key -> assertTrue(filled.contains("$key:"), key) }
        val second = assertNotNull(read())

        assertEquals(filled, file.readText())
        assertEquals(1.seconds, first.tickInterval)
        assertEquals(1.minutes, first.missedAfter)
        assertEquals(OverlapPolicy.REFUSE, first.overlap)
        assertEquals(first.tickInterval, second.tickInterval)
        assertEquals(first.overlap, second.overlap)
        assertTrue(second.gatherings.isEmpty())
    }

    @Test
    fun GIVEN_file_with_comments_and_gatherings_WHEN_read_THEN_file_is_not_rewritten() {
        val original = """
            # Gathering settings, edited by hand
            is_enabled: true # on
            gatherings:
              sunday:
                name: "Sunday gathering"
                bar_text: "%name%"
                duration: "2h"
        """.trimIndent()
        file.writeText(original)

        assertNotNull(read())

        assertEquals(original, file.readText())
    }

    @Test
    fun GIVEN_broken_yaml_WHEN_read_THEN_settings_are_null_and_file_is_kept() {
        val broken = "is_enabled: [true\ngatherings: {"
        file.writeText(broken)

        assertNull(read())

        assertEquals(broken, file.readText())
    }

    @Test
    fun GIVEN_tick_interval_out_of_range_WHEN_read_THEN_settings_are_null() {
        file.writeText(
            """
            is_enabled: true
            tick_interval: "0s"
            gatherings: {}
            """.trimIndent()
        )

        assertNull(read())
    }

    private fun writeSundayAndBroken(brokenDuration: String, brokenAnnounceBefore: String) {
        file.writeText(
            """
            is_enabled: true
            gatherings:
              sunday:
                name: "Sunday gathering"
                bar_text: "%name%"
                duration: "2h"
                schedule:
                  day: SUNDAY
                  time: "20:00"
                  time_zone: "Europe/Moscow"
              broken:
                name: "Broken"
                bar_text: "Broken"
                duration: "$brokenDuration"
                announce_before: ["$brokenAnnounceBefore"]
            """.trimIndent()
        )
    }

    private fun assertBrokenGatheringSkipped(value: String) {
        val settings = assertNotNull(read(), value)

        assertEquals(listOf(GatheringId("sunday")), settings.gatherings.values.map(Gathering::id))
        assertEquals(setOf(GatheringId("broken")), settings.invalidIds)
        val severe = logHandler.records.filter { record -> record.level == Level.SEVERE }
        assertEquals(
            1,
            severe.size,
            value
        )
        assertTrue(severe.single().message.contains("broken"))
    }

    @Test
    fun GIVEN_out_of_range_duration_WHEN_read_THEN_broken_gathering_is_skipped_with_one_severe_log() {
        logger.addHandler(logHandler)
        listOf("0s", "7d").forEach { duration ->
            logHandler.records.clear()
            writeSundayAndBroken(brokenDuration = duration, brokenAnnounceBefore = "1h")

            assertBrokenGatheringSkipped(duration)
        }
    }

    @Test
    fun GIVEN_out_of_range_announce_before_WHEN_read_THEN_broken_gathering_is_skipped_with_one_severe_log() {
        logger.addHandler(logHandler)
        listOf("0s", "7d").forEach { announceBefore ->
            logHandler.records.clear()
            writeSundayAndBroken(brokenDuration = "2h", brokenAnnounceBefore = announceBefore)

            assertBrokenGatheringSkipped(announceBefore)
        }
    }

    @Test
    fun GIVEN_boundary_durations_WHEN_read_THEN_gathering_is_loaded_without_invalid_ids() {
        listOf("1s", "6d23h59m59s").forEach { value ->
            file.writeText(
                """
                is_enabled: true
                gatherings:
                  sunday:
                    name: "Sunday gathering"
                    bar_text: "%name%"
                    duration: "$value"
                    announce_before: ["$value"]
                """.trimIndent()
            )

            val settings = assertNotNull(read(), value)

            assertEquals(listOf(GatheringId("sunday")), settings.gatherings.values.map(Gathering::id))
            assertTrue(settings.invalidIds.isEmpty())
        }
    }

    @Test
    fun GIVEN_time_format_that_cannot_show_time_WHEN_read_THEN_settings_are_null_with_one_severe_log() {
        logger.addHandler(logHandler)
        file.writeText(
            """
            is_enabled: true
            time_format: "pH:mm"
            gatherings: {}
            """.trimIndent()
        )

        assertNull(read())

        val severe = logHandler.records.filter { record -> record.level == Level.SEVERE }
        assertEquals(1, severe.size)
        assertTrue(severe.single().message.contains("pH:mm"))
    }

    private companion object {
        val REQUIRED_KEYS = listOf(
            "tick_interval",
            "missed_after",
            "missed_announcements",
            "missed_announcements_wait_for_players",
            "start_message",
            "end_message",
            "restart_after_stop",
            "early_start",
            "early_start_window",
            "manual_overlap",
            "time_format",
            "date_time_format",
            "gatherings"
        )
    }
}
