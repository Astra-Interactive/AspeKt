package ru.astrainteractive.aspekt.module.duel.arena.util

import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaBounds
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

internal fun isInBounds(location: DuelLocation, bounds: ArenaBounds): Boolean {
    val isInColumn = location.x in bounds.minX..bounds.maxX && location.z in bounds.minZ..bounds.maxZ
    return location.world == bounds.world && isInColumn && location.y in bounds.minY..bounds.maxY
}

internal fun isBelowBounds(location: DuelLocation, bounds: ArenaBounds): Boolean {
    return location.world == bounds.world && location.y < bounds.minY
}
