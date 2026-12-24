package ru.astrainteractive.aspekt.module.duel.ticket.api

import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface StrayItemGateway {
    fun collectHeldItems(id: PlayerId)

    fun takeFromWorld(id: PlayerId)

    fun giveBack(id: PlayerId): List<StrayItem>

    fun drop(id: PlayerId, strayItems: List<StrayItem>)
}
