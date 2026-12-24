package ru.astrainteractive.aspekt.module.autocrop.event

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.Ageable
import org.bukkit.event.EventHandler
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.autocrop.model.AutoCropConfiguration
import ru.astrainteractive.aspekt.module.autocrop.util.applyHoeDamage
import ru.astrainteractive.aspekt.module.autocrop.util.dropAmountsOrNull
import ru.astrainteractive.aspekt.module.autocrop.util.hoeRadius
import ru.astrainteractive.aspekt.module.autocrop.util.relativeBlocks
import ru.astrainteractive.aspekt.module.autocrop.util.toCropMaterial
import ru.astrainteractive.aspekt.module.autocrop.util.toCropSeedMaterial
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class AutoCropEvent(
    pluginConfig: CachedKrate<AutoCropConfiguration>,
    private val cropDupeDetector: CropDupeDetector
) : EventListener, Logger by JUtiltLogger("AspeKt-AutoCropEvent") {
    private val autoCropConfig by pluginConfig

    private fun isRipeCrop(block: Block): Boolean {
        val crop = block.blockData.tryCast<Ageable>() ?: return false
        return crop.age == crop.maximumAge && crop.material.toCropMaterial() != null
    }

    private fun harvestCrop(
        block: Block,
        hoeItemStack: ItemStack?,
        dropAmounts: IntRange
    ) {
        if (block.type == Material.AIR) return
        val clickedCrop = block.blockData.tryCast<Ageable>() ?: return

        if (clickedCrop.age != clickedCrop.maximumAge) return
        hoeItemStack?.applyHoeDamage()?.onFailure { return }

        val cropMaterial = clickedCrop.material.toCropMaterial() ?: return
        val cropSeedMaterial = clickedCrop.material.toCropSeedMaterial()

        val amount = when {
            cropDupeDetector.isDupingAtLocation(block.location) -> 1
            else -> dropAmounts.random()
        }

        clickedCrop.age = 0
        block.setBlockData(clickedCrop, true)
        if (amount == 0) return
        val location = block.location
        val cropItemStack = ItemStack(cropMaterial, amount)
        location.world.dropItemNaturally(location, cropItemStack)

        if (cropSeedMaterial != null) {
            val seedItemStack = ItemStack(cropSeedMaterial, amount)
            location.world.dropItemNaturally(location, seedItemStack)
        }
    }

    @EventHandler
    fun onCropInteract(e: PlayerInteractEvent) {
        if (!autoCropConfig.isEnabled) return

        if (e.action != Action.RIGHT_CLICK_BLOCK) return
        val clickedBlock = e.clickedBlock ?: return
        val hoeMaybe = e.player.inventory.itemInMainHand
        val radius = hoeMaybe.hoeRadius()
        val hoeItemStack = hoeMaybe.takeIf { radius > 1 }
        val blocks = clickedBlock.relativeBlocks(radius)
        val dropAmounts = autoCropConfig.dropAmountsOrNull()
        if (dropAmounts == null) {
            if (blocks.none(::isRipeCrop)) return
            error {
                "#onCropInteract crops are not harvested: min ${autoCropConfig.min} and max ${autoCropConfig.max} " +
                    "are not a range of drop amounts"
            }
            return
        }
        blocks.forEach { block ->
            harvestCrop(
                block = block,
                hoeItemStack = hoeItemStack,
                dropAmounts = dropAmounts
            )
        }
    }
}
