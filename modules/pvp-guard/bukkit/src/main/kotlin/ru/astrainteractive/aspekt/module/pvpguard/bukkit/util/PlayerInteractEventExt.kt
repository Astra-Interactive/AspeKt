package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.Material
import org.bukkit.block.data.type.RespawnAnchor
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun PlayerInteractEvent.willExplodeRespawnAnchor(): Boolean {
    if (action != Action.RIGHT_CLICK_BLOCK || hand != EquipmentSlot.HAND) return false
    val block = clickedBlock ?: return false
    val anchor = block.blockData.tryCast<RespawnAnchor>() ?: return false
    if (anchor.charges == 0 || block.world.isRespawnAnchorWorks) return false
    val heldTypes = listOf(player.inventory.itemInMainHand.type, player.inventory.itemInOffHand.type)
    val isCharged = anchor.charges < anchor.maximumCharges && Material.GLOWSTONE in heldTypes
    val isItemUsed = player.isSneaking && heldTypes.any { type -> !type.isAir }
    return !isCharged && !isItemUsed
}
