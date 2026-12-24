@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class FightLeaveTest {
    private val countdownStage = FightStage.Countdown(endsAt = testInstant + 5.seconds, announcedSeconds = null)
    private val activeStage = FightStage.Active(endsAt = testInstant + 300.seconds)
    private val secondWinsOverFirst = FightStage.Finished(
        FightOutcome.Victory(winner = secondPlayerId, loser = firstPlayerId)
    )

    private fun rulesWithQuitOutcome(quitOutcome: DuelConfiguration.Countdown.QuitOutcome): DuelConfiguration {
        return DuelConfiguration(countdown = DuelConfiguration.Countdown(quitOutcome = quitOutcome))
    }

    @Test
    fun GIVEN_countdown_and_defeat_quit_outcome_WHEN_fighter_leaves_THEN_opponent_wins() {
        val fight = testFight(
            stage = countdownStage,
            rules = rulesWithQuitOutcome(DuelConfiguration.Countdown.QuitOutcome.DEFEAT)
        )

        val left = fight.leave(firstPlayerId)

        assertEquals(secondWinsOverFirst, left.stage)
    }

    @Test
    fun GIVEN_countdown_and_no_result_quit_outcome_WHEN_fighter_leaves_THEN_no_result() {
        val fight = testFight(
            stage = countdownStage,
            rules = rulesWithQuitOutcome(DuelConfiguration.Countdown.QuitOutcome.NO_RESULT)
        )

        val left = fight.leave(firstPlayerId)

        assertEquals(FightStage.Finished(FightOutcome.NoResult), left.stage)
    }

    @Test
    fun GIVEN_active_fight_and_no_result_quit_outcome_WHEN_fighter_leaves_THEN_opponent_still_wins() {
        val fight = testFight(
            stage = activeStage,
            rules = rulesWithQuitOutcome(DuelConfiguration.Countdown.QuitOutcome.NO_RESULT)
        )

        val left = fight.leave(firstPlayerId)

        assertEquals(secondWinsOverFirst, left.stage)
    }
}
