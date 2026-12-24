package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.model.FightHealth
import ru.astrainteractive.aspekt.module.duel.fight.util.advance
import ru.astrainteractive.aspekt.module.duel.fight.util.findNotice
import ru.astrainteractive.aspekt.module.duel.fight.util.selectFighters
import ru.astrainteractive.aspekt.module.duel.fight.util.selectOpponentId
import kotlin.time.Clock

internal class AdvanceFightUseCase(
    private val fightCache: FightCache,
    private val fighterGateway: FighterGateway,
    private val duelNotifier: DuelNotifier,
    private val clock: Clock
) {

    operator fun invoke() {
        val fight = fightCache.find() ?: return
        val health = FightHealth(
            first = fighterGateway.findHealth(fight.first.id) ?: 0.0,
            second = fighterGateway.findHealth(fight.second.id) ?: 0.0
        )
        val advanced = fight.advance(clock.now(), health)
        if (advanced == fight) return
        fightCache.save(advanced)
        advanced.selectFighters().forEach { fighter ->
            advanced.stage.findNotice(advanced.selectOpponentId(fighter.id))
                ?.let { notice -> duelNotifier.send(fighter.id, notice) }
        }
    }
}
