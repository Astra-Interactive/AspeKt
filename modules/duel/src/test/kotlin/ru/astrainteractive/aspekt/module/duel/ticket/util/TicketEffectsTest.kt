@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.testArena
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.testRemovedEffect
import ru.astrainteractive.aspekt.module.duel.ticket.model.EffectRestoration
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import kotlin.test.Test
import kotlin.test.assertEquals

class TicketEffectsTest {
    private val effects = listOf(
        testRemovedEffect(
            type = "strength",
            durationTicks = 100,
            amplifier = 0
        )
    )

    private fun ticketOf(shouldRemoveEffects: Boolean): FighterTicket {
        return createTicket(
            arena = testArena(),
            returnPoint = testLocation(
                x = 20.0,
                y = 61.0,
                z = 5.0
            ),
            effects = effects,
            absorption = 4.0,
            shouldRemoveEffects = shouldRemoveEffects
        )
    }

    @Test
    fun GIVEN_any_remove_effects_key_WHEN_fighter_enters_THEN_effects_and_absorption_are_remembered() {
        listOf(true, false).forEach { shouldRemoveEffects ->
            val ticket = ticketOf(shouldRemoveEffects)

            assertEquals(effects, ticket.removedEffects)
            assertEquals(4.0, ticket.absorption)
        }
    }

    @Test
    fun GIVEN_any_remove_effects_key_WHEN_fighter_is_taken_out_THEN_effects_of_the_fight_are_replaced() {
        listOf(true, false).forEach { shouldRemoveEffects ->
            val restoration = ticketOf(shouldRemoveEffects).selectEffectRestoration(isLeftInPlace = false)

            assertEquals(EffectRestoration.REPLACE_PRESENT, restoration)
        }
    }

    @Test
    fun GIVEN_player_left_in_place_WHEN_effects_were_taken_off_THEN_they_are_added_to_the_present_ones() {
        val restoration = ticketOf(shouldRemoveEffects = true).selectEffectRestoration(isLeftInPlace = true)

        assertEquals(EffectRestoration.ADD_TO_PRESENT, restoration)
    }

    @Test
    fun GIVEN_player_left_in_place_WHEN_effects_were_not_taken_off_THEN_nothing_is_added() {
        val restoration = ticketOf(shouldRemoveEffects = false).selectEffectRestoration(isLeftInPlace = true)

        assertEquals(EffectRestoration.NOTHING, restoration)
    }

    @Test
    fun GIVEN_effects_already_given_back_WHEN_player_is_released_again_THEN_present_effects_stay() {
        val ticket = ticketOf(shouldRemoveEffects = true).copy(removedEffects = null)

        assertEquals(EffectRestoration.NOTHING, ticket.selectEffectRestoration(isLeftInPlace = false))
    }
}
