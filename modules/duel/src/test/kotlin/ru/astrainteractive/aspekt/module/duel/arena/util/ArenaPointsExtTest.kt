@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.arena.util

import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.model.ArenaPoints
import ru.astrainteractive.aspekt.module.duel.testArenaPoints
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ArenaPointsExtTest {
    private val points: ArenaPoints = testArenaPoints()

    @Test
    fun GIVEN_one_point_missing_WHEN_arena_is_resolved_THEN_point_is_missing() {
        val pointsWithOneMissing = listOf(
            points.copy(firstCorner = null),
            points.copy(secondCorner = null),
            points.copy(firstStart = null),
            points.copy(secondStart = null),
            points.copy(exit = null)
        )

        pointsWithOneMissing.forEach { candidate ->
            assertEquals(ArenaResolution.PointMissing, candidate.resolveArena(minHeight = 3))
        }
    }

    @Test
    fun GIVEN_start_in_another_world_WHEN_arena_is_resolved_THEN_worlds_differ() {
        val candidate = points.copy(secondStart = points.secondStart?.copy(world = "nether"))

        assertEquals(ArenaResolution.DifferentWorlds, candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_second_corner_in_another_world_WHEN_arena_is_resolved_THEN_worlds_differ() {
        val candidate = points.copy(secondCorner = points.secondCorner?.copy(world = "nether"))

        assertEquals(ArenaResolution.DifferentWorlds, candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_corners_two_blocks_high_WHEN_arena_is_resolved_THEN_arena_is_too_low() {
        val candidate = points.copy(
            secondCorner = testLocation(
                x = 10.0,
                y = 61.0,
                z = 10.0
            )
        )

        assertEquals(ArenaResolution.TooLow(3), candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_corners_three_blocks_high_WHEN_arena_is_resolved_THEN_arena_is_ready() {
        val candidate = points.copy(
            secondCorner = testLocation(
                x = 10.0,
                y = 62.0,
                z = 10.0
            )
        )

        assertIs<ArenaResolution.Ready>(candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_start_outside_bounds_WHEN_arena_is_resolved_THEN_start_is_outside() {
        val candidate = points.copy(firstStart = points.exit)

        assertEquals(ArenaResolution.StartOutside, candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_exit_inside_bounds_WHEN_arena_is_resolved_THEN_exit_is_inside() {
        val candidate = points.copy(exit = points.firstStart)

        assertEquals(ArenaResolution.ExitInside, candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_exit_in_another_world_with_inside_coordinates_WHEN_arena_is_resolved_THEN_arena_is_ready() {
        val candidate = points.copy(exit = points.exit?.copy(world = "nether"))

        assertIs<ArenaResolution.Ready>(candidate.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_corners_in_reverse_order_WHEN_arena_is_resolved_THEN_same_arena_is_built() {
        val reversed = points.copy(
            firstCorner = points.secondCorner,
            secondCorner = points.firstCorner
        )

        assertEquals(points.resolveArena(minHeight = 3), reversed.resolveArena(minHeight = 3))
    }

    @Test
    fun GIVEN_min_height_two_and_five_WHEN_arena_is_resolved_THEN_two_blocks_high_is_ready_and_three_is_too_low() {
        val twoBlocksHigh = points.copy(
            secondCorner = testLocation(
                x = 10.0,
                y = 61.0,
                z = 10.0
            )
        )
        val threeBlocksHigh = points.copy(
            secondCorner = testLocation(
                x = 10.0,
                y = 62.0,
                z = 10.0
            )
        )

        assertIs<ArenaResolution.Ready>(twoBlocksHigh.resolveArena(minHeight = 2))
        assertEquals(ArenaResolution.TooLow(5), threeBlocksHigh.resolveArena(minHeight = 5))
    }

    @Test
    fun GIVEN_corner_blocks_zero_and_ten_WHEN_arena_is_resolved_THEN_bounds_cover_zero_to_eleven() {
        val ready = assertIs<ArenaResolution.Ready>(points.resolveArena(minHeight = 3))

        assertEquals(0.0, ready.arena.bounds.minX)
        assertEquals(11.0, ready.arena.bounds.maxX)
    }
}
