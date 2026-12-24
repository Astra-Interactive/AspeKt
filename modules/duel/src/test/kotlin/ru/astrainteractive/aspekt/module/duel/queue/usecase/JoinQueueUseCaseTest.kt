@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.queue.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fake.FakeWinRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinResult
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class JoinQueueUseCaseTest {
    private val queueCache = InMemoryQueueCache()
    private val ticketRepository = FakeTicketRepository()
    private val useCase = JoinQueueUseCase(
        duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = testConfiguration()),
        winRepository = FakeWinRepository(),
        queueCache = queueCache,
        fightCache = InMemoryFightCache(),
        ticketRepository = ticketRepository,
        fighterGateway = FakeFighterGateway()
    )

    @Test
    fun GIVEN_unreadable_ticket_WHEN_player_joins_THEN_join_is_refused_and_player_is_not_queued() {
        ticketRepository.unreadableIds += FIRST_PLAYER_ID

        val result = useCase.invoke(FIRST_PLAYER_ID)

        assertEquals(JoinResult.Refused(JoinObstacle.UNREADABLE_TICKET), result)
        assertEquals(emptyList(), queueCache.queue.waiting)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
    }
}
