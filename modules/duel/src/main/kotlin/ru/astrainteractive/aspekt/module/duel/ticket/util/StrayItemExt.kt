package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import java.util.Base64

internal fun StrayItem.toItemStack(): ItemStack = ItemStack.deserializeBytes(Base64.getDecoder().decode(encodedItem))
