package ru.astrainteractive.aspekt.module.menu.util

import org.bukkit.Material
import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize

internal fun MenuConfiguration.MenuItem.findProblem(menuSize: InventorySize): String? {
    val bukkitMaterial = Material.getMaterial(material)
    return when {
        bukkitMaterial == null -> "there is no material '$material'"
        !bukkitMaterial.isItem || bukkitMaterial.isAir -> "the material '$material' is not an item"
        amount < 1 -> "the amount $amount is less than 1"
        index !in 0 until menuSize.size -> "the index $index is outside of ${menuSize.size} slots"
        else -> null
    }
}
