@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fake.FakeWinRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class EndFightUseCaseTest {
    private val pair = PlayerPair(first = firstPlayerId, second = secondPlayerId)
    private val fightCache = InMemoryFightCache()
    private val winRepository = FakeWinRepository()
    private val fighterGateway = FakeFighterGateway()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val allowedPairCache = PvpGuardModule().allowedPairCache
    private val duelNotifier = FakeDuelNotifier()
    private val useCase = EndFightUseCase(
        fightCache = fightCache,
        winRepository = winRepository,
        fighterGateway = fighterGateway,
        arenaTransfer = arenaTransfer,
        allowedPairCache = allowedPairCache,
        duelNotifier = duelNotifier
    )
    private val firstWon = FightStage.Finished(FightOutcome.Victory(winner = firstPlayerId, loser = secondPlayerId))
    private val restoreDisabled = DuelConfiguration(
        finish = DuelConfiguration.Finish(shouldRestoreLoserHealth = false)
    )

    private fun endFight(stage: FightStage, rules: DuelConfiguration = DuelConfiguration()) {
        allowedPairCache.allow(pair)
        fightCache.save(testFight(stage = stage, rules = rules))
        useCase.invoke()
    }

    private fun releasedIds(): List<PlayerId> {
        return arenaTransfer.released.map(FakeArenaTransfer.Release::id)
    }

    @Test
    fun GIVEN_victory_WHEN_duel_ends_THEN_pair_is_forbidden_cache_is_cleared_winner_wins_and_loser_is_restored() {
        endFight(stage = firstWon)

        assertFalse(allowedPairCache.isAllowed(pair))
        assertNull(fightCache.find())
        assertEquals(listOf(firstPlayerId), winRepository.wins)
        assertEquals(listOf(secondPlayerId), fighterGateway.restoredHealth)
        assertEquals(listOf(firstPlayerId, secondPlayerId), releasedIds())
    }

    @Test
    fun GIVEN_victory_and_restore_disabled_WHEN_duel_ends_THEN_loser_health_is_not_restored() {
        endFight(stage = firstWon, rules = restoreDisabled)

        assertEquals(listOf(firstPlayerId), winRepository.wins)
        assertTrue(fighterGateway.restoredHealth.isEmpty())
    }

    @Test
    fun GIVEN_draw_WHEN_duel_ends_THEN_no_win_is_written_both_are_released_and_pair_is_forbidden() {
        endFight(stage = FightStage.Finished(FightOutcome.Draw))

        assertTrue(winRepository.wins.isEmpty())
        assertEquals(listOf(firstPlayerId, secondPlayerId), releasedIds())
        assertFalse(allowedPairCache.isAllowed(pair))
    }

    @Test
    fun GIVEN_no_result_WHEN_duel_ends_THEN_no_win_is_written_both_are_released_and_pair_is_forbidden() {
        endFight(stage = FightStage.Finished(FightOutcome.NoResult))

        assertTrue(winRepository.wins.isEmpty())
        assertEquals(listOf(firstPlayerId, secondPlayerId), releasedIds())
        assertFalse(allowedPairCache.isAllowed(pair))
    }

    @Test
    fun GIVEN_active_fight_not_finished_WHEN_end_is_checked_THEN_nothing_changes() {
        val activeStage = FightStage.Active(endsAt = testInstant + 300.seconds)

        endFight(stage = activeStage)

        assertEquals(activeStage, fightCache.find()?.stage)
        assertTrue(allowedPairCache.isAllowed(pair))
        assertTrue(winRepository.wins.isEmpty())
        assertTrue(arenaTransfer.released.isEmpty())
    }
}
