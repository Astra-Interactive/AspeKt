@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReleaseDestinationsTest {
    private val ticket = testFighterTicket()

    private fun leftInPlace(reason: ReleaseReason, location: DuelLocation): Boolean {
        return isLeftInPlace(
            ticket = ticket,
            reason = reason,
            location = location
        )
    }

    @Test
    fun GIVEN_fight_over_WHEN_destinations_are_selected_THEN_return_point_comes_before_exit() {
        val destinations = selectReleaseDestinations(ticket = ticket, reason = ReleaseReason.FIGHT_OVER)

        assertEquals(listOf(ticket.returnPoint, ticket.exit), destinations)
    }

    @Test
    fun GIVEN_recovery_WHEN_destinations_are_selected_THEN_return_point_comes_before_exit() {
        val destinations = selectReleaseDestinations(ticket = ticket, reason = ReleaseReason.RECOVERY)

        assertEquals(listOf(ticket.returnPoint, ticket.exit), destinations)
    }

    @Test
    fun GIVEN_quit_WHEN_destinations_are_selected_THEN_exit_comes_before_return_point() {
        val destinations = selectReleaseDestinations(ticket = ticket, reason = ReleaseReason.QUIT)

        assertEquals(listOf(ticket.exit, ticket.returnPoint), destinations)
    }

    @Test
    fun GIVEN_join_WHEN_destinations_are_selected_THEN_exit_comes_before_return_point() {
        val destinations = selectReleaseDestinations(ticket = ticket, reason = ReleaseReason.JOIN)

        assertEquals(listOf(ticket.exit, ticket.returnPoint), destinations)
    }

    @Test
    fun GIVEN_return_point_inside_bounds_WHEN_fight_is_over_THEN_only_exit_is_left() {
        val insideTicket = ticket.copy(
            returnPoint = testLocation(
                x = 5.0,
                y = 61.0,
                z = 5.0
            )
        )

        val destinations = selectReleaseDestinations(ticket = insideTicket, reason = ReleaseReason.FIGHT_OVER)

        assertEquals(listOf(ticket.exit), destinations)
    }

    @Test
    fun GIVEN_join_or_recovery_outside_bounds_WHEN_checked_THEN_ticket_is_left_in_place() {
        assertTrue(leftInPlace(reason = ReleaseReason.JOIN, location = ticket.returnPoint))
        assertTrue(leftInPlace(reason = ReleaseReason.RECOVERY, location = ticket.returnPoint))
    }

    @Test
    fun GIVEN_join_or_recovery_inside_bounds_WHEN_checked_THEN_ticket_is_not_left_in_place() {
        val inside = testLocation(
            x = 5.0,
            y = 61.0,
            z = 5.0
        )

        assertFalse(leftInPlace(reason = ReleaseReason.JOIN, location = inside))
        assertFalse(leftInPlace(reason = ReleaseReason.RECOVERY, location = inside))
    }

    @Test
    fun GIVEN_fight_over_or_quit_outside_bounds_WHEN_checked_THEN_ticket_is_not_left_in_place() {
        assertFalse(leftInPlace(reason = ReleaseReason.FIGHT_OVER, location = ticket.returnPoint))
        assertFalse(leftInPlace(reason = ReleaseReason.QUIT, location = ticket.returnPoint))
    }
}
