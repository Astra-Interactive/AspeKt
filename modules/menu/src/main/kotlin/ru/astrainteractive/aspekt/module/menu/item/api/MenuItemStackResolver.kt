package ru.astrainteractive.aspekt.module.menu.item.api

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration

internal interface MenuItemStackResolver {
    fun findItemStack(material: MenuConfiguration.ItemMaterial, amount: Int): ItemStack?
}
