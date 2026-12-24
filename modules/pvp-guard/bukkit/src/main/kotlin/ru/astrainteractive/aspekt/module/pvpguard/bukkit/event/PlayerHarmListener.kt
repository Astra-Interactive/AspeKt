package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent
import kotlinx.coroutines.CoroutineScope
import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.AreaEffectCloudApplyEvent
import org.bukkit.event.entity.EntityCombustByEntityEvent
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.PotionSplashEvent
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.plugin.Plugin
import org.bukkit.potion.PotionEffect
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PlayerHarm
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.CheckHarmForbiddenUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.FindCulpritUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.isHarmful
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.selectHarmSource
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.selectHarmSources
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.selectPlayersAboard
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.toHarmOrigin
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class PlayerHarmListener(
    private val checkHarmForbiddenUseCase: CheckHarmForbiddenUseCase,
    private val findCulpritUseCase: FindCulpritUseCase,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-PvpGuard"
) {

    private fun isForbidden(source: HarmSource, culprit: Entity, victim: Player): Boolean {
        val attackerId = findCulpritUseCase.invoke(culprit.toHarmOrigin(), Bukkit.getCurrentTick()) ?: return false
        val harm = PlayerHarm(
            source = source,
            attackerId = attackerId,
            victimId = PlayerId(victim.uniqueId)
        )
        if (!checkHarmForbiddenUseCase.invoke(harm)) return false
        val attacker = Bukkit.getOfflinePlayer(attackerId.uuid)
        return attacker.isOnline || attacker.hasPlayedBefore()
    }

    private fun onAttack(event: PrePlayerAttackEntityEvent) {
        val victim = event.attacked.tryCast<Player>() ?: return
        val isForbidden = isForbidden(
            source = HarmSource.MELEE,
            culprit = event.player,
            victim = victim
        )
        if (isForbidden) event.isCancelled = true
    }

    private fun onDamage(event: EntityDamageByEntityEvent) {
        val victim = event.entity.tryCast<Player>() ?: return
        val isForbidden = isForbidden(
            source = event.selectHarmSource(),
            culprit = event.damageSource.causingEntity ?: event.damager,
            victim = victim
        )
        if (isForbidden) event.isCancelled = true
    }

    private fun onCombust(event: EntityCombustByEntityEvent) {
        val victim = event.entity.tryCast<Player>() ?: return
        val isForbidden = isForbidden(
            source = HarmSource.FIRE,
            culprit = event.combuster,
            victim = victim
        )
        if (isForbidden) event.isCancelled = true
    }

    private fun onPotionSplash(event: PotionSplashEvent) {
        if (event.potion.effects.none(PotionEffect::isHarmful)) return
        event.affectedEntities
            .filterIsInstance<Player>()
            .filter { victim ->
                isForbidden(
                    source = HarmSource.POTION,
                    culprit = event.potion,
                    victim = victim
                )
            }
            .forEach { victim -> event.setIntensity(victim, 0.0) }
    }

    private fun onCloudApply(event: AreaEffectCloudApplyEvent) {
        val cloud = event.entity
        val effects = cloud.basePotionType?.potionEffects.orEmpty() + cloud.customEffects
        if (effects.none(PotionEffect::isHarmful)) return
        val protectedPlayers = event.affectedEntities
            .filterIsInstance<Player>()
            .filter { victim ->
                isForbidden(
                    source = HarmSource.POTION,
                    culprit = cloud,
                    victim = victim
                )
            }
        event.affectedEntities.removeAll(protectedPlayers)
    }

    private fun onFish(event: PlayerFishEvent) {
        val caught = event.caught ?: return
        if (event.state != PlayerFishEvent.State.CAUGHT_ENTITY) return
        val isForbidden = caught.selectPlayersAboard().any { victim ->
            isForbidden(
                source = HarmSource.FISHING_ROD,
                culprit = event.player,
                victim = victim
            )
        }
        if (isForbidden) event.hook.hookedEntity = null
    }

    private fun onPush(event: EntityPushedByEntityAttackEvent) {
        val victims = event.entity.selectPlayersAboard()
        val isForbidden = event.selectHarmSources().any { source ->
            victims.any { victim ->
                isForbidden(
                    source = source,
                    culprit = event.pushedBy,
                    victim = victim
                )
            }
        }
        if (isForbidden) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PrePlayerAttackEntityEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onAttack
        )
        launchHandler(
            eventClass = EntityDamageByEntityEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onDamage
        )
        launchHandler(
            eventClass = EntityCombustByEntityEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onCombust
        )
        launchHandler(
            eventClass = PotionSplashEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onPotionSplash
        )
        launchHandler(
            eventClass = AreaEffectCloudApplyEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onCloudApply
        )
        launchHandler(
            eventClass = PlayerFishEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onFish
        )
        launchHandler(
            eventClass = EntityPushedByEntityAttackEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onPush
        )
    }
}
