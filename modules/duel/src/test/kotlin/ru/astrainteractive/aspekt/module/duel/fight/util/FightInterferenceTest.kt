@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FightInterferenceTest {
    private val activeFight = testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    private fun countdownFight(canUseItems: Boolean): Fight {
        return testFight(
            stage = FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null),
            rules = DuelConfiguration(countdown = DuelConfiguration.Countdown(canUseItems = canUseItems))
        )
    }

    @Test
    fun GIVEN_countdown_with_items_allowed_WHEN_fighter_uses_own_item_THEN_it_is_not_interference() {
        val fight = countdownFight(canUseItems = true)

        val isInterference = fight.isInterference(sourceId = FIRST_PLAYER_ID, targetId = FIRST_PLAYER_ID)

        assertFalse(isInterference)
    }

    @Test
    fun GIVEN_countdown_with_items_allowed_WHEN_opponent_or_third_player_uses_item_THEN_it_is_interference() {
        val fight = countdownFight(canUseItems = true)

        assertTrue(fight.isInterference(sourceId = SECOND_PLAYER_ID, targetId = FIRST_PLAYER_ID))
        assertTrue(fight.isInterference(sourceId = THIRD_PLAYER_ID, targetId = FIRST_PLAYER_ID))
    }

    @Test
    fun GIVEN_countdown_with_items_forbidden_WHEN_fighter_uses_own_item_THEN_it_is_interference() {
        val fight = countdownFight(canUseItems = false)

        val isInterference = fight.isInterference(sourceId = FIRST_PLAYER_ID, targetId = FIRST_PLAYER_ID)

        assertTrue(isInterference)
    }

    @Test
    fun GIVEN_active_fight_WHEN_own_or_opponent_item_is_used_THEN_it_is_not_interference() {
        assertFalse(activeFight.isInterference(sourceId = FIRST_PLAYER_ID, targetId = FIRST_PLAYER_ID))
        assertFalse(activeFight.isInterference(sourceId = SECOND_PLAYER_ID, targetId = FIRST_PLAYER_ID))
    }

    @Test
    fun GIVEN_active_fight_WHEN_third_player_or_no_source_uses_item_THEN_it_is_interference() {
        assertTrue(activeFight.isInterference(sourceId = THIRD_PLAYER_ID, targetId = FIRST_PLAYER_ID))
        assertTrue(activeFight.isInterference(sourceId = null, targetId = FIRST_PLAYER_ID))
    }

    @Test
    fun GIVEN_finished_fight_WHEN_any_item_is_used_THEN_it_is_interference() {
        assertTrue(finishedFight.isInterference(sourceId = FIRST_PLAYER_ID, targetId = FIRST_PLAYER_ID))
        assertTrue(finishedFight.isInterference(sourceId = SECOND_PLAYER_ID, targetId = FIRST_PLAYER_ID))
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
