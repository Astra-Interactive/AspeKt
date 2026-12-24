@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testDamage
import ru.astrainteractive.aspekt.module.duel.testFight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DamageJudgementUnstoppableTest {
    private val countdownFight = testFight(stage = FightStage.Countdown(endsAt = TEST_INSTANT, announcedSeconds = null))
    private val activeFight = testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    @Test
    fun GIVEN_countdown_WHEN_unstoppable_damage_reaches_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Unstoppable, amount = 10.0)

        val verdict = judgeDamage(fight = countdownFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_active_fight_WHEN_unstoppable_damage_reaches_health_THEN_damage_is_lethal() {
        val damage = testDamage(origin = DuelDamage.Origin.Unstoppable, amount = 10.0)

        val verdict = judgeDamage(fight = activeFight, damage = damage)

        assertEquals(DamageVerdict.LETHAL, verdict)
    }

    @Test
    fun GIVEN_finished_fight_WHEN_unstoppable_damage_arrives_THEN_damage_is_cancelled() {
        val damage = testDamage(origin = DuelDamage.Origin.Unstoppable, amount = 10.0)

        val verdict = judgeDamage(fight = finishedFight, damage = damage)

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    private companion object {
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
