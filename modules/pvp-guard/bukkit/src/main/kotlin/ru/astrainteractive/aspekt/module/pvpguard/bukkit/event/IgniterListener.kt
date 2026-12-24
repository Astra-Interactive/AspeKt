package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import com.destroystokyo.paper.event.entity.CreeperIgniteEvent
import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent
import kotlinx.coroutines.CoroutineScope
import org.bukkit.Bukkit
import org.bukkit.entity.EnderCrystal
import org.bukkit.entity.TNTPrimed
import org.bukkit.entity.minecart.ExplosiveMinecart
import org.bukkit.event.EventPriority
import org.bukkit.event.block.TNTPrimeEvent
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.entity.ProjectileHitEvent
import org.bukkit.event.vehicle.VehicleDestroyEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.CrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.IgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.TntPrimingCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.CrystalHit
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.EntityId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.TntPriming
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.FindCulpritUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.findHarmOrigin
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.isExplosion
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.toHarmOrigin
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class IgniterListener(
    private val findCulpritUseCase: FindCulpritUseCase,
    private val igniterCache: IgniterCache,
    private val tntPrimingCache: TntPrimingCache,
    private val crystalHitCache: CrystalHitCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-PvpGuard"
) {

    private fun findCulprit(origin: HarmOrigin?): PlayerId? {
        if (origin == null) return null
        return findCulpritUseCase.invoke(origin, Bukkit.getCurrentTick())
    }

    private fun onTntPrime(event: TNTPrimeEvent) {
        val priming = TntPriming(igniterId = findCulprit(event.findHarmOrigin()), tick = Bukkit.getCurrentTick())
        tntPrimingCache.saveLast(priming)
    }

    private fun onTntAppear(event: EntityAddToWorldEvent) {
        val tnt = event.entity.tryCast<TNTPrimed>() ?: return
        val priming = tntPrimingCache.takeLast()?.takeIf { priming -> priming.tick == Bukkit.getCurrentTick() }
        val igniterId = findCulprit(tnt.toHarmOrigin()) ?: priming?.igniterId ?: return
        igniterCache.save(EntityId(tnt.uniqueId), igniterId)
    }

    private fun onCreeperIgnite(event: CreeperIgniteEvent) {
        val igniterId = findCulprit(event.entity.toHarmOrigin()) ?: return
        igniterCache.save(EntityId(event.entity.uniqueId), igniterId)
    }

    private fun onCrystalHit(event: EntityDamageByEntityEvent) {
        val crystal = event.entity.tryCast<EnderCrystal>() ?: return
        if (event.damageSource.isExplosion()) return
        val playerId = findCulprit(event.damageSource.findHarmOrigin()) ?: return
        val hit = CrystalHit(
            crystalId = EntityId(crystal.uniqueId),
            playerId = playerId,
            tick = Bukkit.getCurrentTick()
        )
        crystalHitCache.saveLast(hit)
    }

    private fun onMinecartHit(event: ProjectileHitEvent) {
        val minecart = event.hitEntity?.tryCast<ExplosiveMinecart>() ?: return
        if (event.entity.fireTicks <= 0) return
        val igniterId = findCulprit(event.entity.toHarmOrigin()) ?: return
        igniterCache.save(EntityId(minecart.uniqueId), igniterId)
    }

    private fun onMinecartDestroy(event: VehicleDestroyEvent) {
        val minecart = event.vehicle.tryCast<ExplosiveMinecart>() ?: return
        if (minecart.isIgnited) return
        val igniterId = findCulprit(event.damageSource.findHarmOrigin()) ?: return
        igniterCache.save(EntityId(minecart.uniqueId), igniterId)
    }

    private fun onExplosiveRemove(event: EntityRemoveEvent) {
        if (event.cause == EntityRemoveEvent.Cause.UNLOAD) return
        igniterCache.remove(EntityId(event.entity.uniqueId))
    }

    override fun subscribe() {
        launchHandler(
            eventClass = TNTPrimeEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onTntPrime
        )
        launchHandler(
            eventClass = EntityAddToWorldEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = false,
            handle = ::onTntAppear
        )
        launchHandler(
            eventClass = CreeperIgniteEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onCreeperIgnite
        )
        launchHandler(
            eventClass = EntityDamageByEntityEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onCrystalHit
        )
        launchHandler(
            eventClass = ProjectileHitEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onMinecartHit
        )
        launchHandler(
            eventClass = VehicleDestroyEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onMinecartDestroy
        )
        launchHandler(
            eventClass = EntityRemoveEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = false,
            handle = ::onExplosiveRemove
        )
    }
}
