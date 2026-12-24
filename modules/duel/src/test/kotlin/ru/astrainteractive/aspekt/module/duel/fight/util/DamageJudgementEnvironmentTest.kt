@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testDamage
import ru.astrainteractive.aspekt.module.duel.testFight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DamageJudgementEnvironmentTest {
    private val activeFight = testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))

    @Test
    fun GIVEN_active_fight_WHEN_poison_below_health_THEN_damage_passes() {
        val origin = DuelDamage.Origin.Environment(cause = DuelConfiguration.Damage.Cause.POISON)
        val damage = testDamage(origin = origin, amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_poison_reaches_health_THEN_damage_is_lethal() {
        val origin = DuelDamage.Origin.Environment(cause = DuelConfiguration.Damage.Cause.POISON)
        val damage = testDamage(origin = origin, amount = 10.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_and_fall_not_in_passing_causes_WHEN_fall_hits_THEN_damage_is_cancelled() {
        val origin = DuelDamage.Origin.Environment(cause = DuelConfiguration.Damage.Cause.FALL)
        val damage = testDamage(origin = origin, amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_damage_has_no_known_cause_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Environment(cause = null), amount = 4.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_fall_added_to_passing_causes_WHEN_fall_hits_THEN_damage_passes() {
        val passingCauses = DuelConfiguration.Damage().passingCauses + DuelConfiguration.Damage.Cause.FALL
        val fight = testFight(
            stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds),
            rules = DuelConfiguration(damage = DuelConfiguration.Damage(passingCauses = passingCauses))
        )
        val origin = DuelDamage.Origin.Environment(cause = DuelConfiguration.Damage.Cause.FALL)
        val damage = testDamage(origin = origin, amount = 4.0)

        val verdict = judgeDamage(fight = fight, damage = damage)

        assertEquals(DamageVerdict.PASS, verdict)
    }

    private companion object {
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
