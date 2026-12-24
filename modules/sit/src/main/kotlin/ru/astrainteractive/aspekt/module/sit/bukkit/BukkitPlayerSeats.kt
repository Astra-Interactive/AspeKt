package ru.astrainteractive.aspekt.module.sit.bukkit

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.BlockFace
import org.bukkit.entity.ArmorStand
import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.module.sit.api.PlayerSeats
import ru.astrainteractive.aspekt.module.sit.model.SitConfiguration
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitPlayerSeats(
    sitKrate: CachedKrate<SitConfiguration>,
    translation: CachedKrate<PluginTranslation>
) : PlayerSeats,
    Logger by JUtiltLogger("AspeKt-PlayerSeats") {
    private val translation by translation
    private val sitConfig by sitKrate

    private val sitPlayers = mutableMapOf<String, ArmorStand>()

    override fun toggleSitPlayer(
        player: Player,
        location: Location,
        locationWithOffset: Location?
    ) {
        if (!sitConfig.isEnabled) return
        if (!location.isWorldLoaded) {
            error { "#toggleSitPlayer ${player.name} can't sit: the location has no loaded world" }
            return
        }
        val aboveSitBlock = location.block.getRelative(BlockFace.UP)
        if (aboveSitBlock.isSolid && aboveSitBlock.getRelative(BlockFace.UP).isSolid) {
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
        val chairLocation = locationWithOffset ?: location.clone().add(
            0.0,
            -SIT_STAIR_OFFSET,
            0.0
        )
        val chair = location.world.spawn(chairLocation, ArmorStand::class.java)
        chair.setGravity(false)
        chair.isVisible = false
        chair.isInvulnerable = false
        // Садим игрока
        chair.addPassenger(player)
        // Добавялем игрока в список посаженных
        sitPlayers[player.uniqueId.toString()] = chair
    }

    override fun stopSitPlayer(player: Player) {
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

    override fun onDisable() {
        sitPlayers.values.forEach(ArmorStand::remove)
        sitPlayers.clear()
    }

    companion object {
        private const val MAX_DISTANCE = 2
        private const val SIT_STAIR_OFFSET = 1.6
    }
}
