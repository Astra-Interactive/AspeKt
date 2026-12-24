package ru.astrainteractive.aspekt.module.duel.fight.event

import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent
import kotlinx.coroutines.CoroutineScope
import org.bukkit.entity.Entity
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.AreaEffectCloudApplyEvent
import org.bukkit.event.entity.EntityCombustByBlockEvent
import org.bukkit.event.entity.EntityCombustByEntityEvent
import org.bukkit.event.entity.PotionSplashEvent
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.findSourceId
import ru.astrainteractive.aspekt.module.duel.fight.util.isCausePassing
import ru.astrainteractive.aspekt.module.duel.fight.util.isInterference
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightInterferenceListener(
    private val fightCache: FightCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightInterferenceListener"
) {

    private fun isForbidden(source: Entity, target: Entity): Boolean {
        val targetId = PlayerId(target.uniqueId)
        val fight = fightCache.findByFighter(targetId) ?: return false
        return fight.isInterference(sourceId = source.findSourceId(), targetId = targetId)
    }

    private fun onSplash(event: PotionSplashEvent) {
        event.affectedEntities
            .filter { entity -> isForbidden(source = event.entity, target = entity) }
            .forEach { entity -> event.setIntensity(entity, 0.0) }
    }

    private fun onCloudApply(event: AreaEffectCloudApplyEvent) {
        event.affectedEntities.removeIf { entity -> isForbidden(source = event.entity, target = entity) }
    }

    private fun onCombustByEntity(event: EntityCombustByEntityEvent) {
        if (isForbidden(source = event.combuster, target = event.entity)) event.isCancelled = true
    }

    private fun onCombustByBlock(event: EntityCombustByBlockEvent) {
        val fight = fightCache.findByFighter(PlayerId(event.entity.uniqueId)) ?: return
        if (BURNING_CAUSES.none(fight::isCausePassing)) event.isCancelled = true
    }

    private fun onFish(event: PlayerFishEvent) {
        val caught = event.caught ?: return
        if (isForbidden(source = event.player, target = caught)) event.isCancelled = true
    }

    private fun onPush(event: EntityPushedByEntityAttackEvent) {
        if (isForbidden(source = event.pushedBy, target = event.entity)) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PotionSplashEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onSplash
        )
        launchHandler(
            eventClass = AreaEffectCloudApplyEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onCloudApply
        )
        launchHandler(
            eventClass = EntityCombustByEntityEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onCombustByEntity
        )
        launchHandler(
            eventClass = EntityCombustByBlockEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onCombustByBlock
        )
        launchHandler(
            eventClass = PlayerFishEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onFish
        )
        launchHandler(
            eventClass = EntityPushedByEntityAttackEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onPush
        )
    }

    companion object {
        private val BURNING_CAUSES = setOf(DuelConfiguration.Damage.Cause.FIRE, DuelConfiguration.Damage.Cause.LAVA)
    }
}
