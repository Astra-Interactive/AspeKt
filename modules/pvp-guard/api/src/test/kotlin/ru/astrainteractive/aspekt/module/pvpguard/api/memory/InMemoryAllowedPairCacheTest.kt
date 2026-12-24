@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.pvpguard.api.memory

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InMemoryAllowedPairCacheTest {
    private val cache = InMemoryAllowedPairCache()
    private val playerA = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
    private val playerB = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
    private val playerC = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
    private val playerD = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440004"))

    @Test
    fun GIVEN_pair_allowed_as_a_b_WHEN_asked_as_b_a_THEN_pair_is_allowed() {
        cache.allow(PlayerPair(playerA, playerB))

        assertTrue(cache.isAllowed(PlayerPair(playerB, playerA)))
    }

    @Test
    fun GIVEN_pair_allowed_as_a_b_and_forbidden_as_b_a_WHEN_checked_THEN_pair_is_not_allowed() {
        cache.allow(PlayerPair(playerA, playerB))

        cache.forbid(PlayerPair(playerB, playerA))

        assertFalse(cache.isAllowed(PlayerPair(playerA, playerB)))
        assertFalse(cache.isAllowed(PlayerPair(playerB, playerA)))
    }

    @Test
    fun GIVEN_pair_allowed_as_a_b_and_as_b_a_and_forbidden_once_WHEN_checked_THEN_pair_is_not_allowed() {
        cache.allow(PlayerPair(playerA, playerB))
        cache.allow(PlayerPair(playerB, playerA))

        cache.forbid(PlayerPair(playerA, playerB))

        assertFalse(cache.isAllowed(PlayerPair(playerA, playerB)))
        assertFalse(cache.isAllowed(PlayerPair(playerB, playerA)))
    }

    @Test
    fun GIVEN_pair_allowed_as_a_b_WHEN_pair_sharing_one_player_is_checked_THEN_pair_is_not_allowed() {
        cache.allow(PlayerPair(playerA, playerB))

        assertFalse(cache.isAllowed(PlayerPair(playerA, playerC)))
        assertFalse(cache.isAllowed(PlayerPair(playerC, playerA)))
    }

    @Test
    fun GIVEN_pairs_a_b_and_c_d_allowed_WHEN_pair_a_b_forbidden_THEN_pair_c_d_stays_allowed() {
        cache.allow(PlayerPair(playerA, playerB))
        cache.allow(PlayerPair(playerC, playerD))

        cache.forbid(PlayerPair(playerA, playerB))

        assertTrue(cache.isAllowed(PlayerPair(playerD, playerC)))
    }
}
