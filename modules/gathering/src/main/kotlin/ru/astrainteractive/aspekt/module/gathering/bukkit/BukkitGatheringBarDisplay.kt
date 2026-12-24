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
import java.util.Locale
import java.util.UUID

internal class BukkitGatheringBarDisplay(
    private val dispatchers: KotlinDispatchers
) : GatheringBarDisplay {
    private var bossBar: BossBar? = null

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

    override fun showTo(player: UUID) {
        val shown = bossBar ?: return
        Bukkit.getPlayer(player)?.showBossBar(shown)
    }

    override fun forget(player: UUID) {
        val shown = bossBar ?: return
        shown.viewers()
            .filterIsInstance<Player>()
            .filter { viewer -> viewer.uniqueId == player }
            .forEach { viewer -> viewer.hideBossBar(shown) }
    }

    override fun clear() {
        val shown = bossBar ?: return
        bossBar = null
        shown.viewers()
            .filterIsInstance<Player>()
            .forEach { viewer -> viewer.hideBossBar(shown) }
    }

    override suspend fun show(bar: GatheringBar) {
        withContext(dispatchers.Main) {
            if (!Bukkit.isPrimaryThread()) return@withContext
            val title = bar.text.toComponent(Locale.ROOT)
            val color = bar.color.toBossBarColor()
            val overlay = bar.style.toBossBarOverlay()
            val shown = bossBar ?: BossBar.bossBar(
                title,
                bar.progress,
                color,
                overlay
            )
            bossBar = shown
            shown.name(title)
                .progress(bar.progress)
                .color(color)
                .overlay(overlay)
            Bukkit.getOnlinePlayers().forEach { player -> player.showBossBar(shown) }
        }
    }

    override suspend fun hide() {
        withContext(dispatchers.Main) {
            if (Bukkit.isPrimaryThread()) clear()
        }
    }
}
