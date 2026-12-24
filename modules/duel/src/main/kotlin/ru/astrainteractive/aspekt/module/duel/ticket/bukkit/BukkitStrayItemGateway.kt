package ru.astrainteractive.aspekt.module.duel.ticket.bukkit

import org.bukkit.Bukkit
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.entity.Trident
import org.bukkit.inventory.CraftingInventory
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.duel.ticket.api.StrayItemGateway
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import ru.astrainteractive.aspekt.module.duel.ticket.util.toItemStack
import ru.astrainteractive.aspekt.module.duel.ticket.util.toStrayItem
import ru.astrainteractive.aspekt.module.duel.util.findUuid
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class BukkitStrayItemGateway(
    private val ticketRepository: TicketRepository
) : StrayItemGateway,
    Logger by JUtiltLogger("AspeKt-BukkitStrayItemGateway") {

    private fun decode(strayItem: StrayItem): ItemStack? {
        return runCatching { strayItem.toItemStack() }
            .onFailure { t -> error(t) { "Could not read a stray item: ${strayItem.encodedItem}" } }
            .getOrNull()
    }

    private fun detachFromWorld(strayItem: StrayItem): StrayItem {
        val entity = strayItem.entityUuid
            ?.findUuid()
            ?.let(Bukkit::getEntity)
        val itemStack = when (entity) {
            is Item -> entity.itemStack
            is Trident -> entity.itemStack
            else -> null
        }
        entity?.remove()
        return itemStack?.toStrayItem(entityUuid = null) ?: strayItem.copy(entityUuid = null)
    }

    private fun addToInventory(player: Player, itemStacks: List<ItemStack>): List<StrayItem> {
        return itemStacks
            .flatMap { itemStack -> player.inventory.addItem(itemStack).values }
            .map { itemStack -> itemStack.toStrayItem(entityUuid = null) }
    }

    override fun collectHeldItems(id: PlayerId) {
        val player = Bukkit.getPlayer(id.uuid) ?: return
        val ticket = ticketRepository.findTicket(id) ?: return
        val craftingInventory = player.openInventory.topInventory.tryCast<CraftingInventory>()
        val heldItems = listOf(player.itemOnCursor)
            .plus(craftingInventory?.matrix?.toList().orEmpty())
            .filterNotNull()
            .filterNot(ItemStack::isEmpty)
            .map(ItemStack::clone)
        if (heldItems.isEmpty()) return
        player.setItemOnCursor(null)
        craftingInventory?.matrix = arrayOfNulls(craftingInventory.matrix.size)
        val leftovers = addToInventory(player, heldItems)
        ticketRepository.save(id, ticket.copy(strayItems = ticket.strayItems + leftovers))
    }

    override fun takeFromWorld(id: PlayerId) {
        val ticket = ticketRepository.findTicket(id) ?: return
        ticketRepository.save(id, ticket.copy(strayItems = ticket.strayItems.map(::detachFromWorld)))
    }

    override fun giveBack(id: PlayerId): List<StrayItem> {
        val player = Bukkit.getPlayer(id.uuid) ?: return emptyList()
        val ticket = ticketRepository.findTicket(id) ?: return emptyList()
        val itemStacks = ticket.strayItems.mapNotNull(::decode)
        ticketRepository.save(id, ticket.copy(strayItems = emptyList()))
        return addToInventory(player, itemStacks)
    }

    override fun drop(id: PlayerId, strayItems: List<StrayItem>) {
        val player = Bukkit.getPlayer(id.uuid) ?: return
        strayItems.mapNotNull(::decode).forEach { itemStack ->
            player.world.dropItem(player.location, itemStack).owner = player.uniqueId
        }
    }
}
