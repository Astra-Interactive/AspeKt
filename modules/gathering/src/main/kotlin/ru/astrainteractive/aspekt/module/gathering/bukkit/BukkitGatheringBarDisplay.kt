package ru.astrainteractive.aspekt.module.gathering.bukkit

import kotlinx.coroutines.withContext
import net.kyori.adventure.bossbar.BossBar
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBar
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import java.util.UUID

internal class BukkitGatheringBarDisplay(
    private val dispatchers: KotlinDispatchers
) : GatheringBarDisplay {
    private val bossBarByPlayer = mutableMapOf<UUID, BossBar>()
    private var currentBar: GatheringBar? = null

    private fun GatheringBarColor.toBossBarColor(): BossBar.Color {
        return when (this) {
            GatheringBarColor.PINK -> BossBar.Color.PINK
            GatheringBarColor.BLUE -> BossBar.Color.BLUE
            GatheringBarColor.RED -> BossBar.Color.RED
            GatheringBarColor.GREEN -> BossBar.Color.GREEN
            GatheringBarColor.YELLOW -> BossBar.Color.YELLOW
            GatheringBarColor.PURPLE -> BossBar.Color.PURPLE
            GatheringBarColor.WHITE -> BossBar.Color.WHITE
        }
    }

    private fun GatheringBarStyle.toBossBarOverlay(): BossBar.Overlay {
        return when (this) {
            GatheringBarStyle.PROGRESS -> BossBar.Overlay.PROGRESS
            GatheringBarStyle.NOTCHED_6 -> BossBar.Overlay.NOTCHED_6
            GatheringBarStyle.NOTCHED_10 -> BossBar.Overlay.NOTCHED_10
            GatheringBarStyle.NOTCHED_12 -> BossBar.Overlay.NOTCHED_12
            GatheringBarStyle.NOTCHED_20 -> BossBar.Overlay.NOTCHED_20
        }
    }

    private fun updateBossBar(player: Player, bar: GatheringBar) {
        val title = bar.text.toComponent(player.locale())
        val color = bar.color.toBossBarColor()
        val overlay = bar.style.toBossBarOverlay()
        val bossBar = bossBarByPlayer.getOrPut(player.uniqueId) {
            BossBar.bossBar(
                title,
                bar.progress,
                color,
                overlay
            )
        }
        bossBar.name(title)
            .progress(bar.progress)
            .color(color)
            .overlay(overlay)
        player.showBossBar(bossBar)
    }

    override fun showTo(player: UUID) {
        val bar = currentBar ?: return
        Bukkit.getPlayer(player)?.let { online -> updateBossBar(online, bar) }
    }

    override fun forget(player: UUID) {
        bossBarByPlayer.remove(player)
    }

    override fun clear() {
        currentBar = null
        bossBarByPlayer.forEach { entry -> Bukkit.getPlayer(entry.key)?.hideBossBar(entry.value) }
        bossBarByPlayer.clear()
    }

    override suspend fun show(bar: GatheringBar) {
        withContext(dispatchers.Main) {
            if (!Bukkit.isPrimaryThread()) return@withContext
            currentBar = bar
            Bukkit.getOnlinePlayers().forEach { player -> updateBossBar(player, bar) }
        }
    }

    override suspend fun hide() {
        withContext(dispatchers.Main) {
            if (Bukkit.isPrimaryThread()) clear()
        }
    }
}
