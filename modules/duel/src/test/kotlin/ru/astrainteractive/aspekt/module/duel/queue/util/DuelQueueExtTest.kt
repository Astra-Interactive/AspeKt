@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.queue.util

import ru.astrainteractive.aspekt.module.duel.queue.model.DuelQueue
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DuelQueueExtTest {
    @Test
    fun GIVEN_player_joins_twice_WHEN_queue_is_built_THEN_player_waits_once_in_join_order() {
        val queue = DuelQueue(waiting = emptyList())
            .withPlayer(FIRST_PLAYER_ID)
            .withPlayer(SECOND_PLAYER_ID)
            .withPlayer(FIRST_PLAYER_ID)

        assertEquals(listOf(FIRST_PLAYER_ID, SECOND_PLAYER_ID), queue.waiting)
    }

    @Test
    fun GIVEN_three_waiting_players_WHEN_one_leaves_THEN_others_keep_their_order() {
        val queue = DuelQueue(
            waiting = listOf(
                FIRST_PLAYER_ID,
                SECOND_PLAYER_ID,
                THIRD_PLAYER_ID
            )
        ).withoutPlayer(SECOND_PLAYER_ID)

        assertEquals(listOf(FIRST_PLAYER_ID, THIRD_PLAYER_ID), queue.waiting)
    }

    @Test
    fun GIVEN_no_or_one_waiting_player_WHEN_next_pair_is_searched_THEN_no_pair_is_found() {
        val emptyQueue = DuelQueue(waiting = emptyList())
        val singleQueue = DuelQueue(waiting = listOf(FIRST_PLAYER_ID))

        assertNull(emptyQueue.findNextPair())
        assertNull(singleQueue.findNextPair())
    }

    @Test
    fun GIVEN_three_waiting_players_WHEN_next_pair_is_searched_THEN_the_two_first_players_are_paired() {
        val queue = DuelQueue(
            waiting = listOf(
                FIRST_PLAYER_ID,
                SECOND_PLAYER_ID,
                THIRD_PLAYER_ID
            )
        )

        assertEquals(
            PlayerPair(first = FIRST_PLAYER_ID, second = SECOND_PLAYER_ID),
            queue.findNextPair()
        )
    }

    @Test
    fun GIVEN_same_player_twice_in_queue_WHEN_next_pair_is_searched_THEN_no_pair_is_found() {
        val queue = DuelQueue(waiting = listOf(FIRST_PLAYER_ID, FIRST_PLAYER_ID))

        assertNull(queue.findNextPair())
    }

    @Test
    fun GIVEN_first_player_twice_then_second_WHEN_next_pair_is_searched_THEN_first_and_second_are_paired() {
        val queue = DuelQueue(
            waiting = listOf(
                FIRST_PLAYER_ID,
                FIRST_PLAYER_ID,
                SECOND_PLAYER_ID
            )
        )

        assertEquals(
            PlayerPair(first = FIRST_PLAYER_ID, second = SECOND_PLAYER_ID),
            queue.findNextPair()
        )
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
    }
}
