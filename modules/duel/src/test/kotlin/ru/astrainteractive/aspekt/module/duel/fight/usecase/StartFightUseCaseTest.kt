@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testConfiguration
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class StartFightUseCaseTest {
    private val pair = PlayerPair(first = firstPlayerId, second = secondPlayerId)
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
        clock = FakeClock(current = testInstant)
    )

    private fun joinBothPlayers() {
        queueCache.add(firstPlayerId)
        queueCache.add(secondPlayerId)
    }

    @Test
    fun GIVEN_both_players_enter_WHEN_fight_starts_THEN_countdown_is_saved_and_pair_is_allowed() {
        joinBothPlayers()

        useCase.invoke(pair)

        assertEquals(
            FightStage.Countdown(endsAt = testInstant + 5.seconds, announcedSeconds = null),
            fightCache.find()?.stage
        )
        assertTrue(allowedPairCache.isAllowed(pair))
        assertEquals(emptyList(), queueCache.queue.waiting)
    }

    @Test
    fun GIVEN_second_player_refused_WHEN_fight_starts_THEN_no_fight_starts_and_both_are_released_and_notified() {
        arenaTransfer.refusedIds += secondPlayerId
        joinBothPlayers()

        useCase.invoke(pair)

        assertNull(fightCache.find())
        assertFalse(allowedPairCache.isAllowed(pair))
        assertEquals(listOf(firstPlayerId), queueCache.queue.waiting)
        assertEquals(listOf(firstPlayerId, secondPlayerId), arenaTransfer.released.map(FakeArenaTransfer.Release::id))
        assertEquals(
            listOf(ReleaseReason.FIGHT_OVER, ReleaseReason.FIGHT_OVER),
            arenaTransfer.released.map(FakeArenaTransfer.Release::reason)
        )
        assertEquals(
            listOf(
                FakeDuelNotifier.SentNotice(id = firstPlayerId, notice = DuelNotice.StartFailed),
                FakeDuelNotifier.SentNotice(id = secondPlayerId, notice = DuelNotice.StartFailed)
            ),
            duelNotifier.sent
        )
    }
}
