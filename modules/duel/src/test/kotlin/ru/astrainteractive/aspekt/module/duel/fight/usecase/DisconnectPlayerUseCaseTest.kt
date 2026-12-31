@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DisconnectPlayerUseCaseTest {
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val useCase = DisconnectPlayerUseCase(
        queueCache = InMemoryQueueCache(),
        fightCache = fightCache,
        fighterGateway = FakeFighterGateway(),
        arenaTransfer = arenaTransfer,
        clock = FakeClock(Instant.parse("2026-01-01T00:00:00Z"))
    )

    @Test
    fun GIVEN_active_fight_WHEN_fighter_disconnects_THEN_he_is_released_as_quit_on_a_finished_fight() {
        fightCache.save(testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)))

        useCase.invoke(FIRST_PLAYER_ID)

        val release = arenaTransfer.released.single()
        assertEquals(FIRST_PLAYER_ID, release.id)
        assertEquals(ReleaseReason.QUIT, release.reason)
        assertEquals(
            FightStage.Finished(FightOutcome.Victory(winner = SECOND_PLAYER_ID, loser = FIRST_PLAYER_ID)),
            release.fightAtRelease?.stage
        )
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
