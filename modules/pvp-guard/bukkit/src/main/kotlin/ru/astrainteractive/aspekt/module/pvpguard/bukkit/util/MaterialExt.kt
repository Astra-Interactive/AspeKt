package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.Material
import org.bukkit.Tag

internal fun Material.isRespawnBlock(): Boolean {
    return this == Material.RESPAWN_ANCHOR || Tag.BEDS.isTagged(this)
}
