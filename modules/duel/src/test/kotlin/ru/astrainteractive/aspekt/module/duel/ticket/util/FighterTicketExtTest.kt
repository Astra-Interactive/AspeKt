@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.module.duel.testArena
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.testRemovedEffect
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import kotlin.test.Test
import kotlin.test.assertEquals

class FighterTicketExtTest {
    private val json = Json

    private val effects = listOf(
        testRemovedEffect(
            type = "strength",
            durationTicks = 100,
            amplifier = 0
        )
    )

    private fun ticketWithRemovedBoost(): FighterTicket {
        return createTicket(
            arena = testArena(),
            returnPoint = testLocation(
                x = 20.0,
                y = 61.0,
                z = 5.0
            ),
            effects = effects,
            absorption = 4.0,
            shouldRemoveEffects = true
        )
    }

    @Test
    fun GIVEN_boost_removed_WHEN_full_health_is_given_back_THEN_loser_gets_boosted_maximum_health() {
        val ticket = ticketWithRemovedBoost().withFullHealth()

        val returned = computeReturnedHealth(
            health = 20.0,
            clippedHealth = ticket.clippedHealth,
            maxHealth = BOOSTED_MAX_HEALTH
        )

        assertEquals(BOOSTED_MAX_HEALTH, returned)
    }

    @Test
    fun GIVEN_boost_removed_WHEN_full_health_is_given_back_THEN_returned_health_never_exceeds_maximum() {
        val ticket = ticketWithRemovedBoost().withFullHealth()

        val returned = computeReturnedHealth(
            health = 20.0,
            clippedHealth = ticket.clippedHealth,
            maxHealth = PLAIN_MAX_HEALTH
        )

        assertEquals(PLAIN_MAX_HEALTH, returned)
    }

    @Test
    fun GIVEN_ticket_with_full_health_WHEN_stored_as_json_THEN_decoded_ticket_equals_it() {
        val ticket = ticketWithRemovedBoost().withFullHealth()

        val encoded = json.encodeToString(FighterTicket.serializer(), ticket)
        val decoded = json.decodeFromString(FighterTicket.serializer(), encoded)

        assertEquals(ticket, decoded)
    }

    private companion object {
        const val BOOSTED_MAX_HEALTH = 40.0
        const val PLAIN_MAX_HEALTH = 20.0
    }
}
