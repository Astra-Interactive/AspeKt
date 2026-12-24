package ru.astrainteractive.aspekt.module.pvpguard.api.api

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair

interface AllowedPairCache {
    fun allow(pair: PlayerPair)

    fun forbid(pair: PlayerPair)

    fun isAllowed(pair: PlayerPair): Boolean
}
