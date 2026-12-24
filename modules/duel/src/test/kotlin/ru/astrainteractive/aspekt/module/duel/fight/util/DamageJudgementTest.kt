@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testDamage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DamageJudgementTest {
    private val activeFight = testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    private val countdownFight = testFight(stage = FightStage.Countdown(endsAt = TEST_INSTANT, announcedSeconds = null))
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_below_health_THEN_damage_passes() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = SECOND_PLAYER_ID), amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_with_amount_equal_to_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = SECOND_PLAYER_ID), amount = 10.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_with_amount_above_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = SECOND_PLAYER_ID), amount = 12.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_fighter_hits_himself_THEN_damage_passes() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = FIRST_PLAYER_ID), amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_outsider_hits_above_health_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = THIRD_PLAYER_ID), amount = 12.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_foreign_source_hits_above_health_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Foreign, amount = 12.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_countdown_WHEN_opponent_hits_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = SECOND_PLAYER_ID), amount = 4.0)

        val verdict = judgeDamage(fight = countdownFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_finished_fight_WHEN_opponent_hits_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = SECOND_PLAYER_ID), amount = 4.0)

        val verdict = judgeDamage(fight = finishedFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
