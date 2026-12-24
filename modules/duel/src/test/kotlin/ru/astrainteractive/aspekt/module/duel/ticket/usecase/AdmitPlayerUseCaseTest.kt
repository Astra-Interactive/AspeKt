@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.testArena
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdmitPlayerUseCaseTest {
    private val fightCache = InMemoryFightCache()
    private val fighterGateway = FakeFighterGateway()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val exit = testArena().exit
    private val useCase = AdmitPlayerUseCase(
        duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = testConfiguration()),
        ticketRepository = FakeTicketRepository(),
        fighterGateway = fighterGateway,
        arenaTransfer = arenaTransfer
    )

    @Test
    fun GIVEN_player_inside_current_arena_WHEN_admitted_THEN_ticket_is_released_and_player_moved_to_exit() {
        fighterGateway.locations[firstPlayerId] = testLocation(
            x = 5.0,
            y = 61.0,
            z = 5.0
        )

        useCase.invoke(firstPlayerId)

        assertEquals(ReleaseReason.JOIN, arenaTransfer.released.single().reason)
        assertEquals(
            listOf(FakeFighterGateway.MovedFighter(id = firstPlayerId, location = exit)),
            fighterGateway.movedFighters
        )
    }

    @Test
    fun GIVEN_player_outside_current_arena_WHEN_admitted_THEN_player_is_not_moved() {
        fighterGateway.locations[firstPlayerId] = testLocation(
            x = 30.0,
            y = 61.0,
            z = 5.0
        )

        useCase.invoke(firstPlayerId)

        assertTrue(fighterGateway.movedFighters.isEmpty())
    }
}
