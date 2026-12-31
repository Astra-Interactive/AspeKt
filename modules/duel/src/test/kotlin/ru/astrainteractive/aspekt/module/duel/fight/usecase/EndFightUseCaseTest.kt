@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fake.FakeWinRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testFight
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

class EndFightUseCaseTest {
    private val pair = PlayerPair(first = FIRST_PLAYER_ID, second = SECOND_PLAYER_ID)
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
    private val firstWon = FightStage.Finished(FightOutcome.Victory(winner = FIRST_PLAYER_ID, loser = SECOND_PLAYER_ID))
    private val conditionNotKept = DuelConfiguration(finish = DuelConfiguration.Finish(shouldRestoreCondition = false))
    private val restoreDisabled = DuelConfiguration(
        finish = DuelConfiguration.Finish(shouldRestoreLoserHealth = false, shouldRestoreCondition = false)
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
        endFight(stage = firstWon, rules = conditionNotKept)

        assertFalse(allowedPairCache.isAllowed(pair))
        assertNull(fightCache.find())
        assertEquals(listOf(FIRST_PLAYER_ID), winRepository.wins)
        assertEquals(listOf(SECOND_PLAYER_ID), fighterGateway.restoredHealth)
        assertEquals(listOf(FIRST_PLAYER_ID, SECOND_PLAYER_ID), releasedIds())
    }

    @Test
    fun GIVEN_victory_and_restore_disabled_WHEN_duel_ends_THEN_loser_health_is_not_restored() {
        endFight(stage = firstWon, rules = restoreDisabled)

        assertEquals(listOf(FIRST_PLAYER_ID), winRepository.wins)
        assertTrue(fighterGateway.restoredHealth.isEmpty())
    }

    @Test
    fun GIVEN_draw_WHEN_duel_ends_THEN_no_win_is_written_both_are_released_and_pair_is_forbidden() {
        endFight(stage = FightStage.Finished(FightOutcome.Draw))

        assertTrue(winRepository.wins.isEmpty())
        assertEquals(listOf(FIRST_PLAYER_ID, SECOND_PLAYER_ID), releasedIds())
        assertFalse(allowedPairCache.isAllowed(pair))
    }

    @Test
    fun GIVEN_no_result_WHEN_duel_ends_THEN_no_win_is_written_both_are_released_and_pair_is_forbidden() {
        endFight(stage = FightStage.Finished(FightOutcome.NoResult))

        assertTrue(winRepository.wins.isEmpty())
        assertEquals(listOf(FIRST_PLAYER_ID, SECOND_PLAYER_ID), releasedIds())
        assertFalse(allowedPairCache.isAllowed(pair))
    }

    @Test
    fun GIVEN_active_fight_not_finished_WHEN_end_is_checked_THEN_nothing_changes() {
        val activeStage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)

        endFight(stage = activeStage)

        assertEquals(activeStage, fightCache.find()?.stage)
        assertTrue(allowedPairCache.isAllowed(pair))
        assertTrue(winRepository.wins.isEmpty())
        assertTrue(arenaTransfer.released.isEmpty())
    }

    private companion object {
        val FIRST_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
        val SECOND_PLAYER_ID = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
