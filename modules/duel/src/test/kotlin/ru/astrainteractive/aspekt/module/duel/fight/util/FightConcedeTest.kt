@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class FightConcedeTest {
    private val countdownStage = FightStage.Countdown(endsAt = testInstant + 5.seconds, announcedSeconds = null)
    private val activeStage = FightStage.Active(endsAt = testInstant + 300.seconds)
    private val secondWinsOverFirst = FightStage.Finished(
        FightOutcome.Victory(winner = secondPlayerId, loser = firstPlayerId)
    )
    private val firstWinsOverSecond = FightStage.Finished(
        FightOutcome.Victory(winner = firstPlayerId, loser = secondPlayerId)
    )

    @Test
    fun GIVEN_countdown_WHEN_fighter_concedes_THEN_opponent_wins() {
        val fight = testFight(stage = countdownStage)

        val conceded = fight.concede(loser = firstPlayerId)

        assertEquals(secondWinsOverFirst, conceded.stage)
    }

    @Test
    fun GIVEN_active_fight_WHEN_fighter_concedes_THEN_opponent_wins() {
        val fight = testFight(stage = activeStage)

        val conceded = fight.concede(loser = firstPlayerId)

        assertEquals(secondWinsOverFirst, conceded.stage)
    }

    @Test
    fun GIVEN_active_fight_WHEN_outsider_concedes_THEN_fight_is_unchanged() {
        val fight = testFight(stage = activeStage)

        val conceded = fight.concede(loser = thirdPlayerId)

        assertEquals(fight, conceded)
    }

    @Test
    fun GIVEN_draw_is_already_the_outcome_WHEN_fighter_concedes_THEN_draw_is_kept() {
        val drawn = testFight(stage = activeStage).finish(FightOutcome.Draw)

        val conceded = drawn.concede(loser = firstPlayerId)

        assertEquals(FightStage.Finished(FightOutcome.Draw), conceded.stage)
    }

    @Test
    fun GIVEN_victory_is_already_the_outcome_WHEN_opponent_of_winner_concedes_THEN_first_victory_is_kept() {
        val won = testFight(stage = firstWinsOverSecond)

        val conceded = won.concede(loser = firstPlayerId)

        assertEquals(firstWinsOverSecond, conceded.stage)
    }
}
