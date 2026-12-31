package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.util.findLoserId
import ru.astrainteractive.aspekt.module.duel.fight.util.findOutcome
import ru.astrainteractive.aspekt.module.duel.fight.util.selectFighters
import ru.astrainteractive.aspekt.module.duel.fight.util.selectNotice
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.duel.util.isLoserHealed
import ru.astrainteractive.aspekt.module.pvpguard.api.api.AllowedPairCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class EndFightUseCase(
    private val fightCache: FightCache,
    private val winRepository: WinRepository,
    private val fighterGateway: FighterGateway,
    private val arenaTransfer: ArenaTransfer,
    private val allowedPairCache: AllowedPairCache,
    private val duelNotifier: DuelNotifier
) : Logger by JUtiltLogger("AspeKt-EndFightUseCase") {

    private fun addWin(winner: PlayerId) {
        winRepository.addWin(winner)
            .onFailure { t -> error(t) { "Could not count the duel win of ${winner.uuid}" } }
    }

    operator fun invoke() {
        val fight = fightCache.find() ?: return
        val outcome = fight.stage.findOutcome() ?: return
        val fighters = fight.selectFighters()
        fightCache.clear()
        allowedPairCache.forbid(PlayerPair(first = fight.first.id, second = fight.second.id))
        info { "The duel of ${fight.first.id.uuid} and ${fight.second.id.uuid} is over: $outcome" }
        if (outcome is FightOutcome.Victory && fight.isWinCounted) addWin(outcome.winner)
        val loserId = outcome.findLoserId()
        if (loserId != null && fight.rules.finish.isLoserHealed()) fighterGateway.restoreHealth(loserId)
        fighters.forEach { fighter -> arenaTransfer.release(fighter.id, ReleaseReason.FIGHT_OVER) }
        fighters.forEach { fighter -> duelNotifier.send(fighter.id, outcome.selectNotice(fighter.id)) }
    }
}
