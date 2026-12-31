@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FightLeaveTest {
    private val countdownStage = FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null)
    private val activeStage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)
    private val secondWinsOverFirst = FightStage.Finished(
        FightOutcome.Victory(winner = SECOND_PLAYER_ID, loser = FIRST_PLAYER_ID)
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

        val left = fight.leave(FIRST_PLAYER_ID, TEST_INSTANT)

        assertEquals(secondWinsOverFirst, left.stage)
    }

    @Test
    fun GIVEN_countdown_and_no_result_quit_outcome_WHEN_fighter_leaves_THEN_no_result() {
        val fight = testFight(
            stage = countdownStage,
            rules = rulesWithQuitOutcome(DuelConfiguration.Countdown.QuitOutcome.NO_RESULT)
        )

        val left = fight.leave(FIRST_PLAYER_ID, TEST_INSTANT)

        assertEquals(FightStage.Finished(FightOutcome.NoResult), left.stage)
    }

    @Test
    fun GIVEN_active_fight_and_no_result_quit_outcome_WHEN_fighter_leaves_THEN_opponent_still_wins() {
        val fight = testFight(
            stage = activeStage,
            rules = rulesWithQuitOutcome(DuelConfiguration.Countdown.QuitOutcome.NO_RESULT)
        )

        val left = fight.leave(FIRST_PLAYER_ID, TEST_INSTANT)

        assertEquals(secondWinsOverFirst, left.stage)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
