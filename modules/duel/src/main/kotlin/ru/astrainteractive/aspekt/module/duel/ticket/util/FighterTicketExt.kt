package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import ru.astrainteractive.aspekt.module.duel.util.findProblems
import ru.astrainteractive.aspekt.module.duel.util.findUuid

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

internal fun FighterTicket.findProblems(): List<String> {
    val wrongUuids = strayItems.mapNotNull(StrayItem::entityUuid).filter { uuid -> uuid.findUuid() == null }
    val healthProblems = listOfNotNull(
        "absorption must be finite and not negative, it is $absorption"
            .takeUnless { absorption.isFinite() && absorption >= 0.0 },
        "clipped_health must be finite and not negative, it is $clippedHealth"
            .takeUnless { clippedHealth.isFinite() && clippedHealth >= 0.0 }
    )
    return listOf(
        returnPoint.findProblems("return_point"),
        exit.findProblems("exit"),
        wrongUuids.map { uuid -> "stray_items.entity must be an entity uuid, it is $uuid" },
        healthProblems
    ).flatten()
}
