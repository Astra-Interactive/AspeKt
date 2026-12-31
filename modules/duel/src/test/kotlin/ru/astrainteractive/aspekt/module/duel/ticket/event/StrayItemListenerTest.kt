@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.kyori.adventure.text.Component
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.entity.ItemMergeEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.fake.FakeBukkitObjects
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.event.DuelSessionListener
import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeClock
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.ForgetStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.TrackStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.util.withStrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class StrayItemListenerTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val quitter: Player = fakeServer.createPlayer(OWNER_UUID)
    private val strayItem: Item = FakeBukkitObjects().createItem(STRAY_UUID)
    private val otherItem: Item = FakeBukkitObjects().createItem(OTHER_UUID)
    private val ticketRepository = FakeTicketRepository()
    private val fightCache = InMemoryFightCache()
    private val arenaTransfer = FakeArenaTransfer(fightCache = fightCache)
    private val mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob())
    private val strayListener = StrayItemListener(
        ticketRepository = ticketRepository,
        trackStrayItemUseCase = TrackStrayItemUseCase(ticketRepository),
        forgetStrayItemUseCase = ForgetStrayItemUseCase(ticketRepository),
        mainScope = mainScope,
        plugin = plugin
    )
    private val sessionListener = DuelSessionListener(
        admitPlayerUseCase = AdmitPlayerUseCase(
            duelConfigurationRepository = FakeDuelConfigurationRepository(configuration = null),
            ticketRepository = ticketRepository,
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

    private fun recordStrayItem() {
        val strayItemRecord = StrayItem(entityUuid = STRAY_UUID.toString(), encodedItem = ENCODED_ITEM)
        ticketRepository.save(PlayerId(OWNER_UUID), testFighterTicket().withStrayItem(strayItemRecord))
    }

    private fun duringQuit(action: () -> Unit) {
        arenaTransfer.duringRelease = { id ->
            if (id.uuid == OWNER_UUID) action.invoke()
        }
    }

    private fun enableListeners() {
        strayListener.onEnable()
        sessionListener.onEnable()
    }

    private fun createQuit(): PlayerQuitEvent {
        return PlayerQuitEvent(
            quitter,
            Component.empty(),
            PlayerQuitEvent.QuitReason.DISCONNECTED
        )
    }

    @Test
    fun GIVEN_stray_item_WHEN_merge_is_fired_during_quit_THEN_merge_is_cancelled_before_inner_call_returns() {
        recordStrayItem()
        var isMergeCancelled = false
        duringQuit {
            val merge = ItemMergeEvent(strayItem, otherItem)
            fakeServer.callEvent(merge)
            isMergeCancelled = merge.isCancelled
        }
        enableListeners()

        fakeServer.callEvent(createQuit())

        assertTrue(isMergeCancelled)
    }

    @Test
    fun GIVEN_stray_item_WHEN_picked_up_during_quit_THEN_it_is_forgotten_before_inner_call_returns() {
        recordStrayItem()
        var ownerAfterPickup: PlayerId? = PlayerId(OWNER_UUID)
        duringQuit {
            fakeServer.callEvent(EntityRemoveEvent(strayItem, EntityRemoveEvent.Cause.PICKUP))
            ownerAfterPickup = ticketRepository.findStrayItemOwner(STRAY_UUID)
        }
        enableListeners()

        fakeServer.callEvent(createQuit())

        assertNull(ownerAfterPickup)
    }

    @Test
    fun GIVEN_stray_item_WHEN_removed_by_another_cause_during_quit_THEN_it_stays() {
        recordStrayItem()
        duringQuit {
            fakeServer.callEvent(EntityRemoveEvent(strayItem, EntityRemoveEvent.Cause.PLUGIN))
        }
        enableListeners()

        fakeServer.callEvent(createQuit())

        assertEquals(PlayerId(OWNER_UUID), ticketRepository.findStrayItemOwner(STRAY_UUID))
    }

    @AfterTest
    fun tearDown() {
        strayListener.onDisable()
        sessionListener.onDisable()
        HandlerList.unregisterAll(plugin)
        fakeServer.clear()
    }

    private companion object {
        val OWNER_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001")
        val STRAY_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440021")
        val OTHER_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440022")
        const val ENCODED_ITEM = "stick"
    }
}
