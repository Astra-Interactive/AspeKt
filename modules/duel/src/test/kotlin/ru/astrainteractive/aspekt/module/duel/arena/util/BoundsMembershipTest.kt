@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.arena.util

import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.testArenaBounds
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BoundsMembershipTest {
    private val bounds = testArenaBounds()

    private fun locationAt(x: Double): DuelLocation {
        return testLocation(
            x = x,
            y = 61.0,
            z = 5.0
        )
    }

    @Test
    fun GIVEN_arena_bounds_WHEN_location_is_on_near_corner_block_THEN_it_is_inside() {
        assertTrue(isInBounds(location = locationAt(x = 0.0), bounds = bounds))
    }

    @Test
    fun GIVEN_arena_bounds_WHEN_location_is_on_far_corner_block_THEN_it_is_inside() {
        assertTrue(isInBounds(location = locationAt(x = 11.0), bounds = bounds))
    }

    @Test
    fun GIVEN_arena_bounds_WHEN_location_is_past_far_corner_block_THEN_it_is_outside() {
        assertFalse(isInBounds(location = locationAt(x = 11.01), bounds = bounds))
    }

    @Test
    fun GIVEN_arena_bounds_WHEN_location_is_before_near_corner_block_THEN_it_is_outside() {
        assertFalse(isInBounds(location = locationAt(x = -0.01), bounds = bounds))
    }

    @Test
    fun GIVEN_arena_bounds_WHEN_location_is_in_another_world_THEN_it_is_outside() {
        val otherWorld = testLocation(
            world = "nether",
            x = 5.0,
            y = 61.0,
            z = 5.0
        )

        assertFalse(isInBounds(location = otherWorld, bounds = bounds))
    }
}
