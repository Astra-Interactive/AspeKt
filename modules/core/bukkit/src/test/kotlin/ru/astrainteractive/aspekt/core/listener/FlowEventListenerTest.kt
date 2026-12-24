@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.core.listener

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeBukkitObjects
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlowEventListenerTest {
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

    private fun createDrop(): PlayerDropItemEvent {
        return PlayerDropItemEvent(player, item)
    }

    private fun countSubscriptions(): Int {
        return HandlerList.getRegisteredListeners(plugin).size
    }

    @Test
    fun GIVEN_handler_cancels_WHEN_event_is_called_THEN_event_is_cancelled_before_call_returns() {
        createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event -> event.isCancelled = true }
        }.onEnable()
        val event = createDrop()

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_handler_fails_on_first_event_WHEN_next_event_is_called_THEN_next_event_is_handled() {
        val handled = mutableListOf<PlayerDropItemEvent>()
        createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event ->
                handled += event
                if (handled.size == 1) error("The first event fails")
                event.isCancelled = true
            }
        }.onEnable()
        fakeServer.callEvent(createDrop())
        val next = createDrop()

        fakeServer.callEvent(next)

        assertEquals(2, handled.size)
        assertTrue(next.isCancelled)
    }

    @Test
    fun GIVEN_listener_enabled_twice_WHEN_event_is_called_THEN_subscriptions_are_not_doubled() {
        val handled = mutableListOf<PlayerDropItemEvent>()
        val listener = createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event -> handled += event }
        }
        listener.onEnable()
        val subscriptionsAfterFirstEnable = countSubscriptions()

        listener.onEnable()
        fakeServer.callEvent(createDrop())

        assertTrue(subscriptionsAfterFirstEnable > 0)
        assertEquals(subscriptionsAfterFirstEnable, countSubscriptions())
        assertEquals(1, handled.size)
    }

    @Test
    fun GIVEN_listener_enabled_WHEN_disabled_THEN_no_subscription_is_left_and_event_is_not_handled() {
        val handled = mutableListOf<PlayerDropItemEvent>()
        val listener = createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event -> handled += event }
        }
        listener.onEnable()

        listener.onDisable()
        fakeServer.callEvent(createDrop())

        assertEquals(0, countSubscriptions())
        assertTrue(handled.isEmpty())
    }

    @Test
    fun GIVEN_cancelled_event_WHEN_subscribed_with_and_without_ignore_cancelled_THEN_only_the_other_receives_it() {
        val skipped = mutableListOf<PlayerDropItemEvent>()
        val received = mutableListOf<PlayerDropItemEvent>()
        createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = true
            ) { event -> skipped += event }
            listen(
                PlayerDropItemEvent::class,
                EventPriority.NORMAL,
                ignoreCancelled = false
            ) { event -> received += event }
        }.onEnable()
        val event = createDrop().apply { isCancelled = true }

        fakeServer.callEvent(event)

        assertTrue(skipped.isEmpty())
        assertEquals(listOf(event), received)
    }

    @Test
    fun GIVEN_two_subscriptions_WHEN_event_is_called_THEN_lower_priority_handles_first() {
        val order = mutableListOf<String>()
        createListener {
            listen(
                PlayerDropItemEvent::class,
                EventPriority.HIGH,
                ignoreCancelled = false
            ) { order += "HIGH" }
            listen(
                PlayerDropItemEvent::class,
                EventPriority.LOW,
                ignoreCancelled = false
            ) { order += "LOW" }
        }.onEnable()

        fakeServer.callEvent(createDrop())

        assertEquals(listOf("LOW", "HIGH"), order)
    }

    @AfterTest
    fun tearDown() {
        createdListeners.forEach(TestFlowEventListener::onDisable)
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val PLAYER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440061")
        val ITEM_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440062")
    }
}
