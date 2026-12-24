package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.ticket.model.EffectRestoration
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.RemovedEffect

internal fun createTicket(
    arena: Arena,
    returnPoint: DuelLocation,
    effects: List<RemovedEffect>,
    absorption: Double,
    shouldRemoveEffects: Boolean
): FighterTicket {
    return FighterTicket(
        returnPoint = returnPoint,
        exit = arena.exit,
        bounds = arena.bounds,
        removedEffects = effects,
        hasKeptEffects = !shouldRemoveEffects,
        absorption = absorption
    )
}

internal fun FighterTicket.selectEffectRestoration(isLeftInPlace: Boolean): EffectRestoration {
    return when {
        removedEffects == null -> EffectRestoration.NOTHING
        !isLeftInPlace -> EffectRestoration.REPLACE_PRESENT
        hasKeptEffects -> EffectRestoration.NOTHING
        else -> EffectRestoration.ADD_TO_PRESENT
    }
}
