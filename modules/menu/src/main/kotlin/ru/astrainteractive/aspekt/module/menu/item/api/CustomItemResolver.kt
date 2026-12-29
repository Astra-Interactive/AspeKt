package ru.astrainteractive.aspekt.module.menu.item.api

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.menu.model.ItemsAdderId

internal interface CustomItemResolver {
    fun findItemStack(id: ItemsAdderId): ItemStack?

    fun interface Factory {
        fun build(): CustomItemResolver
    }
}
