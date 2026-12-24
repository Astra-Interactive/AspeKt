package ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory

import kotlinx.coroutines.flow.MutableStateFlow
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.CrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.CrystalHit

internal class InMemoryCrystalHitCache : CrystalHitCache {
    private val lastHit = MutableStateFlow<CrystalHit?>(null)

    override fun saveLast(hit: CrystalHit) {
        lastHit.value = hit
    }

    override fun findLast(): CrystalHit? {
        return lastHit.value
    }
}
