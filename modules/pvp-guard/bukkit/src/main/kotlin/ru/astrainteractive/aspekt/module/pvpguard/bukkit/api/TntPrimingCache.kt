package ru.astrainteractive.aspekt.module.pvpguard.bukkit.api

import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.TntPriming

internal interface TntPrimingCache {
    fun saveLast(priming: TntPriming)

    fun takeLast(): TntPriming?
}
