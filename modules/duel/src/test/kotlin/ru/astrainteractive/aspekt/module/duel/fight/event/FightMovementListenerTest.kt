@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FightMovementListenerTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val fightCache = InMemoryFightCache()
    private val fighter: Player = fakeServer.createPlayer(FIGHTER_ID)
    private val loadedWorld: World = fakeServer.createWorld(ARENA_WORLD)
    private val unloadedWorld: World = fakeServer.createWorld(UNLOADED_WORLD, isLoaded = false)
    private val listener = FightMovementListener(
        fightCache = fightCache,
        mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob()),
        plugin = plugin
    )

    private fun createLocation(world: World, x: Double): Location {
        return Location(
            world,
            x,
            ARENA_Y,
            ARENA_Z
        )
    }

    private fun createTeleport(to: Location): PlayerTeleportEvent {
        return PlayerTeleportEvent(
            fighter,
            createLocation(loadedWorld, INSIDE_X),
            to,
            TeleportCause.PLUGIN
        )
    }

    private fun activeFight(): Fight {
        return testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    }

    @Test
    fun GIVEN_fighter_in_active_fight_WHEN_teleported_out_of_arena_THEN_teleport_is_cancelled() {
        fightCache.save(activeFight())
        listener.onEnable()
        val event = createTeleport(to = createLocation(loadedWorld, OUTSIDE_X))

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_fight_finished_WHEN_fighter_teleported_out_of_arena_THEN_teleport_is_not_cancelled() {
        val outcome = FightOutcome.Victory(
            winner = PlayerId(OPPONENT_ID),
            loser = PlayerId(FIGHTER_ID)
        )
        fightCache.save(testFight(stage = FightStage.Finished(outcome)))
        listener.onEnable()
        val event = createTeleport(to = createLocation(loadedWorld, OUTSIDE_X))

        fakeServer.callEvent(event)

        assertFalse(event.isCancelled)
    }

    @Test
    fun GIVEN_fighter_in_active_fight_WHEN_move_targets_unloaded_world_THEN_move_is_cancelled() {
        fightCache.save(activeFight())
        listener.onEnable()
        val event = PlayerMoveEvent(
            fighter,
            createLocation(loadedWorld, INSIDE_X),
            createLocation(unloadedWorld, MOVED_X)
        )

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @AfterTest
    fun tearDown() {
        listener.onDisable()
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val FIGHTER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001")
        val OPPONENT_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440002")
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
        const val ARENA_WORLD = "world"
        const val UNLOADED_WORLD = "unloaded"
        const val ARENA_Y = 61.0
        const val ARENA_Z = 5.0
        const val INSIDE_X = 5.0
        const val MOVED_X = 6.0
        const val OUTSIDE_X = 20.0
    }
}
