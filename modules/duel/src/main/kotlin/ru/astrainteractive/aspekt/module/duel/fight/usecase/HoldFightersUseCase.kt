package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.arena.util.isInBounds
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.fight.util.concede
import ru.astrainteractive.aspekt.module.duel.fight.util.finish
import ru.astrainteractive.aspekt.module.duel.fight.util.isDefeatOutside
import ru.astrainteractive.aspekt.module.duel.fight.util.isOver
import ru.astrainteractive.aspekt.module.duel.fight.util.selectFighters
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class HoldFightersUseCase(
    private val fightCache: FightCache,
    private val fighterGateway: FighterGateway
) : Logger by JUtiltLogger("AspeKt-HoldFightersUseCase") {

    private fun hold(fight: Fight, fighter: Fighter): Fight {
        val location = fighterGateway.findLocation(fighter.id)
        return when {
            fight.stage.isOver() -> fight
            location != null && isInBounds(location, fight.arena.bounds) -> fight
            fight.isDefeatOutside() -> fight.concede(fighter.id)
            fighterGateway.moveTo(fighter.id, fighter.start) -> fight
            else -> {
                error { "Could not return ${fighter.id.uuid} into the arena, the duel is closed without a result" }
                fight.finish(FightOutcome.NoResult)
            }
        }
    }

    operator fun invoke() {
        val fight = fightCache.find() ?: return
        val fighters = fight.selectFighters()
        fighters.forEach { fighter -> fighterGateway.takeFlight(fighter.id) }
        fightCache.save(fighters.fold(fight, ::hold))
    }
}
