@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FightConcedeTest {
    private val countdownStage = FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null)
    private val activeStage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)
    private val secondWinsOverFirst = FightStage.Finished(
        FightOutcome.Victory(winner = SECOND_PLAYER_ID, loser = FIRST_PLAYER_ID)
    )
    private val firstWinsOverSecond = FightStage.Finished(
        FightOutcome.Victory(winner = FIRST_PLAYER_ID, loser = SECOND_PLAYER_ID)
    )

    @Test
    fun GIVEN_countdown_WHEN_fighter_concedes_THEN_opponent_wins() {
        val fight = testFight(stage = countdownStage)

        val conceded = fight.concede(loser = FIRST_PLAYER_ID)

        assertEquals(secondWinsOverFirst, conceded.stage)
    }

    @Test
    fun GIVEN_active_fight_WHEN_fighter_concedes_THEN_opponent_wins() {
        val fight = testFight(stage = activeStage)

        val conceded = fight.concede(loser = FIRST_PLAYER_ID)

        assertEquals(secondWinsOverFirst, conceded.stage)
    }

    @Test
    fun GIVEN_active_fight_WHEN_outsider_concedes_THEN_fight_is_unchanged() {
        val fight = testFight(stage = activeStage)

        val conceded = fight.concede(loser = THIRD_PLAYER_ID)

        assertEquals(fight, conceded)
    }

    @Test
    fun GIVEN_draw_is_already_the_outcome_WHEN_fighter_concedes_THEN_draw_is_kept() {
        val drawn = testFight(stage = activeStage).finish(FightOutcome.Draw)

        val conceded = drawn.concede(loser = FIRST_PLAYER_ID)

        assertEquals(FightStage.Finished(FightOutcome.Draw), conceded.stage)
    }

    @Test
    fun GIVEN_victory_is_already_the_outcome_WHEN_opponent_of_winner_concedes_THEN_first_victory_is_kept() {
        val won = testFight(stage = firstWinsOverSecond)

        val conceded = won.concede(loser = FIRST_PLAYER_ID)

        assertEquals(firstWinsOverSecond, conceded.stage)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
