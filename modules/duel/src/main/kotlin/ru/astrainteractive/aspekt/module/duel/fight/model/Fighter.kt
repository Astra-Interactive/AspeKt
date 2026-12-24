package ru.astrainteractive.aspekt.module.duel.fight.model

import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class Fighter(
    val id: PlayerId,
    val start: DuelLocation
)
