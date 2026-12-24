package ru.astrainteractive.aspekt.module.duel.fight.event

import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent
import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.AreaEffectCloudApplyEvent
import org.bukkit.event.entity.EntityCombustByBlockEvent
import org.bukkit.event.entity.EntityCombustByEntityEvent
import org.bukkit.event.entity.PotionSplashEvent
import org.bukkit.event.player.PlayerFishEvent
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.findSourceId
import ru.astrainteractive.aspekt.module.duel.fight.util.isCausePassing
import ru.astrainteractive.aspekt.module.duel.fight.util.isInterference
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightInterferenceListener(private val fightCache: FightCache) : EventListener {

    private fun isForbidden(source: Entity, target: Entity): Boolean {
        val targetId = PlayerId(target.uniqueId)
        val fight = fightCache.findByFighter(targetId) ?: return false
        return fight.isInterference(sourceId = source.findSourceId(), targetId = targetId)
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onSplash(event: PotionSplashEvent) {
        event.affectedEntities
            .filter { entity -> isForbidden(source = event.entity, target = entity) }
            .forEach { entity -> event.setIntensity(entity, 0.0) }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onCloudApply(event: AreaEffectCloudApplyEvent) {
        event.affectedEntities.removeIf { entity -> isForbidden(source = event.entity, target = entity) }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onCombustByEntity(event: EntityCombustByEntityEvent) {
        if (isForbidden(source = event.combuster, target = event.entity)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onCombustByBlock(event: EntityCombustByBlockEvent) {
        val fight = fightCache.findByFighter(PlayerId(event.entity.uniqueId)) ?: return
        if (BURNING_CAUSES.none(fight::isCausePassing)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onFish(event: PlayerFishEvent) {
        val caught = event.caught ?: return
        if (isForbidden(source = event.player, target = caught)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPush(event: EntityPushedByEntityAttackEvent) {
        if (isForbidden(source = event.pushedBy, target = event.entity)) event.isCancelled = true
    }

    companion object {
        private val BURNING_CAUSES = setOf(DuelConfiguration.Damage.Cause.FIRE, DuelConfiguration.Damage.Cause.LAVA)
    }
}
