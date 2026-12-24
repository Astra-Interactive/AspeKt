package ru.astrainteractive.aspekt.module.duel.arena.util

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaBounds
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.model.ArenaPoints
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val MIN_ARENA_HEIGHT = 3

internal fun ArenaPoints.withPoint(kind: ArenaPointKind, location: DuelLocation): ArenaPoints {
    return when (kind) {
        ArenaPointKind.FIRST_CORNER -> copy(firstCorner = location)
        ArenaPointKind.SECOND_CORNER -> copy(secondCorner = location)
        ArenaPointKind.FIRST_START -> copy(firstStart = location)
        ArenaPointKind.SECOND_START -> copy(secondStart = location)
        ArenaPointKind.EXIT -> copy(exit = location)
    }
}

internal fun ArenaPoints.resolveArena(): ArenaResolution {
    val firstCorner = firstCorner ?: return ArenaResolution.PointMissing
    val secondCorner = secondCorner ?: return ArenaResolution.PointMissing
    val firstStart = firstStart ?: return ArenaResolution.PointMissing
    val secondStart = secondStart ?: return ArenaResolution.PointMissing
    val exit = exit ?: return ArenaResolution.PointMissing
    val bounds = ArenaBounds(
        world = firstCorner.world,
        minX = floor(min(firstCorner.x, secondCorner.x)),
        minY = floor(min(firstCorner.y, secondCorner.y)),
        minZ = floor(min(firstCorner.z, secondCorner.z)),
        maxX = floor(max(firstCorner.x, secondCorner.x)) + 1,
        maxY = floor(max(firstCorner.y, secondCorner.y)) + 1,
        maxZ = floor(max(firstCorner.z, secondCorner.z)) + 1
    )
    val starts = listOf(firstStart, secondStart)
    return when {
        starts.plus(secondCorner).any { point -> point.world != bounds.world } -> ArenaResolution.DifferentWorlds
        bounds.maxY - bounds.minY < MIN_ARENA_HEIGHT -> ArenaResolution.TooLow
        starts.any { start -> !isInBounds(start, bounds) } -> ArenaResolution.StartOutside
        isInBounds(exit, bounds) -> ArenaResolution.ExitInside
        else -> ArenaResolution.Ready(
            arena = Arena(
                bounds = bounds,
                firstStart = firstStart,
                secondStart = secondStart,
                exit = exit
            )
        )
    }
}
