@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.model

import kotlin.test.Test
import kotlin.test.assertEquals

class DuelConfigurationCommandsTest {
    @Test
    fun GIVEN_entries_without_a_command_WHEN_commands_are_built_THEN_nothing_is_thrown() {
        val entries = listOf(
            "/",
            " / ",
            ""
        )

        val commands = DuelConfiguration.Commands(allowed = entries)

        assertEquals(entries, commands.allowed)
    }

    @Test
    fun GIVEN_entries_with_a_command_WHEN_commands_are_built_THEN_they_are_accepted() {
        val commands = DuelConfiguration.Commands(allowed = listOf("/duel leave", "spawn"))

        assertEquals(listOf("/duel leave", "spawn"), commands.allowed)
    }
}
