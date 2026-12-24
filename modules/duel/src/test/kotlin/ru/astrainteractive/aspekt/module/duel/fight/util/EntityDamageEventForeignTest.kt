@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.entity.Arrow
import org.bukkit.entity.Evoker
import org.bukkit.entity.EvokerFangs
import org.bukkit.entity.Skeleton
import org.bukkit.entity.ThrownPotion
import org.bukkit.entity.Witch
import org.bukkit.entity.Zombie
import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import kotlin.test.Test
import kotlin.test.assertEquals

class EntityDamageEventForeignTest {
    @Test
    fun GIVEN_mob_melee_hit_WHEN_it_hits_THEN_origin_is_foreign() {
        val zombie = fakeOf<Zombie>()

        val origin = entityDamageEvent(
            damager = zombie,
            cause = DamageCause.ENTITY_ATTACK,
            causingEntity = zombie
        ).toOrigin()

        assertEquals(DuelDamage.Origin.Foreign, origin)
    }

    @Test
    fun GIVEN_arrow_shot_by_mob_WHEN_it_hits_THEN_origin_is_foreign() {
        val skeleton = fakeOf<Skeleton>()
        val answers = buildMap<String, Any?> { put("getShooter", skeleton) }
        val arrow = fakeOf<Arrow>(answers = answers)

        val origin = entityDamageEvent(
            damager = arrow,
            cause = DamageCause.PROJECTILE,
            causingEntity = arrow
        ).toOrigin()

        assertEquals(DuelDamage.Origin.Foreign, origin)
    }

    @Test
    fun GIVEN_splash_potion_thrown_by_witch_with_magic_WHEN_it_hits_THEN_origin_is_foreign() {
        val witch = fakeOf<Witch>()
        val answers = buildMap<String, Any?> { put("getShooter", witch) }
        val potion = fakeOf<ThrownPotion>(answers = answers)

        val origin = damageEvent(cause = DamageCause.MAGIC, causingEntity = potion).toOrigin()

        assertEquals(DuelDamage.Origin.Foreign, origin)
    }

    @Test
    fun GIVEN_evoker_fangs_with_owner_and_magic_WHEN_they_hit_THEN_origin_is_foreign() {
        val evoker = fakeOf<Evoker>()
        val answers = buildMap<String, Any?> { put("getOwner", evoker) }
        val fangs = fakeOf<EvokerFangs>(answers = answers)

        val origin = damageEvent(cause = DamageCause.MAGIC, causingEntity = fangs).toOrigin()

        assertEquals(DuelDamage.Origin.Foreign, origin)
    }
}
