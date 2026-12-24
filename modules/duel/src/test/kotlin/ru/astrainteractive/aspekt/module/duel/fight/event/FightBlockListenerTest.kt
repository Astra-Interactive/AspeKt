@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeBukkitObjects
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FightBlockListenerTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val fightCache = InMemoryFightCache()
    private val fighter: Player = fakeServer.createPlayer(FIGHTER_ID)
    private val bystander: Player = fakeServer.createPlayer(BYSTANDER_ID)
    private val block = FakeBukkitObjects().createBlock()
    private val listener = FightBlockListener(
        fightCache = fightCache,
        mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob()),
        plugin = plugin
    )

    private fun createBreak(player: Player): BlockBreakEvent {
        return BlockBreakEvent(block, player)
    }

    @Test
    fun GIVEN_fighter_in_active_fight_WHEN_block_is_broken_THEN_break_is_cancelled() {
        fightCache.save(testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)))
        listener.onEnable()
        val event = createBreak(fighter)

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_other_player_WHEN_block_is_broken_during_fight_THEN_break_is_not_cancelled() {
        fightCache.save(testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds)))
        listener.onEnable()
        val event = createBreak(bystander)

        fakeServer.callEvent(event)

        assertFalse(event.isCancelled)
    }

    @AfterTest
    fun tearDown() {
        listener.onDisable()
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val FIGHTER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001")
        val BYSTANDER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440003")
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
