package ru.astrainteractive.aspekt.inventorysort.event

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class SortEvent(
    private val inventorySorter: InventorySorter
) : EventListener {

    @EventHandler
    fun playerQuitEvent(e: PlayerQuitEvent) {
        inventorySorter.resetPlayerSort(e.player)
    }

    @EventHandler
    fun playerJoin(e: PlayerJoinEvent) {
        inventorySorter.removePlayer(e.player)
    }

    @EventHandler
    fun inventoryClick(e: InventoryClickEvent) {
        if (e.click != ClickType.SHIFT_RIGHT) return
        val clickedInventory = e.clickedInventory ?: return
        val player = e.whoClicked.tryCast<Player>() ?: return
        e.isCancelled = true
        inventorySorter.trySortInventory(clickedInventory, player)
    }
}
