@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals

class ReturnedHealthTest {
    private fun returnedHealthAfterDuel(
        entryHealth: Double,
        shouldRestoreHealth: Boolean,
        shouldRemoveEffects: Boolean,
        fightHealth: Double? = null
    ): Double {
        val health = if (shouldRestoreHealth) BOOSTED_MAX_HEALTH else entryHealth
        val clippedHealth = if (shouldRemoveEffects) computeClippedHealth(health, PLAIN_MAX_HEALTH) else 0.0
        val healthInFight = fightHealth ?: if (shouldRemoveEffects) min(health, PLAIN_MAX_HEALTH) else health
        return computeReturnedHealth(
            health = healthInFight,
            clippedHealth = clippedHealth,
            maxHealth = BOOSTED_MAX_HEALTH
        )
    }

    @Test
    fun GIVEN_boost_removed_on_entry_and_no_hit_WHEN_health_returned_THEN_health_is_kept() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 25.0,
            shouldRestoreHealth = false,
            shouldRemoveEffects = true
        )

        assertEquals(25.0, returned)
    }

    @Test
    fun GIVEN_boost_kept_and_no_restore_WHEN_health_returned_THEN_health_is_kept() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 25.0,
            shouldRestoreHealth = false,
            shouldRemoveEffects = false
        )

        assertEquals(25.0, returned)
    }

    @Test
    fun GIVEN_restore_and_boost_removed_WHEN_health_returned_THEN_health_is_restored_to_boosted_maximum() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 25.0,
            shouldRestoreHealth = true,
            shouldRemoveEffects = true
        )

        assertEquals(40.0, returned)
    }

    @Test
    fun GIVEN_restore_and_boost_kept_WHEN_health_returned_THEN_health_is_restored_to_boosted_maximum() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 25.0,
            shouldRestoreHealth = true,
            shouldRemoveEffects = false
        )

        assertEquals(40.0, returned)
    }

    @Test
    fun GIVEN_health_below_boosted_maximum_and_boost_kept_WHEN_health_returned_THEN_health_is_kept() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 30.0,
            shouldRestoreHealth = false,
            shouldRemoveEffects = false
        )

        assertEquals(30.0, returned)
    }

    @Test
    fun GIVEN_boost_removed_and_health_lowered_in_fight_WHEN_health_returned_THEN_only_lost_health_is_returned() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 25.0,
            shouldRestoreHealth = false,
            shouldRemoveEffects = true,
            fightHealth = 8.0
        )

        assertEquals(13.0, returned)
    }

    @Test
    fun GIVEN_boost_gained_only_in_fight_WHEN_health_returned_THEN_health_is_capped_at_lower_maximum() {
        val returned = computeReturnedHealth(
            health = 35.0,
            clippedHealth = 0.0,
            maxHealth = PLAIN_MAX_HEALTH
        )

        assertEquals(20.0, returned)
    }

    @Test
    fun GIVEN_no_boost_and_health_hit_in_fight_WHEN_health_returned_THEN_hit_health_is_kept() {
        val returned = computeReturnedHealth(
            health = 6.0,
            clippedHealth = computeClippedHealth(health = PLAIN_MAX_HEALTH, maxHealth = PLAIN_MAX_HEALTH),
            maxHealth = PLAIN_MAX_HEALTH
        )

        assertEquals(6.0, returned)
    }

    @Test
    fun GIVEN_entry_health_below_lower_maximum_and_boost_removed_WHEN_health_returned_THEN_health_is_kept() {
        val returned = returnedHealthAfterDuel(
            entryHealth = 12.0,
            shouldRestoreHealth = false,
            shouldRemoveEffects = true
        )

        assertEquals(12.0, returned)
    }

    private companion object {
        const val BOOSTED_MAX_HEALTH = 40.0
        const val PLAIN_MAX_HEALTH = 20.0
    }
}
