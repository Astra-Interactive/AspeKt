@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class RecoverPlayersUseCaseTest {
    private val ticketRepository = FakeTicketRepository()
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val useCase = RecoverPlayersUseCase(
        ticketRepository = ticketRepository,
        fightCache = fightCache,
        arenaTransfer = arenaTransfer
    )

    @Test
    fun GIVEN_holder_without_fight_WHEN_recovered_THEN_released_with_recovery_and_running_fighter_is_kept() {
        ticketRepository.save(firstPlayerId, testFighterTicket())
        ticketRepository.save(thirdPlayerId, testFighterTicket())
        fightCache.save(testFight(stage = FightStage.Active(endsAt = testInstant + 300.seconds)))

        useCase.invoke()

        assertEquals(listOf(thirdPlayerId), arenaTransfer.released.map(FakeArenaTransfer.Release::id))
        assertEquals(ReleaseReason.RECOVERY, arenaTransfer.released.single().reason)
    }

    @Test
    fun GIVEN_first_holder_release_throws_WHEN_recovered_THEN_second_holder_is_released_with_recovery() {
        ticketRepository.save(firstPlayerId, testFighterTicket())
        ticketRepository.save(secondPlayerId, testFighterTicket())
        arenaTransfer.failingIds += firstPlayerId

        useCase.invoke()

        assertEquals(listOf(secondPlayerId), arenaTransfer.released.map(FakeArenaTransfer.Release::id))
        assertEquals(ReleaseReason.RECOVERY, arenaTransfer.released.single().reason)
    }
}
