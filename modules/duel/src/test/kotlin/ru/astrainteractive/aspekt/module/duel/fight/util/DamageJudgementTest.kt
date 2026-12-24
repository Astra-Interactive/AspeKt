@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testDamage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class DamageJudgementTest {
    private val activeFight = testFight(stage = FightStage.Active(endsAt = testInstant + 300.seconds))
    private val countdownFight = testFight(stage = FightStage.Countdown(endsAt = testInstant, announcedSeconds = null))
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_below_health_THEN_damage_passes() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = secondPlayerId), amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_with_amount_equal_to_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = secondPlayerId), amount = 10.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_opponent_hits_with_amount_above_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = secondPlayerId), amount = 12.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_fighter_hits_himself_THEN_damage_passes() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = firstPlayerId), amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_outsider_hits_above_health_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = thirdPlayerId), amount = 12.0)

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
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = secondPlayerId), amount = 4.0)

        val verdict = judgeDamage(fight = countdownFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_finished_fight_WHEN_opponent_hits_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Player(id = secondPlayerId), amount = 4.0)

        val verdict = judgeDamage(fight = finishedFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }
}
