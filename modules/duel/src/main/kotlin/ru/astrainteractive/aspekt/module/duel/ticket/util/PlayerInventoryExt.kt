package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory

internal fun PlayerInventory.canTakeBack(itemStack: ItemStack): Boolean {
    val isMergeable = itemInMainHand.isSimilar(itemStack)
    val hasHandRoom = isMergeable && itemInMainHand.amount + itemStack.amount <= itemStack.maxStackSize
    return firstEmpty() != -1 || hasHandRoom
}
