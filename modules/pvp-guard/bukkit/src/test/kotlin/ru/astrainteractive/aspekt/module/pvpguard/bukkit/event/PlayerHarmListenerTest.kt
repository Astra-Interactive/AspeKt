@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent
import io.papermc.paper.event.entity.EntityKnockbackEvent
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.entity.EntityCombustByEntityEvent
import org.bukkit.plugin.Plugin
import org.bukkit.util.Vector
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.fake.FakeServer
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryCrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryIgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryRespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PvpGuardConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.CheckHarmForbiddenUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.FindCulpritUseCase
import ru.astrainteractive.astralibs.coroutines.BukkitMainDispatcher
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayerHarmListenerTest {
    private val fakeServer = FakeServer()
    private val plugin: Plugin = fakeServer.plugin
    private val allowedPairCache = PvpGuardModule().allowedPairCache
    private val attacker: Player = fakeServer.createPlayer(ATTACKER_ID)
    private val victim: Player = fakeServer.createPlayer(VICTIM_ID)
    private val createdListeners = mutableListOf<PlayerHarmListener>()

    private fun createListener(): PlayerHarmListener {
        val configKrate = DefaultMutableKrate(factory = ::PvpGuardConfiguration, loader = { null }).asCachedKrate()
        val checkHarmForbiddenUseCase = CheckHarmForbiddenUseCase(configKrate, allowedPairCache)
        val findCulpritUseCase = FindCulpritUseCase(
            igniterCache = InMemoryIgniterCache(),
            crystalHitCache = InMemoryCrystalHitCache(),
            respawnBlockUseCache = InMemoryRespawnBlockUseCache()
        )
        val listener = PlayerHarmListener(
            checkHarmForbiddenUseCase = checkHarmForbiddenUseCase,
            findCulpritUseCase = findCulpritUseCase,
            mainScope = CoroutineScope(BukkitMainDispatcher(plugin) + SupervisorJob()),
            plugin = plugin
        )
        createdListeners.add(listener)
        return listener
    }

    private fun createAttack(attackingPlayer: Player, attackedEntity: Entity): PrePlayerAttackEntityEvent {
        return PrePlayerAttackEntityEvent(
            attackingPlayer,
            attackedEntity,
            true
        )
    }

    private fun createCombust(combuster: Entity): EntityCombustByEntityEvent {
        return EntityCombustByEntityEvent(
            combuster,
            victim,
            FIRE_DURATION
        )
    }

    private fun createKnockback(hitBy: Entity): EntityKnockbackByEntityEvent {
        return EntityKnockbackByEntityEvent(
            victim,
            hitBy,
            EntityKnockbackEvent.Cause.EXPLOSION,
            KNOCKBACK_FORCE,
            Vector()
        )
    }

    private fun countSubscriptions(): Int {
        return HandlerList.getRegisteredListeners(plugin).size
    }

    @Test
    fun GIVEN_enabled_listener_WHEN_player_attacks_player_THEN_attack_is_cancelled() {
        createListener().onEnable()
        val event = createAttack(attacker, victim)

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_enabled_listener_WHEN_arrow_of_player_sets_player_on_fire_THEN_fire_is_cancelled() {
        createListener().onEnable()
        val arrow = fakeServer.createArrow(shooter = attacker, ownerUniqueId = null)
        val event = createCombust(arrow)

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_enabled_listener_WHEN_tnt_of_player_knocks_player_back_THEN_push_is_cancelled() {
        createListener().onEnable()
        val tnt = fakeServer.createTnt(source = attacker)
        val event = createKnockback(tnt)

        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_enabled_listener_WHEN_arrow_without_known_shooter_sets_player_on_fire_THEN_fire_is_not_cancelled() {
        createListener().onEnable()
        val arrow = fakeServer.createArrow(shooter = null, ownerUniqueId = null)
        val event = createCombust(arrow)

        fakeServer.callEvent(event)

        assertFalse(event.isCancelled)
    }

    @Test
    fun GIVEN_attack_that_failed_to_be_handled_WHEN_player_attacks_player_THEN_attack_is_cancelled() {
        createListener().onEnable()
        val playerWithoutUniqueId = fakeServer.createPlayer(FAILING_ID, uniqueIdFails = true)
        val failedEvent = createAttack(playerWithoutUniqueId, victim)

        fakeServer.callEvent(failedEvent)

        assertFalse(failedEvent.isCancelled)
        val event = createAttack(attacker, victim)
        fakeServer.callEvent(event)
        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_enabled_listener_WHEN_enabled_again_THEN_subscriptions_are_not_doubled() {
        val listener = createListener()
        listener.onEnable()
        val subscriptionsAfterFirstEnable = countSubscriptions()

        listener.onEnable()
        val subscriptionsAfterSecondEnable = countSubscriptions()
        val event = createAttack(attacker, victim)
        fakeServer.callEvent(event)

        assertTrue(subscriptionsAfterFirstEnable > 0)
        assertEquals(subscriptionsAfterFirstEnable, subscriptionsAfterSecondEnable)
        assertTrue(event.isCancelled)
    }

    @Test
    fun GIVEN_listener_enabled_in_coroutine_WHEN_attack_before_coroutine_ends_THEN_attack_is_cancelled(): TestResult {
        return runTest {
            val listener = createListener()
            val event = createAttack(attacker, victim)

            withContext(Dispatchers.Unconfined) {
                listener.onEnable()
                listener.onEnable()
                fakeServer.callEvent(event)

                assertTrue(event.isCancelled)
            }
        }
    }

    @Test
    fun GIVEN_disabled_listener_WHEN_player_attacks_player_THEN_attack_is_not_cancelled() {
        val listener = createListener()
        listener.onEnable()
        listener.onDisable()
        val event = createAttack(attacker, victim)

        fakeServer.callEvent(event)

        assertFalse(event.isCancelled)
        assertEquals(0, countSubscriptions())
    }

    @Test
    fun GIVEN_disabled_listener_WHEN_new_listener_is_enabled_THEN_attack_is_cancelled_by_one_subscription_set() {
        val disabledListener = createListener()
        disabledListener.onEnable()
        val subscriptionsWhenEnabled = countSubscriptions()
        disabledListener.onDisable()

        createListener().onEnable()
        val event = createAttack(attacker, victim)
        fakeServer.callEvent(event)

        assertTrue(event.isCancelled)
        assertEquals(subscriptionsWhenEnabled, countSubscriptions())
    }

    @AfterTest
    fun tearDown() {
        createdListeners.forEach(PlayerHarmListener::onDisable)
        HandlerList.unregisterAll(plugin)
    }

    private companion object {
        val ATTACKER_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440041")
        val VICTIM_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440042")
        val FAILING_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440043")
        const val FIRE_DURATION = 5f
        const val KNOCKBACK_FORCE = 1f
    }
}
