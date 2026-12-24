package ru.astrainteractive.aspekt.module.duel.fight.api

import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface FighterGateway {
    fun findObstacle(id: PlayerId): JoinObstacle?

    fun findLocation(id: PlayerId): DuelLocation?

    fun findHealth(id: PlayerId): Double?

    fun moveTo(id: PlayerId, location: DuelLocation): Boolean

    fun restoreHealth(id: PlayerId)

    fun takeFlight(id: PlayerId)
}
