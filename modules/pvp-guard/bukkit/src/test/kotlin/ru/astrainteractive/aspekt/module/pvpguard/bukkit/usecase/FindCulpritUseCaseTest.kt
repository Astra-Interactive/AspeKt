@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryCrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryIgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryRespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.CrystalHit
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.EntityId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.RespawnBlockUse
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FindCulpritUseCaseTest {
    private val igniterCache = InMemoryIgniterCache()
    private val crystalHitCache = InMemoryCrystalHitCache()
    private val respawnBlockUseCache = InMemoryRespawnBlockUseCache()
    private val useCase = FindCulpritUseCase(
        igniterCache = igniterCache,
        crystalHitCache = crystalHitCache,
        respawnBlockUseCache = respawnBlockUseCache
    )
    private val owner = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440021"))
    private val igniter = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440022"))
    private val player = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440024"))
    private val otherPlayer = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440023"))
    private val explosive = EntityId(UUID.fromString("550e8400-e29b-41d4-a716-446655440031"))
    private val otherExplosive = EntityId(UUID.fromString("550e8400-e29b-41d4-a716-446655440032"))
    private val crystal = EntityId(UUID.fromString("550e8400-e29b-41d4-a716-446655440033"))

    @Test
    fun GIVEN_entity_with_known_owner_WHEN_another_player_is_remembered_as_igniter_THEN_owner_is_culprit() {
        igniterCache.save(explosive, igniter)

        val culprit = useCase.invoke(HarmOrigin.Damager(explosive, owner), TICK)

        assertEquals(owner, culprit)
    }

    @Test
    fun GIVEN_explosive_without_owner_WHEN_culprit_is_asked_now_and_much_later_THEN_remembered_igniter_is_culprit() {
        igniterCache.save(explosive, igniter)
        val muchLaterTick = TICK + 10_000

        val culpritNow = useCase.invoke(HarmOrigin.Damager(explosive, null), TICK)
        val culpritMuchLater = useCase.invoke(HarmOrigin.Damager(explosive, null), muchLaterTick)

        assertEquals(igniter, culpritNow)
        assertEquals(igniter, culpritMuchLater)
    }

    @Test
    fun GIVEN_explosive_removed_WHEN_culprit_is_asked_THEN_no_culprit_and_other_explosive_keeps_its_igniter() {
        igniterCache.save(explosive, igniter)
        igniterCache.save(otherExplosive, otherPlayer)
        igniterCache.remove(explosive)

        val removedCulprit = useCase.invoke(HarmOrigin.Damager(explosive, null), TICK)
        val otherCulprit = useCase.invoke(HarmOrigin.Damager(otherExplosive, null), TICK)

        assertNull(removedCulprit)
        assertEquals(otherPlayer, otherCulprit)
    }

    @Test
    fun GIVEN_end_crystal_hit_in_this_tick_WHEN_crystal_is_asked_THEN_hitting_player_is_culprit() {
        crystalHitCache.saveLast(
            CrystalHit(
                crystalId = crystal,
                playerId = player,
                tick = TICK
            )
        )

        val culprit = useCase.invoke(HarmOrigin.Damager(crystal, null), TICK)

        assertEquals(player, culprit)
    }

    @Test
    fun GIVEN_end_crystal_hit_WHEN_crystal_is_asked_in_later_tick_THEN_no_culprit() {
        crystalHitCache.saveLast(
            CrystalHit(
                crystalId = crystal,
                playerId = player,
                tick = TICK
            )
        )

        val culprit = useCase.invoke(HarmOrigin.Damager(crystal, null), TICK + 1)

        assertNull(culprit)
    }

    @Test
    fun GIVEN_end_crystal_hit_in_this_tick_WHEN_another_entity_is_asked_THEN_hitting_player_is_not_culprit() {
        crystalHitCache.saveLast(
            CrystalHit(
                crystalId = crystal,
                playerId = player,
                tick = TICK
            )
        )

        val culprit = useCase.invoke(HarmOrigin.Damager(otherExplosive, null), TICK)

        assertNull(culprit)
    }

    @Test
    fun GIVEN_respawn_block_click_WHEN_asked_in_click_tick_and_one_tick_later_THEN_clicker_only_in_click_tick() {
        respawnBlockUseCache.saveLast(RespawnBlockUse(playerId = player, tick = TICK))

        val clickTickCulprit = useCase.invoke(HarmOrigin.RespawnBlock, TICK)
        val laterTickCulprit = useCase.invoke(HarmOrigin.RespawnBlock, TICK + 1)

        assertEquals(player, clickTickCulprit)
        assertNull(laterTickCulprit)
    }

    @Test
    fun GIVEN_respawn_block_without_click_WHEN_crystal_hit_and_igniter_in_same_tick_THEN_no_culprit() {
        crystalHitCache.saveLast(
            CrystalHit(
                crystalId = crystal,
                playerId = otherPlayer,
                tick = TICK
            )
        )
        igniterCache.save(explosive, igniter)

        val culprit = useCase.invoke(HarmOrigin.RespawnBlock, TICK)

        assertNull(culprit)
    }

    private companion object {
        const val TICK = 100
    }
}
