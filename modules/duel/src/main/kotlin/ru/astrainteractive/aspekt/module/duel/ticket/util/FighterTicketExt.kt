package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem

internal fun FighterTicket.withFullHealth(): FighterTicket = copy(clippedHealth = Double.MAX_VALUE)

internal fun FighterTicket.hasStrayItem(entityUuid: String): Boolean {
    return strayItems.any { strayItem -> strayItem.entityUuid == entityUuid }
}

internal fun FighterTicket.withStrayItem(strayItem: StrayItem): FighterTicket {
    return copy(strayItems = strayItems + strayItem)
}

internal fun FighterTicket.withoutStrayItem(entityUuid: String): FighterTicket {
    return copy(strayItems = strayItems.filterNot { strayItem -> strayItem.entityUuid == entityUuid })
}
