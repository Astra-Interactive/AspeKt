@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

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
        ticketRepository.save(FIRST_PLAYER_ID, testFighterTicket())
        ticketRepository.save(THIRD_PLAYER_ID, testFighterTicket())
        fightCache.save(testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)))

        useCase.invoke()

        assertEquals(listOf(THIRD_PLAYER_ID), arenaTransfer.released.map(FakeArenaTransfer.Release::id))
        assertEquals(ReleaseReason.RECOVERY, arenaTransfer.released.single().reason)
    }

    @Test
    fun GIVEN_first_holder_release_throws_WHEN_recovered_THEN_second_holder_is_released_with_recovery() {
        ticketRepository.save(FIRST_PLAYER_ID, testFighterTicket())
        ticketRepository.save(SECOND_PLAYER_ID, testFighterTicket())
        arenaTransfer.failingIds += FIRST_PLAYER_ID

        useCase.invoke()

        assertEquals(listOf(SECOND_PLAYER_ID), arenaTransfer.released.map(FakeArenaTransfer.Release::id))
        assertEquals(ReleaseReason.RECOVERY, arenaTransfer.released.single().reason)
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val THIRD_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
