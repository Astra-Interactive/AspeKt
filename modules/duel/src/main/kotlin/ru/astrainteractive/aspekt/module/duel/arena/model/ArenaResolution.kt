package ru.astrainteractive.aspekt.module.duel.arena.model

internal sealed interface ArenaResolution {
    data class Ready(val arena: Arena) : ArenaResolution

    data object PointMissing : ArenaResolution

    data object DifferentWorlds : ArenaResolution

    data object TooLow : ArenaResolution

    data object StartOutside : ArenaResolution

    data object ExitInside : ArenaResolution
}
