@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightHealth
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class FightAdvanceTest {
    private val timeLimitEnd = testInstant + 300.seconds
    private val equalHealth = FightHealth(first = 10.0, second = 10.0)
    private val healthierWinsRules = DuelConfiguration(
        timeLimit = DuelConfiguration.TimeLimit(outcome = DuelConfiguration.TimeLimit.Outcome.HEALTHIER_WINS)
    )

    @Test
    fun GIVEN_countdown_with_4_2_seconds_left_WHEN_advanced_THEN_announces_5_seconds() {
        val endsAt = testInstant + 4200.milliseconds
        val fight = testFight(stage = FightStage.Countdown(endsAt = endsAt, announcedSeconds = null))

        val advanced = fight.advance(now = testInstant, health = equalHealth)

        assertEquals(FightStage.Countdown(endsAt = endsAt, announcedSeconds = 5), advanced.stage)
    }

    @Test
    fun GIVEN_countdown_reached_its_end_WHEN_advanced_THEN_fight_is_active_until_time_limit() {
        val fight = testFight(stage = FightStage.Countdown(endsAt = testInstant, announcedSeconds = null))

        val advanced = fight.advance(now = testInstant, health = equalHealth)

        assertEquals(FightStage.Active(endsAt = timeLimitEnd), advanced.stage)
    }

    @Test
    fun GIVEN_active_fight_before_time_limit_WHEN_advanced_THEN_fight_is_unchanged() {
        val fight = testFight(stage = FightStage.Active(endsAt = timeLimitEnd))

        val advanced = fight.advance(now = timeLimitEnd - 1.seconds, health = equalHealth)

        assertEquals(fight, advanced)
    }

    @Test
    fun GIVEN_time_limit_reached_with_draw_WHEN_advanced_THEN_draw_whatever_the_health() {
        val fight = testFight(stage = FightStage.Active(endsAt = timeLimitEnd))

        val advanced = fight.advance(now = timeLimitEnd, health = FightHealth(first = 20.0, second = 5.0))

        assertEquals(FightStage.Finished(FightOutcome.Draw), advanced.stage)
    }

    @Test
    fun GIVEN_time_limit_reached_with_healthier_wins_and_first_healthier_WHEN_advanced_THEN_first_wins() {
        val fight = testFight(stage = FightStage.Active(endsAt = timeLimitEnd), rules = healthierWinsRules)

        val advanced = fight.advance(now = timeLimitEnd, health = FightHealth(first = 20.0, second = 5.0))

        val expected = FightOutcome.Victory(winner = firstPlayerId, loser = secondPlayerId)
        assertEquals(FightStage.Finished(expected), advanced.stage)
    }

    @Test
    fun GIVEN_time_limit_reached_with_healthier_wins_and_second_healthier_WHEN_advanced_THEN_second_wins() {
        val fight = testFight(stage = FightStage.Active(endsAt = timeLimitEnd), rules = healthierWinsRules)

        val advanced = fight.advance(now = timeLimitEnd, health = FightHealth(first = 5.0, second = 20.0))

        val expected = FightOutcome.Victory(winner = secondPlayerId, loser = firstPlayerId)
        assertEquals(FightStage.Finished(expected), advanced.stage)
    }

    @Test
    fun GIVEN_time_limit_reached_with_healthier_wins_and_equal_health_WHEN_advanced_THEN_draw() {
        val fight = testFight(stage = FightStage.Active(endsAt = timeLimitEnd), rules = healthierWinsRules)

        val advanced = fight.advance(now = timeLimitEnd, health = equalHealth)

        assertEquals(FightStage.Finished(FightOutcome.Draw), advanced.stage)
    }

    @Test
    fun GIVEN_finished_fight_WHEN_advanced_THEN_fight_is_unchanged() {
        val fight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

        val advanced = fight.advance(now = timeLimitEnd, health = equalHealth)

        assertEquals(fight, advanced)
    }
}
