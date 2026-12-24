package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.fight.util.selectFighters
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.duel.util.findArena
import ru.astrainteractive.aspekt.module.pvpguard.api.api.AllowedPairCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class StartFightUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val queueCache: QueueCache,
    private val fightCache: FightCache,
    private val arenaTransfer: ArenaTransfer,
    private val allowedPairCache: AllowedPairCache,
    private val duelNotifier: DuelNotifier,
    private val clock: Clock
) {

    private fun resolveCountdownEnd(fight: Fight): Instant {
        return clock.now() + fight.rules.countdown.durationSeconds.seconds
    }

    private fun findFight(pair: PlayerPair): Fight? {
        val rules = duelConfigurationRepository.find() ?: return null
        val arena = rules.findArena() ?: return null
        return Fight(
            first = Fighter(id = pair.first, start = arena.firstStart),
            second = Fighter(id = pair.second, start = arena.secondStart),
            arena = arena,
            rules = rules,
            stage = FightStage.Countdown(endsAt = clock.now(), announcedSeconds = null)
        )
    }

    private fun enterAll(fight: Fight): Boolean {
        val fighters = fight.selectFighters()
        val failed = fighters.firstOrNull { fighter ->
            val isEntered = arenaTransfer.enter(
                fighter = fighter,
                arena = fight.arena,
                rules = fight.rules.start
            )
            !isEntered
        }
        if (failed == null) return true
        queueCache.remove(failed.id)
        fighters.forEach { fighter ->
            arenaTransfer.release(fighter.id, ReleaseReason.FIGHT_OVER)
            duelNotifier.send(fighter.id, DuelNotice.StartFailed)
        }
        return false
    }

    operator fun invoke(pair: PlayerPair) {
        val fight = findFight(pair) ?: return
        if (!enterAll(fight)) return
        fight.selectFighters().forEach { fighter -> queueCache.remove(fighter.id) }
        val countdown = FightStage.Countdown(endsAt = resolveCountdownEnd(fight), announcedSeconds = null)
        fightCache.save(fight.copy(stage = countdown))
        allowedPairCache.allow(pair)
    }
}
