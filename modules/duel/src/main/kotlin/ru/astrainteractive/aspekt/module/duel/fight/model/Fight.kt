package ru.astrainteractive.aspekt.module.duel.fight.model

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration

internal data class Fight(
    val first: Fighter,
    val second: Fighter,
    val arena: Arena,
    val rules: DuelConfiguration,
    val stage: FightStage
) {
    init {
        require(first.id != second.id) { "A player does not fight themselves" }
    }
}
