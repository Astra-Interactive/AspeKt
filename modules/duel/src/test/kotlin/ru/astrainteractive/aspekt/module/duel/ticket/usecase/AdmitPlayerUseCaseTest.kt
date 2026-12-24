@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.testArena
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.testLocation
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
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
        fighterGateway.locations[FIRST_PLAYER_ID] = testLocation(
            x = 5.0,
            y = 61.0,
            z = 5.0
        )

        useCase.invoke(FIRST_PLAYER_ID)

        assertEquals(ReleaseReason.JOIN, arenaTransfer.released.single().reason)
        assertEquals(
            listOf(FakeFighterGateway.MovedFighter(id = FIRST_PLAYER_ID, location = exit)),
            fighterGateway.movedFighters
        )
    }

    @Test
    fun GIVEN_player_outside_current_arena_WHEN_admitted_THEN_player_is_not_moved() {
        fighterGateway.locations[FIRST_PLAYER_ID] = testLocation(
            x = 30.0,
            y = 61.0,
            z = 5.0
        )

        useCase.invoke(FIRST_PLAYER_ID)

        assertTrue(fighterGateway.movedFighters.isEmpty())
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
    }
}
