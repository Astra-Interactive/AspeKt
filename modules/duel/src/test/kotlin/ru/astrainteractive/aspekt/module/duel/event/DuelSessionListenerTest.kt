@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.kyori.adventure.text.Component
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fight.event.FightMovementListener
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DuelSessionListenerTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val world: World = fakeServer.createWorld(ARENA_WORLD)
    private val fighter: Player = fakeServer.createPlayer(FIGHTER_UUID)
    private val joiner: Player = fakeServer.createPlayer(JOINER_UUID)
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob())
    private val sessionListener = DuelSessionListener(
        admitPlayerUseCase = AdmitPlayerUseCase(
            duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = null),
            ticketRepository = FakeTicketRepository(),
            fighterGateway = FakeFighterGateway(),
            arenaTransfer = arenaTransfer
        ),
        disconnectPlayerUseCase = DisconnectPlayerUseCase(
            queueCache = InMemoryQueueCache(),
            fightCache = fightCache,
            fighterGateway = FakeFighterGateway(),
            arenaTransfer = arenaTransfer,
            clock = FakeClock(Instant.parse("2026-01-01T00:00:00Z"))
        ),
        mainScope = mainScope,
        plugin = plugin
    )
    private val movementListener = FightMovementListener(
        fightCache = fightCache,
        mainScope = mainScope,
        plugin = plugin
    )

    private fun createLocation(x: Double): Location {
        return Location(
            world,
            x,
            ARENA_Y,
            ARENA_Z
        )
    }

    private fun createTeleport(player: Player, cause: TeleportCause): PlayerTeleportEvent {
        return PlayerTeleportEvent(
            player,
            createLocation(INSIDE_X),
            createLocation(OUTSIDE_X),
            cause
        )
    }

    private fun createQuit(): PlayerQuitEvent {
        return PlayerQuitEvent(
            fighter,
            Component.empty(),
            PlayerQuitEvent.QuitReason.DISCONNECTED
        )
    }

    private fun createJoin(): PlayerJoinEvent {
        return PlayerJoinEvent(joiner, Component.empty())
    }

    private fun activeFight(): Fight {
        return testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    }

    private fun enableListeners() {
        sessionListener.onEnable()
        movementListener.onEnable()
    }

    @Test
    fun GIVEN_fighter_in_active_fight_WHEN_quits_THEN_teleports_fired_during_release_see_the_finished_fight() {
        fightCache.save(activeFight())
        var isPlainTeleportCancelled = true
        var isPearlTeleportCancelled = false
        arenaTransfer.duringRelease = { id ->
            assertEquals(FIGHTER_UUID, id.uuid)
            val plainTeleport = createTeleport(fighter, TeleportCause.PLUGIN)
            fakeServer.callEvent(plainTeleport)
            isPlainTeleportCancelled = plainTeleport.isCancelled
            val pearlTeleport = createTeleport(fighter, TeleportCause.ENDER_PEARL)
            fakeServer.callEvent(pearlTeleport)
            isPearlTeleportCancelled = pearlTeleport.isCancelled
        }
        enableListeners()

        fakeServer.callEvent(createQuit())

        assertFalse(isPlainTeleportCancelled)
        assertTrue(isPearlTeleportCancelled)
        val release = arenaTransfer.released.single()
        val outcome = FightOutcome.Victory(winner = PlayerId(OPPONENT_UUID), loser = PlayerId(FIGHTER_UUID))
        assertEquals(FightStage.Finished(outcome), release.fightAtRelease?.stage)
    }

    @Test
    fun GIVEN_fight_active_WHEN_player_joins_and_release_fires_teleport_of_fighter_THEN_teleport_is_cancelled() {
        fightCache.save(activeFight())
        var isCancelledInRelease = false
        arenaTransfer.duringRelease = { id ->
            assertEquals(JOINER_UUID, id.uuid)
            val teleport = createTeleport(fighter, TeleportCause.PLUGIN)
            fakeServer.callEvent(teleport)
            isCancelledInRelease = teleport.isCancelled
        }
        enableListeners()

        fakeServer.callEvent(createJoin())

        assertTrue(isCancelledInRelease)
    }

    @AfterTest
    fun tearDown() {
        sessionListener.onDisable()
        movementListener.onDisable()
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val FIGHTER_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001")
        val OPPONENT_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440002")
        val JOINER_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440003")
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
        const val ARENA_WORLD = "world"
        const val ARENA_Y = 61.0
        const val ARENA_Z = 5.0
        const val INSIDE_X = 5.0
        const val OUTSIDE_X = 20.0
    }
}
