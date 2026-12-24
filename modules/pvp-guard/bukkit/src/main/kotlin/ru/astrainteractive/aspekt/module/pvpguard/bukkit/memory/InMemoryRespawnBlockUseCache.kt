package ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory

import kotlinx.coroutines.flow.MutableStateFlow
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.RespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.RespawnBlockUse

internal class InMemoryRespawnBlockUseCache : RespawnBlockUseCache {
    private val lastUse = MutableStateFlow<RespawnBlockUse?>(null)

    override fun saveLast(use: RespawnBlockUse) {
        lastUse.value = use
    }

    override fun findLast(): RespawnBlockUse? {
        return lastUse.value
    }
}
