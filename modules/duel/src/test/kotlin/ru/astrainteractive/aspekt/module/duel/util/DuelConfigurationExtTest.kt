@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.util.withPoint
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.testArenaPoints
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DuelConfigurationExtTest {
    private fun assertSingleProblem(configuration: DuelConfiguration, key: String) {
        val problems = configuration.findProblems()
        assertEquals(
            1,
            problems.size,
            problems.joinToString()
        )
        assertTrue(problems.single().contains(key))
    }

    private fun withCountdown(seconds: Int): DuelConfiguration {
        return DuelConfiguration(countdown = DuelConfiguration.Countdown(durationSeconds = seconds))
    }

    private fun withTimeLimit(seconds: Int): DuelConfiguration {
        return DuelConfiguration(timeLimit = DuelConfiguration.TimeLimit(durationSeconds = seconds))
    }

    private fun withMinHeight(height: Int): DuelConfiguration {
        return DuelConfiguration(bounds = DuelConfiguration.Bounds(minHeight = height))
    }

    private fun configurationWithPoint(kind: ArenaPointKind, location: DuelLocation): DuelConfiguration {
        return DuelConfiguration(arena = testArenaPoints().withPoint(kind, location))
    }

    @Test
    fun GIVEN_commands_without_a_command_WHEN_problems_are_found_THEN_commands_allowed_is_named() {
        val commands = listOf(
            "/",
            " / ",
            ""
        )
        commands.forEach { command ->
            val configuration = DuelConfiguration(commands = DuelConfiguration.Commands(allowed = listOf(command)))

            assertSingleProblem(configuration, "commands.allowed")
        }
    }

    @Test
    fun GIVEN_good_commands_and_default_configuration_WHEN_problems_are_found_THEN_none() {
        val commands = DuelConfiguration.Commands(allowed = listOf("/duel leave", "spawn"))

        assertTrue(DuelConfiguration(commands = commands).findProblems().isEmpty())
        assertTrue(DuelConfiguration().findProblems().isEmpty())
    }

    @Test
    fun GIVEN_limits_out_of_range_WHEN_problems_are_found_THEN_the_key_is_named() {
        assertSingleProblem(withCountdown(-1), "countdown.duration_seconds")
        assertSingleProblem(withCountdown(61), "countdown.duration_seconds")
        assertSingleProblem(withTimeLimit(0), "time_limit.duration_seconds")
        assertSingleProblem(withTimeLimit(3601), "time_limit.duration_seconds")
        assertSingleProblem(withMinHeight(1), "bounds.min_height")
        assertSingleProblem(withMinHeight(0), "bounds.min_height")
    }

    @Test
    fun GIVEN_limits_at_their_edges_WHEN_problems_are_found_THEN_none() {
        listOf(0, 60).forEach { seconds -> assertTrue(withCountdown(seconds).findProblems().isEmpty()) }
        listOf(1, 3600).forEach { seconds -> assertTrue(withTimeLimit(seconds).findProblems().isEmpty()) }
        assertTrue(withMinHeight(2).findProblems().isEmpty())
    }

    @Test
    fun GIVEN_arena_point_with_bad_value_WHEN_problems_are_found_THEN_point_and_field_are_named() {
        val base = testLocation(
            x = 1.0,
            y = 61.0,
            z = 1.0
        )
        ArenaPointKind.entries.forEach { kind ->
            val key = "arena.${kind.label}"

            assertSingleProblem(configurationWithPoint(kind, base.copy(world = "")), "$key.world")
            assertSingleProblem(configurationWithPoint(kind, base.copy(x = Double.NaN)), "$key.x")
            assertSingleProblem(configurationWithPoint(kind, base.copy(y = Double.POSITIVE_INFINITY)), "$key.y")
            assertSingleProblem(configurationWithPoint(kind, base.copy(z = Double.NEGATIVE_INFINITY)), "$key.z")
            assertSingleProblem(configurationWithPoint(kind, base.copy(yaw = Float.NaN)), "$key.yaw")
            assertSingleProblem(configurationWithPoint(kind, base.copy(pitch = Float.POSITIVE_INFINITY)), "$key.pitch")
        }
    }
}
