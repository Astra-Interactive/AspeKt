@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FighterTicketFindProblemsTest {
    private fun assertSingleProblem(ticket: FighterTicket, key: String) {
        val problems = ticket.findProblems()
        assertEquals(
            1,
            problems.size,
            problems.joinToString()
        )
        assertTrue(problems.single().contains(key))
    }

    @Test
    fun GIVEN_good_ticket_and_ticket_with_full_health_WHEN_problems_are_found_THEN_none() {
        assertTrue(testFighterTicket().findProblems().isEmpty())
        assertTrue(testFighterTicket().withFullHealth().findProblems().isEmpty())
    }

    @Test
    fun GIVEN_negative_or_nan_absorption_WHEN_problems_are_found_THEN_absorption_is_named() {
        assertSingleProblem(testFighterTicket().copy(absorption = -1.0), "absorption")
        assertSingleProblem(testFighterTicket().copy(absorption = Double.NaN), "absorption")
    }

    @Test
    fun GIVEN_negative_or_nan_clipped_health_WHEN_problems_are_found_THEN_clipped_health_is_named() {
        assertSingleProblem(testFighterTicket().copy(clippedHealth = -2.0), "clipped_health")
        assertSingleProblem(testFighterTicket().copy(clippedHealth = Double.NaN), "clipped_health")
    }

    @Test
    fun GIVEN_blank_world_of_return_point_WHEN_problems_are_found_THEN_return_point_world_is_named() {
        val ticket = testFighterTicket().copy(
            returnPoint = testLocation(
                world = "",
                x = 20.0,
                y = 61.0,
                z = 5.0
            )
        )

        assertSingleProblem(ticket, "return_point.world")
    }

    @Test
    fun GIVEN_stray_item_with_bad_entity_uuid_WHEN_problems_are_found_THEN_stray_item_is_named() {
        val stray = StrayItem(entityUuid = "not-a-uuid", encodedItem = ENCODED_ITEM)

        assertSingleProblem(testFighterTicket().copy(strayItems = listOf(stray)), "stray_items.entity")
    }

    @Test
    fun GIVEN_stray_item_without_entity_uuid_WHEN_problems_are_found_THEN_none() {
        val stray = StrayItem(entityUuid = null, encodedItem = ENCODED_ITEM)

        assertTrue(testFighterTicket().copy(strayItems = listOf(stray)).findProblems().isEmpty())
    }

    private companion object {
        const val ENCODED_ITEM = "stick"
    }
}
