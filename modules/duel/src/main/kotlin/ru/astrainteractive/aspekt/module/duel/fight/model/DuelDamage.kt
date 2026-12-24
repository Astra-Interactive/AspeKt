package ru.astrainteractive.aspekt.module.duel.fight.model

import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class DuelDamage(
    val targetId: PlayerId,
    val origin: Origin,
    val amount: Double,
    val health: Double
) {
    sealed interface Origin {
        data class Player(val id: PlayerId) : Origin

        data class Environment(val cause: DuelConfiguration.Damage.Cause?) : Origin

        data object Foreign : Origin

        data object Unstoppable : Origin
    }
}
