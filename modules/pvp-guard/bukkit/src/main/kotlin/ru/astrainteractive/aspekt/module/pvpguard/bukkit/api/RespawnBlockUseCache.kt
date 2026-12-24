package ru.astrainteractive.aspekt.module.pvpguard.bukkit.api

import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.RespawnBlockUse

internal interface RespawnBlockUseCache {
    fun saveLast(use: RespawnBlockUse)

    fun findLast(): RespawnBlockUse?
}
