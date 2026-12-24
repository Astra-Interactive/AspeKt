package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.util.finish
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache

internal class StopDuelsUseCase(
    private val fightCache: FightCache,
    private val queueCache: QueueCache,
    private val duelNotifier: DuelNotifier
) {

    operator fun invoke() {
        fightCache.find()?.let { fight -> fightCache.save(fight.finish(FightOutcome.NoResult)) }
        val waiting = queueCache.queue.waiting
        queueCache.clear()
        waiting.forEach { id -> duelNotifier.send(id, DuelNotice.QueueClosed) }
    }
}
