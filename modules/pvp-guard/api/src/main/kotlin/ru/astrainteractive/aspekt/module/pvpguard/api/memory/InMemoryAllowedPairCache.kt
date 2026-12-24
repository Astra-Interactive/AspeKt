package ru.astrainteractive.aspekt.module.pvpguard.api.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ru.astrainteractive.aspekt.module.pvpguard.api.api.AllowedPairCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import ru.astrainteractive.aspekt.module.pvpguard.api.util.isSamePair

internal class InMemoryAllowedPairCache : AllowedPairCache {
    private val allowedPairs = MutableStateFlow<Set<PlayerPair>>(emptySet())

    override fun allow(pair: PlayerPair) {
        allowedPairs.update { pairs -> pairs + pair }
    }

    override fun forbid(pair: PlayerPair) {
        allowedPairs.update { pairs -> pairs.filterNot(pair::isSamePair).toSet() }
    }

    override fun isAllowed(pair: PlayerPair): Boolean {
        return allowedPairs.value.any(pair::isSamePair)
    }
}
