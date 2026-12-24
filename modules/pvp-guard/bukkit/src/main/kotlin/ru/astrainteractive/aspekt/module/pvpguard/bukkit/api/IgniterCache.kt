package ru.astrainteractive.aspekt.module.pvpguard.bukkit.api

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.EntityId

internal interface IgniterCache {
    fun save(explosiveId: EntityId, igniterId: PlayerId)

    fun find(explosiveId: EntityId): PlayerId?

    fun remove(explosiveId: EntityId)
}
