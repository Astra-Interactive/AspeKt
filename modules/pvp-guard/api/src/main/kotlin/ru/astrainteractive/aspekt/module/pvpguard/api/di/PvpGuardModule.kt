package ru.astrainteractive.aspekt.module.pvpguard.api.di

import ru.astrainteractive.aspekt.module.pvpguard.api.api.AllowedPairCache
import ru.astrainteractive.aspekt.module.pvpguard.api.memory.InMemoryAllowedPairCache

class PvpGuardModule {
    val allowedPairCache: AllowedPairCache = InMemoryAllowedPairCache()
}
