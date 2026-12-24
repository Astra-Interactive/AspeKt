@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.MoveVerdict
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class MoveJudgementTest {
    private val activeStage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)
    private val countdownStage = FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null)
    private val activeFight = testFight(stage = activeStage)
    private val defeatFight = testFight(
        stage = activeStage,
        rules = DuelConfiguration(
            bounds = DuelConfiguration.Bounds(behaviour = DuelConfiguration.Bounds.Behaviour.DEFEAT)
        )
    )
    private val countdownFight = testFight(stage = countdownStage)
    private val movableCountdownFight = testFight(
        stage = countdownStage,
        rules = DuelConfiguration(countdown = DuelConfiguration.Countdown(canMove = true))
    )
    private val inside = testLocation(
        x = 3.0,
        y = 61.0,
        z = 5.0
    )
    private val shifted = testLocation(
        x = 4.0,
        y = 61.0,
        z = 5.0
    )
    private val lowered = testLocation(
        x = 3.0,
        y = 60.0,
        z = 5.0
    )
    private val sidewaysOutside = testLocation(
        x = 12.0,
        y = 61.0,
        z = 5.0
    )
    private val belowFloor = testLocation(
        x = 3.0,
        y = 50.0,
        z = 5.0
    )

    @Test
    fun GIVEN_wall_WHEN_player_moves_inside_THEN_move_passes() {
        val verdict = judgeMove(
            fight = activeFight,
            from = inside,
            to = shifted
        )

        assertEquals(MoveVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_wall_WHEN_player_moves_sideways_outside_THEN_move_is_cancelled() {
        val verdict = judgeMove(
            fight = activeFight,
            from = inside,
            to = sidewaysOutside
        )

        assertEquals(MoveVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_wall_WHEN_player_falls_below_the_floor_THEN_move_passes_for_the_fight_to_return_him() {
        val verdict = judgeMove(
            fight = activeFight,
            from = inside,
            to = belowFloor
        )

        assertEquals(MoveVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_defeat_bounds_WHEN_player_moves_outside_THEN_he_is_defeated() {
        val verdict = judgeMove(
            fight = defeatFight,
            from = inside,
            to = sidewaysOutside
        )

        assertEquals(MoveVerdict.DEFEAT, verdict)
    }

    @Test
    fun GIVEN_countdown_without_move_WHEN_player_shifts_horizontally_THEN_move_is_cancelled() {
        val verdict = judgeMove(
            fight = countdownFight,
            from = inside,
            to = shifted
        )

        assertEquals(MoveVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_countdown_without_move_WHEN_player_only_falls_THEN_move_passes() {
        val verdict = judgeMove(
            fight = countdownFight,
            from = inside,
            to = lowered
        )

        assertEquals(MoveVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_countdown_without_move_WHEN_player_stands_still_THEN_move_passes() {
        val verdict = judgeMove(
            fight = countdownFight,
            from = inside,
            to = inside
        )

        assertEquals(MoveVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_countdown_with_move_allowed_WHEN_player_shifts_inside_THEN_move_passes() {
        val verdict = judgeMove(
            fight = movableCountdownFight,
            from = inside,
            to = shifted
        )

        assertEquals(MoveVerdict.PASS, verdict)
    }

    private companion object {
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
