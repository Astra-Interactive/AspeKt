@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class StartFightUseCaseTest {
    private val pair = PlayerPair(first = FIRST_PLAYER_ID, second = SECOND_PLAYER_ID)
    private val queueCache = InMemoryQueueCache()
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val allowedPairCache = PvpGuardModule().allowedPairCache
    private val duelNotifier = FakeDuelNotifier()
    private val useCase = StartFightUseCase(
        duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = testConfiguration()),
        queueCache = queueCache,
        fightCache = fightCache,
        arenaTransfer = arenaTransfer,
        allowedPairCache = allowedPairCache,
        duelNotifier = duelNotifier,
        clock = FakeClock(current = TEST_INSTANT)
    )

    private fun joinBothPlayers() {
        queueCache.add(FIRST_PLAYER_ID)
        queueCache.add(SECOND_PLAYER_ID)
    }

    @Test
    fun GIVEN_both_players_enter_WHEN_fight_starts_THEN_countdown_is_saved_and_pair_is_allowed() {
        joinBothPlayers()

        useCase.invoke(pair)

        assertEquals(
            FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null),
            fightCache.find()?.stage
        )
        assertTrue(allowedPairCache.isAllowed(pair))
        assertEquals(emptyList(), queueCache.queue.waiting)
    }

    @Test
    fun GIVEN_second_player_refused_WHEN_fight_starts_THEN_no_fight_starts_and_both_are_released_and_notified() {
        arenaTransfer.refusedIds += SECOND_PLAYER_ID
        joinBothPlayers()

        useCase.invoke(pair)

        assertNull(fightCache.find())
        assertFalse(allowedPairCache.isAllowed(pair))
        assertEquals(listOf(FIRST_PLAYER_ID), queueCache.queue.waiting)
        assertEquals(
            listOf(FIRST_PLAYER_ID, SECOND_PLAYER_ID),
            arenaTransfer.released.map(FakeArenaTransfer.Release::id)
        )
        assertEquals(
            listOf(ReleaseReason.FIGHT_OVER, ReleaseReason.FIGHT_OVER),
            arenaTransfer.released.map(FakeArenaTransfer.Release::reason)
        )
        assertEquals(
            listOf(
                FakeDuelNotifier.SentNotice(id = FIRST_PLAYER_ID, notice = DuelNotice.StartFailed),
                FakeDuelNotifier.SentNotice(id = SECOND_PLAYER_ID, notice = DuelNotice.StartFailed)
            ),
            duelNotifier.sent
        )
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
