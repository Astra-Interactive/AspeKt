package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class CrystalHit(
    val crystalId: EntityId,
    val playerId: PlayerId,
    val tick: Int
)
