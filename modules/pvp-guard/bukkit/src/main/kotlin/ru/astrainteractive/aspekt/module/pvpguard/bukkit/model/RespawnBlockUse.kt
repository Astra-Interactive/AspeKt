package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class RespawnBlockUse(
    val playerId: PlayerId,
    val tick: Int
)
