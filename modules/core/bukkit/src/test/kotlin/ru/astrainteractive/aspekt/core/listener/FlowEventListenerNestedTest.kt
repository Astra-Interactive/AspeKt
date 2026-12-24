@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.core.listener

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.kyori.adventure.text.Component
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeBukkitObjects
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlowEventListenerNestedTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val player: Player = fakeServer.createPlayer(PLAYER_ID)
    private val item: Item = FakeBukkitObjects().createItem(ITEM_ID)
    private val createdListeners = mutableListOf<TestFlowEventListener>()

    private fun createListener(subscriptions: TestFlowEventListener.() -> Unit): TestFlowEventListener {
        val listener = TestFlowEventListener(
            mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob()),
            plugin = plugin,
            subscriptions = subscriptions
        )
        createdListeners.add(listener)
        return listener
    }

    private fun createQuit(): PlayerQuitEvent {
        return PlayerQuitEvent(
            player,
            Component.empty(),
            PlayerQuitEvent.QuitReason.DISCONNECTED
        )
    }

    private fun createDrop(): PlayerDropItemEvent {
        return PlayerDropItemEvent(player, item)
    }

    @Test
    fun GIVEN_quit_handler_fires_drop_WHEN_another_subscription_cancels_it_THEN_it_is_cancelled_inside_the_handler() {
        val drop = createDrop()
        val monitored = mutableListOf<PlayerDropItemEvent>()
        var isCancelledInsideQuit = false
        createListener {
            listen(
                PlayerQuitEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { _ ->
                fakeServer.callEvent(drop)
                isCancelledInsideQuit = drop.isCancelled
            }
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event -> event.isCancelled = true }
            listen(
                PlayerDropItemEvent::class,
                EventPriority.MONITOR,
                ignoreCancelled = true
            ) { event -> monitored += event }
        }.onEnable()

        fakeServer.callEvent(createQuit())

        assertTrue(isCancelledInsideQuit)
        assertTrue(monitored.isEmpty())
    }

    @Test
    fun GIVEN_quit_handler_fires_same_quit_WHEN_inner_call_returns_THEN_inner_is_handled_after_outer_handler_ends() {
        val outer = createQuit()
        val inner = createQuit()
        val log = mutableListOf<String>()
        var logAtInnerReturn = emptyList<String>()
        createListener {
            listen(
                PlayerQuitEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event ->
                if (event === inner) {
                    log += "inner"
                } else {
                    log += "outer:start"
                    fakeServer.callEvent(inner)
                    logAtInnerReturn = log.toList()
                    log += "outer:end"
                }
            }
        }.onEnable()

        fakeServer.callEvent(outer)

        assertEquals(listOf("outer:start"), logAtInnerReturn)
        val expectedLog = listOf(
            "outer:start",
            "outer:end",
            "inner"
        )
        assertEquals(expectedLog, log)
    }

    @AfterTest
    fun tearDown() {
        createdListeners.forEach(TestFlowEventListener::onDisable)
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val PLAYER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440071")
        val ITEM_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440072")
    }
}
