package ru.astrainteractive.aspekt.module.moneydrop.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPistonExtendEvent
import org.bukkit.event.block.BlockPistonRetractEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.inventory.InventoryMoveItemEvent
import org.bukkit.event.inventory.InventoryPickupItemEvent
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.pickedUp
import ru.astrainteractive.astralibs.economy.CurrencyId
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class MoneyDropEvent(
    translationKrate: CachedKrate<PluginTranslation>,
    val moneyDropper: MoneyDropper,
    val economyFacadeResolver: EconomyFacadeResolver,
    val ioScope: CoroutineScope
) : EventListener,
    Logger by JUtiltLogger("AspeKt-MoneyDropEvent") {
    private val translation by translationKrate

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun entityDeathEvent(e: EntityDeathEvent) {
        if (e.isCancelled) return
        if (e.entity is Player) return
        listOf(
            e.damageSource.directEntity,
            e.damageSource.causingEntity
        ).filterIsInstance<Player>().firstOrNull() ?: return
        val entity = e.entity
        if (!entity.isDead) return
        moneyDropper.tryDrop(entity.location, entity.type.name)
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun playerPickUpEvent(e: EntityPickupItemEvent) {
        val player = e.entity.tryCast<Player>() ?: return
        val item = e.item.itemStack
        val amount = e.item.itemStack.amount
        if (!moneyDropper.isMoneyDropItem(item)) return
        val money = moneyDropper.findMoneyAmount(item) ?: return
        e.item.remove()
        e.isCancelled = true
        ioScope.launch {
            val economyProvider = when (val currencyId = moneyDropper.findMoneyCurrency(item)) {
                null -> economyFacadeResolver.findDefault()
                else -> economyFacadeResolver.findByCurrencyId(CurrencyId(currencyId))
            }
            economyProvider?.addMoney(player.uniqueId, money * amount)
        }
        player.asKAudience().sendMessage(translation.moneyDrop.pickedUp(amount * money))
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun inventoryMoveEvent(e: InventoryMoveItemEvent) {
        if (!moneyDropper.isMoneyDropItem(e.item)) return
        e.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun inventoryPickupItemEvent(e: InventoryPickupItemEvent) {
        if (!moneyDropper.isMoneyDropItem(e.item.itemStack)) return
        e.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun blockBreakEvent(e: BlockBreakEvent) {
        if (e.isCancelled) return
        moneyDropper.tryDrop(e.block.location, e.block.type.name)
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun blockPlaceEvent(e: BlockPlaceEvent) {
        moneyDropper.recordLocation(e.blockPlaced.location, e.blockPlaced.type.name)
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun blockPistonRetractEvent(e: BlockPistonRetractEvent) {
        e.blocks.plus(e.block).forEach { block ->
            moneyDropper.recordLocation(block.location, block.type.name)
            val relative = block.getRelative(e.direction)
            moneyDropper.recordLocation(relative.location, block.type.name)
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun blockPistonExtendEvent(e: BlockPistonExtendEvent) {
        e.blocks.plus(e.block).forEach { block ->
            moneyDropper.recordLocation(block.location, block.type.name)
            val relative = block.getRelative(e.direction)
            moneyDropper.recordLocation(relative.location, block.type.name)
        }
    }
}
