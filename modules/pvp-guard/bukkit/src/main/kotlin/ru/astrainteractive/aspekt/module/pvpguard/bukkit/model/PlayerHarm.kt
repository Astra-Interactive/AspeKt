package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class PlayerHarm(
    val source: HarmSource,
    val attackerId: PlayerId,
    val victimId: PlayerId
)
