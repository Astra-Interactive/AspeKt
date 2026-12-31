package ru.astrainteractive.aspekt.module.street.npc.api

import kotlinx.coroutines.flow.Flow
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.npc.model.RemoveNpcResult
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpc
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpcKind

internal interface StreetNpcGateway {
    val loadedEvents: Flow<Unit>

    fun isReady(): Boolean

    fun findAll(): List<StreetNpc>

    fun exists(ownerId: PlayerId, kind: StreetNpcKind): Boolean

    fun spawn(npc: StreetNpc, skinName: String): Boolean

    fun update(npc: StreetNpc): Boolean

    fun remove(ownerId: PlayerId, kind: StreetNpcKind): RemoveNpcResult
}
