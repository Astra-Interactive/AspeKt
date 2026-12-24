package ru.astrainteractive.aspekt.module.pvpguard.api.util

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair

internal fun PlayerPair.isSamePair(other: PlayerPair): Boolean {
    return this == other || (first == other.second && second == other.first)
}
