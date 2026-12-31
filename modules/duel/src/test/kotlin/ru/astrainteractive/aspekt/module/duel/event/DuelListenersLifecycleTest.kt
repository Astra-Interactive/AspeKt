@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.bukkit.event.HandlerList
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fight.event.FightBlockListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightMovementListener
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.ticket.event.StrayItemListener
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.ForgetStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.TrackStrayItemUseCase
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

class DuelListenersLifecycleTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob())
    private val fightCache = InMemoryFightCache()
    private val ticketRepository = FakeTicketRepository()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val fighterGateway = FakeFighterGateway()
    private val listeners: List<FlowEventListener> = listOf(
        FightBlockListener(
            fightCache = fightCache,
            mainScope = mainScope,
            plugin = plugin
        ),
        FightMovementListener(
            fightCache = fightCache,
            mainScope = mainScope,
            plugin = plugin
        ),
        DuelSessionListener(
            admitPlayerUseCase = AdmitPlayerUseCase(
                duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = null),
                ticketRepository = ticketRepository,
                fighterGateway = fighterGateway,
                arenaTransfer = arenaTransfer
            ),
            disconnectPlayerUseCase = DisconnectPlayerUseCase(
                queueCache = InMemoryQueueCache(),
                fightCache = fightCache,
                fighterGateway = fighterGateway,
                arenaTransfer = arenaTransfer,
                clock = FakeClock(Instant.parse("2026-01-01T00:00:00Z"))
            ),
            mainScope = mainScope,
            plugin = plugin
        ),
        StrayItemListener(
            ticketRepository = ticketRepository,
            trackStrayItemUseCase = TrackStrayItemUseCase(ticketRepository),
            forgetStrayItemUseCase = ForgetStrayItemUseCase(ticketRepository),
            mainScope = mainScope,
            plugin = plugin
        )
    )

    private fun countRegistrations(): Int {
        return HandlerList.getRegisteredListeners(plugin).size
    }

    @Test
    fun GIVEN_all_duel_listeners_enabled_twice_WHEN_disabled_THEN_registrations_are_not_doubled_and_none_is_left() {
        listeners.forEach(FlowEventListener::onEnable)
        val registrationsAfterFirstEnable = countRegistrations()

        listeners.forEach(FlowEventListener::onEnable)

        assertTrue(registrationsAfterFirstEnable > 0)
        assertEquals(registrationsAfterFirstEnable, countRegistrations())
        listeners.forEach(FlowEventListener::onDisable)
        assertEquals(0, countRegistrations())
    }

    @AfterTest
    fun tearDown() {
        listeners.forEach(FlowEventListener::onDisable)
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }
}
