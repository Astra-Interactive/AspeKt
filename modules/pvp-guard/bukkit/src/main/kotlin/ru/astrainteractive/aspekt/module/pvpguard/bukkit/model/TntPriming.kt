package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class TntPriming(
    val igniterId: PlayerId?,
    val tick: Int
)
