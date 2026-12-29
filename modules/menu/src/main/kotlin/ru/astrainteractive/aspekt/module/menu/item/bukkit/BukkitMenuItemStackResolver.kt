package ru.astrainteractive.aspekt.module.menu.item.bukkit

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.menu.item.api.CustomItemPluginAvailability
import ru.astrainteractive.aspekt.module.menu.item.api.CustomItemResolver
import ru.astrainteractive.aspekt.module.menu.item.api.MenuItemStackResolver
import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitMenuItemStackResolver(
    private val availability: CustomItemPluginAvailability,
    private val itemsAdderFactory: CustomItemResolver.Factory
) : MenuItemStackResolver,
    Logger by JUtiltLogger("AspeKt-MenuItemStackResolver").withoutParentHandlers() {
    private val itemsAdderResolver: CustomItemResolver by lazy(itemsAdderFactory::build)

    override fun findItemStack(material: MenuConfiguration.ItemMaterial, amount: Int): ItemStack? {
        return when (material) {
            is MenuConfiguration.ItemMaterial.Vanilla -> {
                val bukkitMaterial = Material.getMaterial(material.material) ?: return null
                ItemStack(bukkitMaterial, amount).apply {
                    editMeta { meta ->
                        meta.setCustomModelData(material.customModelData)
                    }
                }
            }

            is MenuConfiguration.ItemMaterial.ItemsAdder -> {
                val customItem = if (availability.isAvailable()) {
                    itemsAdderResolver.findItemStack(material.namespaceId)
                } else {
                    null
                }
                if (customItem == null) {
                    warn { "ItemsAdder item '${material.namespaceId.value}' is unavailable, skipping menu slot" }
                    return null
                }
                customItem.amount = amount
                customItem
            }
        }
    }
}
