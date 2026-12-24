package ru.astrainteractive.aspekt.module.sit.event

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.BlockFace
import org.bukkit.entity.ArmorStand
import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.module.sit.model.SitConfiguration
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class SitController(
    sitKrate: CachedKrate<SitConfiguration>,
    translation: CachedKrate<PluginTranslation>
) : Logger by JUtiltLogger("AspeKt-SitController") {
    private val translation by translation
    private val sitConfig by sitKrate

    private val sitPlayers = mutableMapOf<String, ArmorStand>()

    private fun isFilledWithSolidBlocks(location: Location): Boolean {
        val sitBlock = location.block
        val aboveSitBlock = sitBlock.getRelative(BlockFace.UP)
        val aboveAboveSitBlock = aboveSitBlock.getRelative(BlockFace.UP)
        return aboveSitBlock.isSolid && aboveAboveSitBlock.isSolid
    }

    fun toggleSitPlayer(
        player: Player,
        location: Location = player.location.clone(),
        locationWithOffset: Location = location.clone().add(
            0.0,
            -SIT_STAIR_OFFSET,
            0.0
        )
    ) {
        if (!sitConfig.isEnabled) return
        if (!location.isWorldLoaded) {
            error { "#toggleSitPlayer ${player.name} can't sit: the location has no loaded world" }
            return
        }
        if (isFilledWithSolidBlocks(location)) {
            player.asKAudience().sendMessage(translation.sit.insideBlock)
            return
        }
        if (player.location.distance(location) > MAX_DISTANCE) {
            player.asKAudience().sendMessage(translation.sit.tooFar)
            return
        }
        // Сидит ли уже игрок
        if (sitPlayers.contains(player.uniqueId.toString())) {
            player.asKAudience().sendMessage(translation.sit.already)
            return
        }
        // Находится ли игрок в воздухе
        if (player.isFlying) {
            player.asKAudience().sendMessage(translation.sit.inAir)
            return
        }
        // Находится ли игрок в воздухе
        if (player.location.block.getRelative(BlockFace.DOWN).type == Material.AIR) {
            player.asKAudience().sendMessage(translation.sit.inAir)
            return
        }
        // Создаем стул
        val chair = location.world.spawn(locationWithOffset, ArmorStand::class.java)
        chair.setGravity(false)
        chair.isVisible = false
        chair.isInvulnerable = false
        // Садим игрока
        chair.addPassenger(player)
        // Добавялем игрока в список посаженных
        sitPlayers[player.uniqueId.toString()] = chair
    }

    fun stopSitPlayer(player: Player) {
        // Берем текущий стул игрока
        val armorStand = sitPlayers[player.uniqueId.toString()] ?: return
        // Удаляем стул и убираем игрока из списка
        armorStand.remove()
        sitPlayers.remove(player.uniqueId.toString())
        // Телепортируем чуть повыше
        player.teleport(
            player.location.add(
                0.0,
                SIT_STAIR_OFFSET,
                0.0
            )
        )
    }

    fun onDisable() {
        sitPlayers.values.forEach(ArmorStand::remove)
        sitPlayers.clear()
    }

    companion object {
        private const val MAX_DISTANCE = 2
        private const val SIT_STAIR_OFFSET = 1.6
    }
}
