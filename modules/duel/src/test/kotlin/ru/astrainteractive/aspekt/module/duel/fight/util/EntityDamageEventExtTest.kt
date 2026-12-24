@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.entity.FallingBlock
import org.bukkit.entity.LightningStrike
import org.bukkit.entity.TNTPrimed
import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testDamage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class EntityDamageEventExtTest {
    @Test
    fun GIVEN_natural_lightning_WHEN_it_hits_THEN_origin_is_lightning_environment() {
        val lightning = fakeOf<LightningStrike>()

        val origin = damageEvent(cause = DamageCause.LIGHTNING, causingEntity = lightning).toOrigin()

        assertEquals(DuelDamage.Origin.Environment(DuelConfiguration.Damage.Cause.LIGHTNING), origin)
    }

    @Test
    fun GIVEN_lightning_caused_by_a_player_WHEN_it_hits_THEN_origin_is_that_player() {
        val answers = buildMap<String, Any?> { put("getCausingPlayer", playerOf(FIRST_PLAYER_ID)) }
        val lightning = fakeOf<LightningStrike>(answers = answers)

        val origin = damageEvent(cause = DamageCause.LIGHTNING, causingEntity = lightning).toOrigin()

        assertEquals(DuelDamage.Origin.Player(id = FIRST_PLAYER_ID), origin)
    }

    @Test
    fun GIVEN_tnt_without_source_WHEN_it_explodes_THEN_origin_is_block_explosion_environment() {
        val tnt = fakeOf<TNTPrimed>()

        val origin = damageEvent(cause = DamageCause.BLOCK_EXPLOSION, causingEntity = tnt).toOrigin()

        assertEquals(DuelDamage.Origin.Environment(DuelConfiguration.Damage.Cause.BLOCK_EXPLOSION), origin)
    }

    @Test
    fun GIVEN_tnt_lit_by_third_player_WHEN_it_explodes_THEN_origin_is_that_player() {
        val answers = buildMap<String, Any?> { put("getSource", playerOf(THIRD_PLAYER_ID)) }
        val tnt = fakeOf<TNTPrimed>(answers = answers)

        val origin = damageEvent(cause = DamageCause.BLOCK_EXPLOSION, causingEntity = tnt).toOrigin()

        assertEquals(DuelDamage.Origin.Player(id = THIRD_PLAYER_ID), origin)
    }

    @Test
    fun GIVEN_tnt_from_third_player_WHEN_judged_in_fight_THEN_cancelled_even_if_block_explosion_passes() {
        val answers = buildMap<String, Any?> { put("getSource", playerOf(THIRD_PLAYER_ID)) }
        val tnt = fakeOf<TNTPrimed>(answers = answers)
        val origin = damageEvent(cause = DamageCause.BLOCK_EXPLOSION, causingEntity = tnt).toOrigin()
        val passingCauses = DuelConfiguration.Damage().passingCauses + DuelConfiguration.Damage.Cause.BLOCK_EXPLOSION
        val fight = testFight(
            stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds),
            rules = DuelConfiguration(damage = DuelConfiguration.Damage(passingCauses = passingCauses))
        )

        val verdict = judgeDamage(fight = fight, damage = testDamage(origin = origin, amount = 4.0))

        assertEquals(DamageVerdict.CANCEL, verdict)
    }

    @Test
    fun GIVEN_falling_block_WHEN_it_hits_THEN_origin_is_environment_without_cause() {
        val fallingBlock = fakeOf<FallingBlock>()

        val origin = entityDamageEvent(
            damager = fallingBlock,
            cause = DamageCause.FALLING_BLOCK,
            causingEntity = fallingBlock
        ).toOrigin()

        assertEquals(DuelDamage.Origin.Environment(cause = null), origin)
    }

    @Test
    fun GIVEN_void_damage_from_a_player_WHEN_it_hits_THEN_origin_is_unstoppable() {
        val player = playerOf(FIRST_PLAYER_ID)

        val origin = entityDamageEvent(
            damager = player,
            cause = DamageCause.VOID,
            causingEntity = player
        ).toOrigin()

        assertEquals(DuelDamage.Origin.Unstoppable, origin)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
