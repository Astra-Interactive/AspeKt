package ru.astrainteractive.aspekt.module.duel.arena.model

import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

internal data class Arena(
    val bounds: ArenaBounds,
    val firstStart: DuelLocation,
    val secondStart: DuelLocation,
    val exit: DuelLocation
)
