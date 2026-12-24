@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class ParseDurationTest {
    @Test
    fun GIVEN_compound_and_single_unit_durations_WHEN_parsed_THEN_returns_their_length() {
        assertEquals(90.minutes, parseDuration("1h30m", Gathering.ALLOWED_DURATION).getOrThrow())
        assertEquals(90.minutes, parseDuration("90m", Gathering.ALLOWED_DURATION).getOrThrow())
        assertEquals(2.hours, parseDuration("2h", Gathering.ALLOWED_DURATION).getOrThrow())
    }

    @Test
    fun GIVEN_text_without_a_duration_WHEN_parsed_THEN_fails_without_throwing() {
        val texts = listOf(
            "90",
            "abc",
            "",
            "-1h",
            "1h x"
        )

        texts.forEach { text ->
            assertTrue(parseDuration(text, Gathering.ALLOWED_DURATION).isFailure, text)
        }
    }

    @Test
    fun GIVEN_duration_outside_the_allowed_range_WHEN_parsed_THEN_fails() {
        assertTrue(parseDuration("0s", Gathering.ALLOWED_DURATION).isFailure)
        assertTrue(parseDuration("7d", Gathering.ALLOWED_DURATION).isFailure)
    }
}
