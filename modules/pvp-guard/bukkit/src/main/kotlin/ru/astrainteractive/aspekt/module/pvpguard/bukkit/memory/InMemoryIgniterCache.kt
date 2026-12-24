package ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.IgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.EntityId
import java.util.concurrent.ConcurrentHashMap

internal class InMemoryIgniterCache : IgniterCache {
    private val igniters = ConcurrentHashMap<EntityId, PlayerId>()

    override fun save(explosiveId: EntityId, igniterId: PlayerId) {
        igniters[explosiveId] = igniterId
    }

    override fun find(explosiveId: EntityId): PlayerId? {
        return igniters[explosiveId]
    }

    override fun remove(explosiveId: EntityId) {
        igniters.remove(explosiveId)
    }
}
