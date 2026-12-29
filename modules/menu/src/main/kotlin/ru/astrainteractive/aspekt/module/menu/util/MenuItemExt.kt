package ru.astrainteractive.aspekt.module.menu.util

import org.bukkit.Material
import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize

private fun findMaterialProblem(itemMaterial: MenuConfiguration.ItemMaterial): String? {
    return when (itemMaterial) {
        is MenuConfiguration.ItemMaterial.Vanilla -> {
            val materialName = itemMaterial.material
            val bukkitMaterial = Material.getMaterial(materialName)
            when {
                bukkitMaterial == null -> "there is no material '$materialName'"
                !bukkitMaterial.isItem || bukkitMaterial.isAir -> "the material '$materialName' is not an item"
                else -> null
            }
        }

        is MenuConfiguration.ItemMaterial.ItemsAdder -> {
            val id = itemMaterial.namespaceId.value
            val parts = id.split(':')
            if (parts.size != 2 || parts.any(String::isBlank)) {
                "the ItemsAdder id '$id' must be in 'namespace:id' format"
            } else {
                null
            }
        }
    }
}

internal fun MenuConfiguration.MenuItem.findProblem(menuSize: InventorySize): String? {
    val materialProblem = findMaterialProblem(material)
    return when {
        materialProblem != null -> materialProblem
        amount < 1 -> "the amount $amount is less than 1"
        index !in 0 until menuSize.size -> "the index $index is outside of ${menuSize.size} slots"
        else -> null
    }
}
