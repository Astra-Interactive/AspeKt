@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class FightInterferenceTest {
    private val activeFight = testFight(stage = FightStage.Active(endsAt = testInstant + 300.seconds))
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    private fun countdownFight(canUseItems: Boolean): Fight {
        return testFight(
            stage = FightStage.Countdown(endsAt = testInstant + 5.seconds, announcedSeconds = null),
            rules = DuelConfiguration(countdown = DuelConfiguration.Countdown(canUseItems = canUseItems))
        )
    }

    @Test
    fun GIVEN_countdown_with_items_allowed_WHEN_fighter_uses_own_item_THEN_it_is_not_interference() {
        val fight = countdownFight(canUseItems = true)

        val isInterference = fight.isInterference(sourceId = firstPlayerId, targetId = firstPlayerId)

        assertFalse(isInterference)
    }

    @Test
    fun GIVEN_countdown_with_items_allowed_WHEN_opponent_or_third_player_uses_item_THEN_it_is_interference() {
        val fight = countdownFight(canUseItems = true)

        assertTrue(fight.isInterference(sourceId = secondPlayerId, targetId = firstPlayerId))
        assertTrue(fight.isInterference(sourceId = thirdPlayerId, targetId = firstPlayerId))
    }

    @Test
    fun GIVEN_countdown_with_items_forbidden_WHEN_fighter_uses_own_item_THEN_it_is_interference() {
        val fight = countdownFight(canUseItems = false)

        val isInterference = fight.isInterference(sourceId = firstPlayerId, targetId = firstPlayerId)

        assertTrue(isInterference)
    }

    @Test
    fun GIVEN_active_fight_WHEN_own_or_opponent_item_is_used_THEN_it_is_not_interference() {
        assertFalse(activeFight.isInterference(sourceId = firstPlayerId, targetId = firstPlayerId))
        assertFalse(activeFight.isInterference(sourceId = secondPlayerId, targetId = firstPlayerId))
    }

    @Test
    fun GIVEN_active_fight_WHEN_third_player_or_no_source_uses_item_THEN_it_is_interference() {
        assertTrue(activeFight.isInterference(sourceId = thirdPlayerId, targetId = firstPlayerId))
        assertTrue(activeFight.isInterference(sourceId = null, targetId = firstPlayerId))
    }

    @Test
    fun GIVEN_finished_fight_WHEN_any_item_is_used_THEN_it_is_interference() {
        assertTrue(finishedFight.isInterference(sourceId = firstPlayerId, targetId = firstPlayerId))
        assertTrue(finishedFight.isInterference(sourceId = secondPlayerId, targetId = firstPlayerId))
    }
}
