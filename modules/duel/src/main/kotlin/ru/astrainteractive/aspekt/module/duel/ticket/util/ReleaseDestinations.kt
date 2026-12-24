package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.arena.util.isInBounds
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason

internal fun isLeftInPlace(
    ticket: FighterTicket,
    reason: ReleaseReason,
    location: DuelLocation
): Boolean {
    return when (reason) {
        ReleaseReason.FIGHT_OVER, ReleaseReason.QUIT -> false
        ReleaseReason.JOIN, ReleaseReason.RECOVERY -> !isInBounds(location, ticket.bounds)
    }
}

internal fun selectReleaseDestinations(ticket: FighterTicket, reason: ReleaseReason): List<DuelLocation> {
    val destinations = when (reason) {
        ReleaseReason.FIGHT_OVER, ReleaseReason.RECOVERY -> listOf(ticket.returnPoint, ticket.exit)
        ReleaseReason.QUIT, ReleaseReason.JOIN -> listOf(ticket.exit, ticket.returnPoint)
    }
    return destinations.filterNot { destination -> isInBounds(destination, ticket.bounds) }
}
