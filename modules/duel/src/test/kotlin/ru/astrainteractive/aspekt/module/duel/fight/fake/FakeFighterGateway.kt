package ru.astrainteractive.aspekt.module.duel.fight.fake

import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FakeFighterGateway : FighterGateway {
    val obstacles = mutableMapOf<PlayerId, JoinObstacle>()
    val locations = mutableMapOf<PlayerId, DuelLocation>()
    val healths = mutableMapOf<PlayerId, Double>()
    val movedFighters = mutableListOf<MovedFighter>()
    val restoredHealth = mutableListOf<PlayerId>()

    override fun findObstacle(id: PlayerId): JoinObstacle? = obstacles[id]

    override fun findLocation(id: PlayerId): DuelLocation? = locations[id]

    override fun findHealth(id: PlayerId): Double? = healths[id]

    override fun moveTo(id: PlayerId, location: DuelLocation): Boolean {
        movedFighters += MovedFighter(id = id, location = location)
        return true
    }

    override fun restoreHealth(id: PlayerId) {
        restoredHealth += id
    }

    override fun takeFlight(id: PlayerId) = Unit

    data class MovedFighter(
        val id: PlayerId,
        val location: DuelLocation
    )
}
