@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class DisconnectPlayerUseCaseTest {
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val useCase = DisconnectPlayerUseCase(
        queueCache = InMemoryQueueCache(),
        fightCache = fightCache,
        fighterGateway = FakeFighterGateway(),
        arenaTransfer = arenaTransfer
    )

    @Test
    fun GIVEN_active_fight_WHEN_fighter_disconnects_THEN_he_is_released_as_quit_on_a_finished_fight() {
        fightCache.save(testFight(stage = FightStage.Active(endsAt = testInstant + 300.seconds)))

        useCase.invoke(firstPlayerId)

        val release = arenaTransfer.released.single()
        assertEquals(firstPlayerId, release.id)
        assertEquals(ReleaseReason.QUIT, release.reason)
        assertEquals(
            FightStage.Finished(FightOutcome.Victory(winner = secondPlayerId, loser = firstPlayerId)),
            release.fightAtRelease?.stage
        )
    }
}
