package ru.astrainteractive.aspekt.module.pvpguard.bukkit.api

import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.CrystalHit

internal interface CrystalHitCache {
    fun saveLast(hit: CrystalHit)

    fun findLast(): CrystalHit?
}
