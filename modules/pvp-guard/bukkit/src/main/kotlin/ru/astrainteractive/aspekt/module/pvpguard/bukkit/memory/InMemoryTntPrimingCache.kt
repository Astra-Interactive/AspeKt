package ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.TntPrimingCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.TntPriming

internal class InMemoryTntPrimingCache : TntPrimingCache {
    private val lastPriming = MutableStateFlow<TntPriming?>(null)

    override fun saveLast(priming: TntPriming) {
        lastPriming.value = priming
    }

    override fun takeLast(): TntPriming? {
        return lastPriming.getAndUpdate { null }
    }
}
