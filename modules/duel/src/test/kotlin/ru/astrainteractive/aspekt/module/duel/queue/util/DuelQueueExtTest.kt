@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.queue.util

import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.queue.model.DuelQueue
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DuelQueueExtTest {
    @Test
    fun GIVEN_player_joins_twice_WHEN_queue_is_built_THEN_player_waits_once_in_join_order() {
        val queue = DuelQueue(waiting = emptyList())
            .withPlayer(firstPlayerId)
            .withPlayer(secondPlayerId)
            .withPlayer(firstPlayerId)

        assertEquals(listOf(firstPlayerId, secondPlayerId), queue.waiting)
    }

    @Test
    fun GIVEN_three_waiting_players_WHEN_one_leaves_THEN_others_keep_their_order() {
        val queue = DuelQueue(
            waiting = listOf(
                firstPlayerId,
                secondPlayerId,
                thirdPlayerId
            )
        ).withoutPlayer(secondPlayerId)

        assertEquals(listOf(firstPlayerId, thirdPlayerId), queue.waiting)
    }

    @Test
    fun GIVEN_no_or_one_waiting_player_WHEN_next_pair_is_searched_THEN_no_pair_is_found() {
        val emptyQueue = DuelQueue(waiting = emptyList())
        val singleQueue = DuelQueue(waiting = listOf(firstPlayerId))

        assertNull(emptyQueue.findNextPair())
        assertNull(singleQueue.findNextPair())
    }

    @Test
    fun GIVEN_three_waiting_players_WHEN_next_pair_is_searched_THEN_the_two_first_players_are_paired() {
        val queue = DuelQueue(
            waiting = listOf(
                firstPlayerId,
                secondPlayerId,
                thirdPlayerId
            )
        )

        assertEquals(
            PlayerPair(first = firstPlayerId, second = secondPlayerId),
            queue.findNextPair()
        )
    }
}
