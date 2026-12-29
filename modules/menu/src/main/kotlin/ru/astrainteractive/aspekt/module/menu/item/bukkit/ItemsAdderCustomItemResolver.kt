package ru.astrainteractive.aspekt.module.menu.item.bukkit

import dev.lone.itemsadder.api.CustomStack
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.menu.item.api.CustomItemResolver
import ru.astrainteractive.aspekt.module.menu.model.ItemsAdderId

internal class ItemsAdderCustomItemResolver : CustomItemResolver {
    override fun findItemStack(id: ItemsAdderId): ItemStack? {
        return CustomStack.getInstance(id.value)?.itemStack?.clone()
    }
}
