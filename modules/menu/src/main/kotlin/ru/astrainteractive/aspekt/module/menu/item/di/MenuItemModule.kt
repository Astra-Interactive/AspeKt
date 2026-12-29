package ru.astrainteractive.aspekt.module.menu.item.di

import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.module.menu.item.api.CustomItemPluginAvailability
import ru.astrainteractive.aspekt.module.menu.item.api.CustomItemResolver
import ru.astrainteractive.aspekt.module.menu.item.api.MenuItemStackResolver
import ru.astrainteractive.aspekt.module.menu.item.bukkit.BukkitMenuItemStackResolver
import ru.astrainteractive.aspekt.module.menu.item.bukkit.ItemsAdderCustomItemResolver

internal class MenuItemModule {
    val menuItemStackResolver: MenuItemStackResolver = BukkitMenuItemStackResolver(
        availability = CustomItemPluginAvailability {
            Bukkit.getPluginManager().isPluginEnabled("ItemsAdder")
        },
        itemsAdderFactory = CustomItemResolver.Factory(::ItemsAdderCustomItemResolver)
    )
}
